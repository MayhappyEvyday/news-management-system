package com.news.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.news.entity.User;
import com.news.mapper.UserMapper;
import com.news.util.JwtUtil;
import com.news.util.SM4Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    public User login(String loginAccount, String password, String captcha, String captchaKey, boolean rememberMe) {
        // 验证验证码
        String storedCaptcha = (String) redisTemplate.opsForValue().get("captcha:" + captchaKey);
        if (storedCaptcha == null || !storedCaptcha.equalsIgnoreCase(captcha)) {
            throw new RuntimeException("验证码错误");
        }
        redisTemplate.delete("captcha:" + captchaKey);
        
        // 查找用户（支持账号、手机、邮箱登录）
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(User::getLoginAccount, loginAccount)
                .or().eq(User::getPhone, loginAccount)
                .or().eq(User::getEmail, loginAccount));
        wrapper.eq(User::getDeleted, 0);
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 检查账户是否被锁定
        if (user.getLockTime() != null && user.getLockTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException("账户已被锁定，请稍后再试");
        }
        
        // 验证密码
        // 前端已用AES加密，这里需要先解密，然后MD5加密与数据库对比
        String decryptedPassword;
        try {
            decryptedPassword = SM4Util.decrypt(password);
        } catch (Exception e) {
            // 如果解密失败，可能是直接传的明文密码（开发测试用）
            decryptedPassword = password;
        }
        String encryptedPassword = DigestUtils.md5DigestAsHex(decryptedPassword.getBytes());
        if (!user.getPassword().equals(encryptedPassword)) {
            // 登录失败次数+1
            user.setLoginFailCount(user.getLoginFailCount() == null ? 1 : user.getLoginFailCount() + 1);
            if (user.getLoginFailCount() >= 3) {
                user.setLockTime(LocalDateTime.now().plusHours(1)); // 锁定1小时
            }
            userMapper.updateById(user);
            throw new RuntimeException("密码错误");
        }
        
        // 检查账户状态
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new RuntimeException("账户已被禁用");
        }
        
        // 登录成功，重置失败次数
        user.setLoginFailCount(0);
        user.setLockTime(null);
        userMapper.updateById(user);
        
        // 单点登录：清除旧的Token
        String oldTokenKey = "token:user:" + user.getId();
        String oldToken = (String) redisTemplate.opsForValue().get(oldTokenKey);
        if (oldToken != null) {
            redisTemplate.delete("token:" + oldToken);
        }
        
        // 生成新Token
        String token = jwtUtil.generateToken(user.getId(), user.getLoginAccount(), user.getRole(), rememberMe);
        
        // 存储Token到Redis
        redisTemplate.opsForValue().set("token:user:" + user.getId(), token, 7, TimeUnit.DAYS);
        redisTemplate.opsForValue().set("token:" + token, user.getId(), 7, TimeUnit.DAYS);
        
        return user;
    }
    
    public IPage<User> getUserList(Integer page, Integer size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 注意：由于使用了@TableLogic注解，MyBatis-Plus会自动过滤deleted=1的记录
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(User::getLoginAccount, keyword)
                    .or().like(User::getUserName, keyword)
                    .or().like(User::getPhone, keyword)
                    .or().like(User::getEmail, keyword));
        }
        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(pageParam, wrapper);
    }
    
    public User getUserById(Long id) {
        // 使用selectById，MyBatis-Plus会自动应用@TableLogic的逻辑删除过滤
        return userMapper.selectById(id);
    }
    
    public void addUser(User user) {
        // 检查账号是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getLoginAccount, user.getLoginAccount());
        // 注意：由于使用了@TableLogic注解，MyBatis-Plus会自动过滤deleted=1的记录
        if (userMapper.selectOne(wrapper) != null) {
            throw new RuntimeException("登录账号已存在");
        }
        
        user.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes())); // 默认密码
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        userMapper.insert(user);
    }
    
    public void updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }
    
    public void deleteUser(Long id) {
        // 检查用户是否存在（使用getUserById会自动过滤已删除的用户）
        User user = getUserById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 不能删除自己（这个检查在Controller层进行）
        // 执行逻辑删除 - 使用MyBatis-Plus的逻辑删除方法
        // 由于使用了@TableLogic注解，直接调用deleteById会自动进行逻辑删除
        int result = userMapper.deleteById(id);
        if (result == 0) {
            throw new RuntimeException("删除失败");
        }
    }
    
    /**
     * 获取所有用户（用于导出）
     */
    public List<User> getAllUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 注意：由于使用了@TableLogic注解，MyBatis-Plus会自动过滤deleted=1的记录
        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectList(wrapper);
    }
}

