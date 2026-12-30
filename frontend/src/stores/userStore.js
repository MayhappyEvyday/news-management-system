import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || '{}')
  }),
  
  actions: {
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    
    setUser(user) {
      this.user = user
      localStorage.setItem('user', JSON.stringify(user))
    },
    
    // 更新用户头像
    updateUserAvatar(avatarUrl) {
      if (this.user && this.user.id) {
        this.user.avatar = avatarUrl
        localStorage.setItem('user', JSON.stringify(this.user))
      }
    },
    
    // 更新用户信息（部分更新）
    updateUserInfo(updates) {
      if (this.user && this.user.id) {
        Object.assign(this.user, updates)
        localStorage.setItem('user', JSON.stringify(this.user))
      }
    },
    
    logout() {
      this.token = ''
      this.user = {}
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})

