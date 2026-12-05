import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { AuthResponse } from '@/types/auth'

import type { User as OidcUser } from 'oidc-client-ts'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref<string | null>(localStorage.getItem('accessToken'))
  const user = ref<{
    userId: number
    username: string
    role: string
    email: string
  } | null>(null)

  const isAuthenticated = computed(() => !!accessToken.value)
  const userRole = computed(() => user.value?.role || null)
  const username = computed(() => user.value?.username || null)

  function setAuth(authResponse: AuthResponse) {
    accessToken.value = authResponse.accessToken
    user.value = {
      userId: authResponse.userId,
      username: authResponse.username,
      role: authResponse.role,
      email: ''
    }
    localStorage.setItem('accessToken', authResponse.accessToken)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  function setAuthFromOidc(oidcUser: OidcUser) {

    let realmRoles: string[] = []
    let username = 'unknown'
    let email = ''

    const atToken = oidcUser.access_token
    if (atToken) {
      const parts = atToken.split('.')
      if (parts.length === 3) {
        try {
          const payload = JSON.parse(atob(parts[1]))
          realmRoles = payload.realm_access?.roles || []
          username = payload.preferred_username || 'unknown'
          email = payload.email || ''
        } catch (e) {
          console.error('Failed to decode access_token:', e)
        }
      }
    }

    const profile = oidcUser.profile as {
      realm_access?: { roles?: string[] }
      preferred_username?: string
      email?: string
    } | undefined
    if (!realmRoles.length && profile?.realm_access?.roles) {
      realmRoles = profile.realm_access.roles
    }
    if (username === 'unknown' && profile?.preferred_username) {
      username = profile.preferred_username
    }
    if (!email && profile?.email) {
      email = profile.email
    }

    const hasRealmRole = (name: string) =>
      realmRoles.includes(name) || realmRoles.includes('ROLE_' + name)

    const role = hasRealmRole('ADMIN') ? 'ADMIN' : hasRealmRole('MANAGER') ? 'MANAGER' : 'CLIENT'

    console.log('Decoded access_token realm roles:', realmRoles, 'Final role:', role)

    accessToken.value = oidcUser.access_token
    user.value = {
      userId: 0,
      username,
      role,
      email
    }
    localStorage.setItem('accessToken', oidcUser.access_token)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  function logout() {
    accessToken.value = null
    user.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('user')
  }

  function initAuth() {
    const token = localStorage.getItem('accessToken')
    const userStr = localStorage.getItem('user')
    if (token && !user.value) {
      accessToken.value = token
      if (userStr) {
        try {
          user.value = JSON.parse(userStr)
        } catch {
          user.value = null
        }
      }
    }
  }

  return {
    accessToken,
    user,
    userRole,
    username,
    isAuthenticated,
    setAuth,
    setAuthFromOidc,
    logout,
    initAuth
  }
})
