<template>
  <div class="auth-page">
    <div class="auth-container">
      <header class="auth-header">
        <h1>{{ isInviteFlow ? 'Завершение регистрации' : 'Регистрация' }}</h1>
        <p>{{ isInviteFlow ? 'Задайте пароль для входа' : 'Создайте аккаунт клиента' }}</p>
      </header>

      <form class="auth-form" @submit.prevent="handleSubmit">
        <template v-if="!isInviteFlow">
          <div class="form-group">
            <label for="fullName">Полное имя</label>
            <input v-model="form.fullName" type="text" class="input" required />
          </div>
          <div class="form-group">
            <label for="phoneNumber">Телефон</label>
            <input v-model="form.phoneNumber" type="tel" class="input" required />
          </div>
          <div class="form-group">
            <label for="username">Имя пользователя</label>
            <input v-model="form.username" type="text" class="input" minlength="3" required />
          </div>
          <div class="form-group">
            <label for="email">Email</label>
            <input v-model="form.email" type="email" class="input" required />
          </div>
        </template>

        <div class="form-group">
          <label for="password">Пароль</label>
          <input v-model="form.password" type="password" class="input" minlength="6" required />
        </div>
        <div class="form-group">
          <label for="confirmPassword">Подтверждение пароля</label>
          <input v-model="form.confirmPassword" type="password" class="input" required />
        </div>

        <div v-if="error" class="error-message">{{ error }}</div>

        <button type="submit" class="btn btn-primary" :disabled="isLoading">
          {{ isLoading ? 'Создание аккаунта...' : 'Зарегистрироваться' }}
        </button>
      </form>

      <footer class="auth-footer">
        <p>Уже есть аккаунт? <router-link to="/login" class="link">Войти</router-link></p>
      </footer>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const inviteToken = computed(() => (route.query.inviteToken as string) || '')
const isInviteFlow = computed(() => !!inviteToken.value)

const form = reactive({
  fullName: '',
  phoneNumber: '',
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const error = ref('')
const isLoading = ref(false)

const handleSubmit = async () => {
  error.value = ''
  if (form.password !== form.confirmPassword) {
    error.value = 'Пароли не совпадают'
    return
  }
  if (form.password.length < 6) {
    error.value = 'Пароль должен быть не менее 6 символов'
    return
  }

  isLoading.value = true
  try {
    const response = await authApi.register({
      username: isInviteFlow.value ? undefined : form.username,
      email: isInviteFlow.value ? undefined : form.email,
      password: form.password,
      fullName: isInviteFlow.value ? undefined : form.fullName,
      phoneNumber: isInviteFlow.value ? undefined : form.phoneNumber,
      inviteToken: inviteToken.value || undefined
    })

    authStore.setAuth(response)
    router.push('/client-portal')
  } catch (err: any) {
    error.value = err.response?.data?.message || err.message || 'Ошибка при регистрации'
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
  padding: var(--spacing-2) var(--spacing-3);
  margin-bottom: var(--spacing-3);
  background: #fee2e2;
  color: var(--color-error);
  font-size: var(--font-size-sm);
  border-left: 3px solid var(--color-error);
}

.btn-primary {
  width: 100%;
  padding: var(--spacing-2) var(--spacing-3);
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
</style>
