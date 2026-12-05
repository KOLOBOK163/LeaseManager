<template>
  <div class="callback-page">
    <p>Обработка авторизации...</p>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { handleCallback } from '@/lib/oidc'
import { authApi } from '@/api/auth'

const router = useRouter()
const authStore = useAuthStore()

onMounted(async () => {
  try {
    const user = await handleCallback()
    if (user) {
      authStore.setAuthFromOidc(user)
      await authApi.verifyOidcToken(user.access_token)
    }
    const role = authStore.userRole
    console.log('Callback: user=', authStore.user, 'role=', role)
    if (role === 'CLIENT') {
      router.push('/client-portal')
    } else {
      router.push('/dashboard')
    }
  } catch (e) {
    console.error('OIDC callback failed:', e)
    router.push('/login')
  }
})
</script>

<style scoped>
.callback-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
  font-size: var(--font-size-lg);
  color: var(--color-text-secondary);
}
</style>
