import { request } from "../service/request";
import CryptoJS from 'crypto-js'

// 加密工具（使用AES/ECB模式，与后端保持一致）
const SECRET_KEY = '1234567890abcdef'

export const encryptPassword = (password) => {
  
  const key = CryptoJS.enc.Utf8.parse(SECRET_KEY)
  const encrypted = CryptoJS.AES.encrypt(password, key, {
    mode: CryptoJS.mode.ECB,
    padding: CryptoJS.pad.Pkcs7
  })
  
  return encrypted.ciphertext.toString(CryptoJS.enc.Base64)
}

// 获取验证码
export const getVerifyCode = (loginCode) => {
  return request({
    url: "/getVerifyCode",
    method: "post",
    data: loginCode ? { loginCode } : {},
    config: {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    },
  });
};

// 登录
export const login = (data) => {
  // 加密密码（使用AES）
  const encryptedPassword = encryptPassword(data.password)
  // 将数据转换为URL编码格式
  const formData = new URLSearchParams()
  formData.append('loginAccount', data.loginAccount)
  formData.append('password', encryptedPassword)
  formData.append('captcha', data.captcha)
  formData.append('captchaKey', data.captchaKey)
  formData.append('rememberMe', data.rememberMe || false)
  
  return request({
    url: "/loginCheck",
    method: "post",
    data: formData.toString(),
    config: {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    },
  });
};

// 验证Token状态
export const checkToken = () => {
  return request({
    url: "/checkToken",
    method: "get"
  });
};

// 用户管理
export const getUserList = (data) => {
  const formData = new URLSearchParams()
  if (data.page) formData.append('page', data.page)
  if (data.size) formData.append('size', data.size)
  if (data.keyword) formData.append('keyword', data.keyword)
  
  return request({
    url: "/user/list",
    method: "post",
    data: formData.toString(),
    config: {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    },
  });
};

export const getUserById = (id) => {
  return request({
    url: `/user/${id}`,
    method: "get"
  });
};

export const addUser = (data) => {
  return request({
    url: "/user/add",
    method: "post",
    data
  });
};

export const updateUser = (data) => {
  return request({
    url: "/user/update",
    method: "post",
    data
  });
};

export const deleteUser = (id) => {
  return request({
    url: `/user/delete/${id}`,
    method: "post"
  });
};

// 导出用户数据
export const exportUsers = () => {
  return new Promise((resolve, reject) => {
    const token = localStorage.getItem('token')
    if (!token) {
      reject(new Error('请先登录'))
      return
    }
    
    const xhr = new XMLHttpRequest()
    xhr.open('GET', '/api/user/export', true)
    xhr.setRequestHeader('Authorization', `Bearer ${token}`)
    xhr.responseType = 'blob'
    
    xhr.onload = function() {
      if (xhr.status === 200) {
        const blob = new Blob([xhr.response], { 
          type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' 
        })
        const url = window.URL.createObjectURL(blob)
        const link = document.createElement('a')
        link.href = url
        link.download = `用户数据_${Date.now()}.xlsx`
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
        resolve()
      } else if (xhr.status === 401) {
        reject(new Error('未登录或Token已过期'))
      } else {
        // 尝试解析错误信息
        const reader = new FileReader()
        reader.onload = function() {
          try {
            const errorData = JSON.parse(reader.result)
            reject(new Error(errorData.message || '导出失败'))
          } catch (e) {
            reject(new Error('导出失败'))
          }
        }
        reader.readAsText(xhr.response)
      }
    }
    
    xhr.onerror = function() {
      reject(new Error('网络错误，导出失败'))
    }
    
    xhr.send()
  })
}

// 上传头像
export const uploadAvatar = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/upload/avatar',
    method: 'post',
    data: formData,
    config: {
      headers: {
        // 不要手动设置 Content-Type，让浏览器自动设置（包含 boundary）
        // 'Content-Type': 'multipart/form-data'
      }
    }
  })
}

// 更新用户头像
export const updateAvatar = (userId, avatarUrl) => {
  const formData = new URLSearchParams()
  formData.append('userId', userId)
  formData.append('avatarUrl', avatarUrl)
  
  return request({
    url: '/user/updateAvatar',
    method: 'post',
    data: formData.toString(),
    config: {
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded'
      }
    }
  })
}

// 导入用户数据（Excel）
export const importUsers = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/user/import',
    method: 'post',
    data: formData,
    config: {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    }
  })
}

// 新闻管理
export const getNewsList = (data) => {
  const formData = new URLSearchParams()
  if (data.page) formData.append('page', data.page)
  if (data.size) formData.append('size', data.size)
  if (data.category && data.category.trim() !== '') formData.append('category', data.category)
  if (data.status && data.status.trim() !== '') formData.append('status', data.status)
  
  return request({
    url: "/news/list",
    method: "post",
    data: formData.toString(),
    config: {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    },
  });
};

export const getPublishedNewsList = (category) => {
  return request({
    url: "/news/list",
    method: "get",
    data: { category }
  });
};

export const getNewsDetail = (id) => {
  return request({
    url: `/news/detail/${id}`,
    method: "get"
  });
};

export const addNews = (data) => {
  return request({
    url: "/news/add",
    method: "post",
    data
  });
};

export const updateNews = (data) => {
  return request({
    url: "/news/edit",
    method: "post",
    data
  });
};

export const submitNews = (id) => {
  return request({
    url: `/news/submit/${id}`,
    method: "post"
  });
};

export const publishNews = (id) => {
  return request({
    url: `/news/publish/${id}`,
    method: "post"
  });
};

export const rejectNews = (id, rejectReason) => {
  const formData = new URLSearchParams()
  formData.append('rejectReason', rejectReason)
  return request({
    url: `/news/reject/${id}`,
    method: "post",
    data: formData.toString(),
    config: {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    }
  });
};

export const deleteNews = (id) => {
  return request({
    url: `/news/delete/${id}`,
    method: "post"
  });
};

export const getStatistics = () => {
  return request({
    url: "/news/statistics",
    method: "get"
  });
};

// 文件上传
export const uploadImage = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: "/upload/image",
    method: "post",
    data: formData,
    config: {
      headers: {
        // 不要手动设置 Content-Type，让浏览器自动设置（包含 boundary）
        // "Content-Type": "multipart/form-data",
      },
    },
  });
};

export const uploadFile = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: "/upload/file",
    method: "post",
    data: formData,
    config: {
      headers: {
        // 不要手动设置 Content-Type，让浏览器自动设置（包含 boundary）
        // "Content-Type": "multipart/form-data",
      },
    },
  });
};

// 操作日志
export const getOperationLogList = (data) => {
  const formData = new URLSearchParams()
  if (data.page) formData.append('page', data.page)
  if (data.size) formData.append('size', data.size)
  if (data.keyword) formData.append('keyword', data.keyword)
  if (data.operationType) formData.append('operationType', data.operationType)
  if (data.operationModule) formData.append('operationModule', data.operationModule)
  if (data.userRole) formData.append('userRole', data.userRole)
  if (data.startTime) formData.append('startTime', data.startTime)
  if (data.endTime) formData.append('endTime', data.endTime)
  
  return request({
    url: "/operationLog/list",
    method: "post",
    data: formData.toString(),
    config: {
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
      },
    },
  });
};

export const getOperationLogById = (id) => {
  return request({
    url: `/operationLog/${id}`,
    method: "get"
  });
};

