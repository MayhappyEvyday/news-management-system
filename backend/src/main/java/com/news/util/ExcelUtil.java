package com.news.util;

import com.news.entity.User;
import com.news.service.UserService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import org.springframework.util.DigestUtils;

public class ExcelUtil {
    
    /**
     * 导出用户数据到Excel
     */
    public static void exportUsers(List<?> users, HttpServletResponse response, String filename) throws IOException {
        // 创建工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("用户数据");
        
        // 创建标题行样式
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        
        // 创建数据行样式
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"登录账号", "用户姓名", "手机号码", "电子邮箱", "角色", "状态", "创建时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 填充数据
        int rowNum = 1;
        for (Object userObj : users) {
            Row row = sheet.createRow(rowNum++);
            try {
                // 登录账号
                Cell cell0 = row.createCell(0);
                cell0.setCellValue(getFieldValue(userObj, "getLoginAccount"));
                cell0.setCellStyle(dataStyle);
                
                // 用户姓名
                Cell cell1 = row.createCell(1);
                cell1.setCellValue(getFieldValue(userObj, "getUserName"));
                cell1.setCellStyle(dataStyle);
                
                // 手机号码
                Cell cell2 = row.createCell(2);
                cell2.setCellValue(getFieldValue(userObj, "getPhone"));
                cell2.setCellStyle(dataStyle);
                
                // 电子邮箱
                Cell cell3 = row.createCell(3);
                cell3.setCellValue(getFieldValue(userObj, "getEmail"));
                cell3.setCellStyle(dataStyle);
                
                // 角色
                Cell cell4 = row.createCell(4);
                String role = getFieldValue(userObj, "getRole");
                cell4.setCellValue("admin".equals(role) ? "管理员" : "记者");
                cell4.setCellStyle(dataStyle);
                
                // 状态
                Cell cell5 = row.createCell(5);
                String status = getFieldValue(userObj, "getStatus");
                cell5.setCellValue("1".equals(status) ? "启用" : "禁用");
                cell5.setCellStyle(dataStyle);
                
                // 创建时间
                Cell cell6 = row.createCell(6);
                String createTime = getFieldValue(userObj, "getCreateTime");
                if (createTime != null && !createTime.isEmpty()) {
                    cell6.setCellValue(createTime);
                } else {
                    cell6.setCellValue("");
                }
                cell6.setCellStyle(dataStyle);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
            // 设置最小列宽
            int columnWidth = sheet.getColumnWidth(i);
            if (columnWidth < 3000) {
                sheet.setColumnWidth(i, 3000);
            } else if (columnWidth > 15000) {
                sheet.setColumnWidth(i, 15000);
            }
        }
        
        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFilename);
        
        // 写入响应流
        OutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.flush();
        outputStream.close();
    }
    
    /**
     * 通过反射获取字段值
     */
    private static String getFieldValue(Object obj, String methodName) {
        try {
            java.lang.reflect.Method method = obj.getClass().getMethod(methodName);
            Object value = method.invoke(obj);
            if (value == null) {
                return "";
            }
            if (value instanceof LocalDateTime) {
                return ((LocalDateTime) value).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            }
            return value.toString();
        } catch (Exception e) {
            return "";
        }
    }
    
