<template>
  <div class="auth-page">
    <div class="auth-container">
      <header class="auth-header">
        <h1>Вход</h1>
        <p>LeaseManager</p>
      </header>

      <div class="tabs">
        <button
          type="button"
          :class="{ active: tab === 'client' }"
          @click="tab = 'client'"
        >
          Клиент
        </button>
        <button
          type="button"
          :class="{ active: tab === 'staff' }"
          @click="tab = 'staff'"
        >
          Сотрудник
        </button>
      </div>

      <form v-if="tab === 'client'" class="auth-form" @submit.prevent="handleClientLogin">
        <div class="form-group">
          <label for="username">Имя пользователя</label>
          <input id="username" v-model="form.username" type="text" class="input" required />
        </div>
        <div class="form-group">
          <label for="password">Пароль</label>
          <input id="password" v-model="form.password" type="password" class="input" required />
        </div>

        <div v-if="error" class="error-message">{{ error }}</div>

        <button type="submit" class="btn btn-primary" :disabled="isLoading">
          {{ isLoading ? 'Вход...' : 'Войти' }}
        </button>
      </form>

      <div v-else class="auth-form staff-login">
        <p class="staff-login-text">
          Сотрудники входят через Keycloak. Нажмите кнопку ниже, чтобы перейти на страницу входа.
        </p>
        <div v-if="error" class="error-message">{{ error }}</div>
        <button type="button" class="btn btn-primary" :disabled="isLoading" @click="handleStaffLogin">
          {{ isLoading ? 'Перенаправление...' : 'Войти через Keycloak' }}
        </button>
      </div>

      <footer v-if="tab === 'client'" class="auth-footer">
        <p>Нет аккаунта? <router-link to="/register" class="link">Зарегистрироваться</router-link></p>
      </footer>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'
import { loginOidc } from '@/lib/oidc'

const router = useRouter()
const authStore = useAuthStore()

const tab = ref<'client' | 'staff'>('client')
const form = reactive({ username: '', password: '' })
const error = ref('')
const isLoading = ref(false)

const handleClientLogin = async () => {
  error.value = ''
  isLoading.value = true
  try {
    const response = await authApi.login(form)
    authStore.setAuth(response)
    router.push(response.role === 'CLIENT' ? '/client-portal' : '/dashboard')
  } catch (err: any) {
    error.value = err.response?.data?.message || err.message || 'Ошибка при входе'
  } finally {
    isLoading.value = false
  }
}

const handleStaffLogin = async () => {
  error.value = ''
  isLoading.value = true
  try {

    await loginOidc()
  } catch (err: any) {
    error.value = err.message || 'Ошибка при подключении к Keycloak'
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-4);
  background: var(--color-background);
}

.auth-container {
  width: 100%;
  max-width: 400px;
}

.auth-header {
  margin-bottom: var(--spacing-5);
  text-align: center;
}

.auth-header h1 {
  font-size: var(--font-size-3xl);
  margin-bottom: var(--spacing-1);
}

.auth-header p {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.auth-form {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  padding: var(--spacing-4);
}

.auth-form.staff-login {
  text-align: center;
}

.staff-login-text {
  font-size: var(--font-size-sm);
  color: var(--color-text);
  margin-bottom: var(--spacing-3);
}

.form-group {
  margin-bottom: var(--spacing-3);
}

.form-group:last-of-type {
  margin-bottom: var(--spacing-4);
}

.form-group label {
  display: block;
  margin-bottom: var(--spacing-1);
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-text);
}

.error-message {
  padding: var(--spacing-2);
  margin-bottom: var(--spacing-3);
  background: #fee2e2;
  color: var(--color-error);
  font-size: var(--font-size-sm);
  border-left: 3px solid var(--color-error);
}

.btn-primary {
  width: 100%;
  padding: var(--spacing-2);
  background: var(--color-accent);
  color: white;
  border: none;
  font-weight: 500;
  transition: background var(--transition-base);
}

.btn-primary:hover:not(:disabled) {
  background: var(--color-accent-hover);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.auth-footer {
  margin-top: var(--spacing-3);
  text-align: center;
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.link {
  color: var(--color-accent);
  font-weight: 500;
  transition: color var(--transition-base);
}

.link:hover {
  color: var(--color-accent-hover);
}

@media (max-width: 480px) {
  .auth-page {
    padding: var(--spacing-3);
  }

  .auth-header h1 {
    font-size: var(--font-size-2xl);
  }

  .auth-form {
    padding: var(--spacing-3);
  }
}

.tabs {
  display: flex;
  margin-bottom: var(--spacing-3);
}

.tabs button {
  flex: 1;
  padding: var(--spacing-2);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  cursor: pointer;
  font-weight: 500;
  transition: all var(--transition-base);
}

.tabs button.active {
  background: var(--color-accent);
  color: white;
  border-color: var(--color-accent);
}
</style>
