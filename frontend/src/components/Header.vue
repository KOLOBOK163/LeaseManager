<template>
  <header class="header">
    <div class="header-container">
      <router-link to="/" class="brand">
        LeaseManager
      </router-link>

      <nav class="nav" v-if="!isClient">
        <router-link to="/dashboard" class="nav-link">Главная</router-link>
        <router-link to="/equipment" class="nav-link">Оборудование</router-link>
        <router-link to="/clients" class="nav-link">Клиенты</router-link>
        <router-link to="/contracts" class="nav-link">Договоры</router-link>
        <router-link to="/scoring" class="nav-link">Скоринг</router-link>
        <router-link to="/incidents" class="nav-link">Инциденты</router-link>
        <router-link v-if="isAdmin" to="/admin/users" class="nav-link">Пользователи</router-link>
        <router-link v-if="isAdmin" to="/audit" class="nav-link">Аудит</router-link>
      </nav>

      <nav class="nav" v-else>
        <router-link to="/client-portal" class="nav-link">Мой кабинет</router-link>
      </nav>

      <div class="header-actions">
        <div v-if="currentUser" class="user-info">
          <span class="user-name">{{ currentUser.username }}</span>
          <span class="user-role">{{ roleLabel }}</span>
        </div>
        <button @click="logout" class="btn-logout">
          Выйти
        </button>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const currentUser = computed(() => authStore.user)
const isAdmin = computed(() => authStore.user?.role === 'ADMIN')
const isClient = computed(() => authStore.user?.role === 'CLIENT')

const roleLabel = computed(() => {
  const role = authStore.user?.role
  if (role === 'ADMIN') return 'Администратор'
  if (role === 'MANAGER') return 'Менеджер'
  if (role === 'CLIENT') return 'Клиент'
  return ''
})

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.header {
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 var(--spacing-4);
  display: flex;
  align-items: center;
  gap: var(--spacing-6);
  height: 60px;
}

.brand {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text);
  letter-spacing: -0.02em;
  transition: color var(--transition-base);
}

.brand:hover {
  color: var(--color-accent);
}

.nav {
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
  flex: 1;
}

.nav-link {
  padding: var(--spacing-2) var(--spacing-3);
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-text-secondary);
  transition: color var(--transition-base);
  position: relative;
}

.nav-link:hover {
  color: var(--color-text);
}

.nav-link.router-link-active {
  color: var(--color-accent);
}

.nav-link.router-link-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: var(--spacing-3);
  right: var(--spacing-3);
  height: 2px;
  background: var(--color-accent);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
}

.user-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 2px;
}

.user-name {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text);
}

.user-role {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
}

.btn-logout {
  padding: var(--spacing-2) var(--spacing-3);
  background: none;
  border: 1px solid var(--color-border);
  color: var(--color-text);
  font-size: var(--font-size-sm);
  font-weight: 500;
  transition: all var(--transition-base);
}

.btn-logout:hover {
  background: var(--color-background);
  border-color: var(--color-border-strong);
}

@media (max-width: 1024px) {
  .nav {
    display: none;
  }

  .header-container {
    justify-content: space-between;
  }
}

@media (max-width: 640px) {
  .user-info {
    display: none;
  }

  .header-container {
    padding: 0 var(--spacing-3);
  }
}
</style>