    /**
     * 从Excel导入用户数据
     * @param file Excel文件
     * @param userService 用户服务
     * @return 导入结果（成功数量、失败数量、错误信息列表）
     */
    public static Map<String, Object> importUsers(org.springframework.web.multipart.MultipartFile file, UserService userService) throws IOException {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();
        
        InputStream inputStream = file.getInputStream();
        Workbook workbook;
        
        // 根据文件扩展名选择不同的Workbook实现
        String filename = file.getOriginalFilename();
        if (filename != null && filename.endsWith(".xlsx")) {
            workbook = new XSSFWorkbook(inputStream);
        } else {
            workbook = new HSSFWorkbook(inputStream);
        }
        
        Sheet sheet = workbook.getSheetAt(0);
        
        // 从第2行开始读取数据（第1行是标题）
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            
            try {
                User user = new User();
                
                // 读取登录账号（必填）
                Cell cell0 = row.getCell(0);
                if (cell0 == null || getCellValueAsString(cell0).trim().isEmpty()) {
                    errorMessages.add("第" + (i + 1) + "行：登录账号不能为空");
                    failCount++;
                    continue;
                }
                String loginAccount = getCellValueAsString(cell0).trim();
                
                // 检查账号是否已存在（通过查询用户列表）
                try {
                    com.baomidou.mybatisplus.core.metadata.IPage<User> pageResult = userService.getUserList(1, 1, loginAccount);
                    if (pageResult != null && pageResult.getRecords() != null && 
                        pageResult.getRecords().stream().anyMatch(u -> loginAccount.equals(u.getLoginAccount()))) {
                        errorMessages.add("第" + (i + 1) + "行：登录账号 " + loginAccount + " 已存在");
                        failCount++;
                        continue;
                    }
                } catch (Exception e) {
                    // 忽略检查错误，继续导入
                }
                
                user.setLoginAccount(loginAccount);
                
                // 读取用户姓名（必填）
                Cell cell1 = row.getCell(1);
                if (cell1 == null || getCellValueAsString(cell1).trim().isEmpty()) {
                    errorMessages.add("第" + (i + 1) + "行：用户姓名不能为空");
                    failCount++;
                    continue;
                }
                user.setUserName(getCellValueAsString(cell1).trim());
                
                // 读取手机号码（可选）
                Cell cell2 = row.getCell(2);
                if (cell2 != null) {
                    String phone = getCellValueAsString(cell2).trim();
                    if (!phone.isEmpty()) {
                        // 验证手机号格式
                        if (phone.matches("^1[3-9]\\d{9}$")) {
                            user.setPhone(phone);
                        } else {
                            errorMessages.add("第" + (i + 1) + "行：手机号格式不正确，已跳过");
                        }
                    }
                }
                
                // 读取电子邮箱（可选）
                Cell cell3 = row.getCell(3);
                if (cell3 != null) {
                    String email = getCellValueAsString(cell3).trim();
                    if (!email.isEmpty()) {
                        // 简单验证邮箱格式
                        if (email.contains("@") && email.contains(".")) {
                            user.setEmail(email);
                        } else {
                            errorMessages.add("第" + (i + 1) + "行：邮箱格式不正确，已跳过");
                        }
                    }
                }
                
                // 读取角色（可选，默认为reporter）
                Cell cell4 = row.getCell(4);
                if (cell4 != null) {
                    String roleStr = getCellValueAsString(cell4).trim();
                    if ("管理员".equals(roleStr) || "admin".equalsIgnoreCase(roleStr)) {
                        user.setRole("admin");
                    } else {
                        user.setRole("reporter");
                    }
                } else {
                    user.setRole("reporter");
                }
                
                // 读取状态（可选，默认为启用）
                Cell cell5 = row.getCell(5);
                if (cell5 != null) {
                    String statusStr = getCellValueAsString(cell5).trim();
                    if ("禁用".equals(statusStr) || "0".equals(statusStr)) {
                        user.setStatus(0);
                    } else {
                        user.setStatus(1);
                    }
                } else {
                    user.setStatus(1);
                }
                
                // 设置默认密码（123456的MD5）
                user.setPassword(DigestUtils.md5DigestAsHex("123456".getBytes()));
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                user.setDeleted(0);
                
                // 保存用户
                userService.addUser(user);
                successCount++;
                
            } catch (Exception e) {
                errorMessages.add("第" + (i + 1) + "行：导入失败 - " + e.getMessage());
                failCount++;
            }
        }
        
        workbook.close();
        inputStream.close();
        
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errorMessages", errorMessages);
        result.put("totalRows", sheet.getLastRowNum());
        
        return result;
    }
    
    /**
     * 获取单元格的值（转换为字符串）
     */
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    // 处理数字，避免科学计数法
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
}

