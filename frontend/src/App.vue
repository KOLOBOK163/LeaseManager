<template>
  <div id="app">
    <Header v-if="isAuthenticated" />
    <main :class="{ 'app-main': isAuthenticated }">
      <router-view />
    </main>
    <ToastHost />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import Header from '@/components/Header.vue'
import ToastHost from '@/components/ToastHost.vue'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const isAuthenticated = computed(() => authStore.isAuthenticated)
</script>

<style>
#app {
  min-height: 100vh;
  background-color: #f8f9fa;
}

.app-main {
  max-width: 1400px;
  margin: 0 auto;
  padding: 1.5rem 1rem;
}
</style>
