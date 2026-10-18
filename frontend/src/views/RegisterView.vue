<template>
  <div class="auth-page">
    <div class="auth-container">
      <header class="auth-header">
        <h1>Регистрация</h1>
        <p>Создайте аккаунт клиента</p>
      </header>

      <form @submit.prevent="handleSubmit" class="auth-form">
        <div class="form-group">
          <label for="fullName">Полное имя</label>
          <input
            type="text"
            id="fullName"
            v-model="form.fullName"
            class="input"
            placeholder="Иванов Иван Иванович"
            required
          />
        </div>

        <div class="form-group">
          <label for="phoneNumber">Телефон</label>
          <input
            type="tel"
            id="phoneNumber"
            v-model="form.phoneNumber"
            class="input"
            placeholder="+7 (999) 123-45-67"
            required
          />
        </div>

        <div class="form-group">
          <label for="username">Имя пользователя</label>
          <input
            type="text"
            id="username"
            v-model="form.username"
            class="input"
            placeholder="ivanov_ivan (минимум 3 символа)"
            required
            minlength="3"
            autocomplete="username"
          />
        </div>

        <div class="form-group">
          <label for="email">Email</label>
          <input
            type="email"
            id="email"
            v-model="form.email"
            class="input"
            placeholder="ivanov@example.com"
            required
            autocomplete="email"
          />
        </div>

        <div class="form-group">
          <label for="password">Пароль</label>
          <input
            type="password"
            id="password"
            v-model="form.password"
            class="input"
            placeholder="Минимум 6 символов"
            required
            minlength="6"
            autocomplete="new-password"
          />
        </div>

        <div class="form-group">
          <label for="confirmPassword">Подтверждение пароля</label>
          <input
            type="password"
            id="confirmPassword"
            v-model="form.confirmPassword"
            class="input"
            placeholder="Повторите пароль"
            required
            autocomplete="new-password"
          />
        </div>

        <div v-if="error" class="error-message">
          {{ error }}
        </div>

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
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { authApi } from '@/api/auth'

const router = useRouter()
const authStore = useAuthStore()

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
      username: form.username,
      email: form.email,
      password: form.password,
      fullName: form.fullName,
      phoneNumber: form.phoneNumber
    })

    authStore.setAuth(response)
    router.push('/client-portal')
  } catch (err: unknown) {
    if (err instanceof Error) {
      error.value = err.message || 'Ошибка при регистрации'
    } else if (typeof err === 'object' && err !== null && 'message' in err) {
      error.value = (err as { message: string }).message || 'Ошибка при регистрации'
    } else {
      error.value = 'Ошибка при регистрации'
    }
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
