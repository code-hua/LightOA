import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, UserRole } from '@/types'

export const useUserStore = defineStore('user', () => {
  const user = ref<User | null>(null)
  const isLoggedIn = computed(() => !!user.value)
  const role = computed(() => user.value?.role || 'employee')
  const isAdmin = computed(() => role.value === 'admin')
  const isManager = computed(() => role.value === 'manager' || role.value === 'admin')

  function setUser(u: User) {
    user.value = u
  }

  function logout() {
    user.value = null
    localStorage.removeItem('sso_token')
    localStorage.removeItem('sso_user')
  }

  function loadFromStorage() {
    const saved = localStorage.getItem('sso_user')
    if (saved) {
      try {
        user.value = JSON.parse(saved)
      } catch {}
    }
  }

  return { user, isLoggedIn, role, isAdmin, isManager, setUser, logout, loadFromStorage }
})
