<template>
  <div class="portal">
    <header class="portal-header">
      <div class="header-content">
        <div class="header-title">
          <h1>{{ username }}</h1>
          <div class="equipment-count">
            <span class="count-number">{{ totalEquipment }}</span>
            <span class="count-label">{{ equipmentLabel }}</span>
          </div>
        </div>
      </div>
    </header>

    <!-- Загрузка -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>Загрузка оборудования</p>
    </div>

    <!-- Ошибка -->
    <div v-else-if="error" class="error-state">
      <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <p class="error-message">{{ error }}</p>
      <button @click="loadEquipment" class="btn-retry">Повторить</button>
    </div>

    <!-- Оборудование -->
    <main v-else-if="equipment.length > 0" class="equipment-list">
      <article
        v-for="item in equipment"
        :key="item.id"
        class="equipment-item"
        @click="viewEquipmentDetail(item.id)"
      >
        <div class="item-header">
          <h2>{{ item.name }}</h2>
          <span class="category">{{ item.categoryName }}</span>
        </div>

        <dl class="item-specs">
          <div v-if="item.manufacturer" class="spec">
            <dt>Производитель</dt>
            <dd>{{ item.manufacturer }}</dd>
          </div>
          <div v-if="item.model" class="spec">
            <dt>Модель</dt>
            <dd>{{ item.model }}</dd>
          </div>
          <div v-if="item.serialNumber" class="spec">
            <dt>Серийный номер</dt>
            <dd>{{ item.serialNumber }}</dd>
          </div>
          <div v-if="item.yearOfManufacture" class="spec">
            <dt>Год выпуска</dt>
            <dd>{{ item.yearOfManufacture }}</dd>
          </div>
        </dl>

        <div class="item-action">
          <span class="action-text">Открыть</span>
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="5" y1="12" x2="19" y2="12"/>
            <polyline points="12 5 19 12 12 19"/>
          </svg>
        </div>
      </article>
    </main>

    <!-- Пустое состояние -->
    <div v-else class="empty-state">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <rect x="2" y="7" width="20" height="15" rx="2"/>
        <path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/>
      </svg>
      <h2>Оборудование не найдено</h2>
      <p>Здесь появится информация о вашем арендованном оборудовании</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { clientPortalApi } from '@/api/clientPortal'
import type { ClientEquipmentResponse } from '@/types/clientPortal'

const router = useRouter()
const authStore = useAuthStore()

const equipment = ref<ClientEquipmentResponse[]>([])
const loading = ref(false)
const error = ref<string | null>(null)

const username = computed(() => authStore.username)
const totalEquipment = computed(() => equipment.value.length)
const equipmentLabel = computed(() => {
  const count = totalEquipment.value
  if (count === 1) return 'единица'
  if (count >= 2 && count <= 4) return 'единицы'
  return 'единиц'
})

async function loadEquipment() {
  loading.value = true
  error.value = null

  try {
    equipment.value = await clientPortalApi.getMyEquipment()
  } catch (err: any) {
    console.error('Ошибка загрузки оборудования:', err)
    error.value = 'Не удалось загрузить оборудование'
  } finally {
    loading.value = false
  }
}

function viewEquipmentDetail(equipmentId: number) {
  router.push(`/client-portal/equipment/${equipmentId}`)
}

onMounted(() => {
  loadEquipment()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

.portal {
  --color-text: #0a0a0a;
  --color-text-secondary: #525252;
  --color-border: #e5e5e5;
  --color-surface: #ffffff;
  --color-accent: #2563eb;
  --color-accent-hover: #1d4ed8;
  --spacing-unit: 8px;
  
  font-family: 'Inter', system-ui, sans-serif;
  max-width: 1200px;
  margin: 0 auto;
  padding: calc(var(--spacing-unit) * 4);
  color: var(--color-text);
}

/* Header */
.portal-header {
  margin-bottom: calc(var(--spacing-unit) * 6);
  padding-bottom: calc(var(--spacing-unit) * 4);
  border-bottom: 1px solid var(--color-border);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.header-title h1 {
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: -0.03em;
  margin: 0 0 calc(var(--spacing-unit) * 2) 0;
  line-height: 1.2;
}

.equipment-count {
  display: flex;
  align-items: baseline;
  gap: calc(var(--spacing-unit) * 1.5);
}

.count-number {
  font-size: 3rem;
  font-weight: 700;
  letter-spacing: -0.04em;
  line-height: 1;
  color: var(--color-accent);
}

.count-label {
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--color-text-secondary);
  text-transform: lowercase;
}

/* Loading */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: calc(var(--spacing-unit) * 3);
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-accent);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  font-size: 0.875rem;
  color: var(--color-text-secondary);
  margin: 0;
}

/* Error */
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: calc(var(--spacing-unit) * 2);
}

.error-state svg {
  color: #dc2626;
}

.error-message {
  font-size: 0.9375rem;
  color: var(--color-text-secondary);
  margin: 0;
  text-align: center;
  max-width: 400px;
}

.btn-retry {
  margin-top: calc(var(--spacing-unit) * 2);
  padding: calc(var(--spacing-unit) * 1.5) calc(var(--spacing-unit) * 3);
  background: var(--color-accent);
  color: white;
  border: none;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-retry:hover {
  background: var(--color-accent-hover);
}

.btn-retry:active {
  transform: translateY(1px);
}

/* Equipment List */
.equipment-list {
  display: grid;
  gap: calc(var(--spacing-unit) * 3);
}

.equipment-item {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  padding: calc(var(--spacing-unit) * 3);
  cursor: pointer;
  transition: all 0.2s;
}

.equipment-item:hover {
  border-color: var(--color-accent);
  transform: translateX(calc(var(--spacing-unit) * 1));
}

.equipment-item:active {
  transform: translateX(calc(var(--spacing-unit) * 0.5));
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: calc(var(--spacing-unit) * 2);
  margin-bottom: calc(var(--spacing-unit) * 3);
  padding-bottom: calc(var(--spacing-unit) * 2);
  border-bottom: 1px solid var(--color-border);
}

.item-header h2 {
  font-size: 1.25rem;
  font-weight: 600;
  letter-spacing: -0.02em;
  margin: 0;
  line-height: 1.3;
}

.category {
  font-size: 0.8125rem;
  font-weight: 500;
  color: var(--color-accent);
  white-space: nowrap;
  letter-spacing: 0.01em;
}

/* Specs */
.item-specs {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: calc(var(--spacing-unit) * 2) calc(var(--spacing-unit) * 4);
  margin: 0 0 calc(var(--spacing-unit) * 3) 0;
}

.spec {
  display: flex;
  flex-direction: column;
  gap: calc(var(--spacing-unit) * 0.5);
}

.spec dt {
  font-size: 0.75rem;
  font-weight: 500;
  color: var(--color-text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin: 0;
}

.spec dd {
  font-size: 0.9375rem;
  font-weight: 500;
  color: var(--color-text);
  margin: 0;
}

/* Action */
.item-action {
  display: flex;
  align-items: center;
  gap: calc(var(--spacing-unit) * 1);
  padding-top: calc(var(--spacing-unit) * 2);
  border-top: 1px solid var(--color-border);
  color: var(--color-accent);
  font-size: 0.875rem;
  font-weight: 500;
  transition: gap 0.2s;
}

.equipment-item:hover .item-action {
  gap: calc(var(--spacing-unit) * 2);
}

.action-text {
  letter-spacing: 0.01em;
}

/* Empty State */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: calc(var(--spacing-unit) * 2);
  text-align: center;
}

.empty-state svg {
  color: var(--color-border);
}

.empty-state h2 {
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--color-text);
  margin: 0;
  letter-spacing: -0.01em;
}

.empty-state p {
  font-size: 0.9375rem;
  color: var(--color-text-secondary);
  margin: 0;
  max-width: 400px;
  line-height: 1.5;
}

/* Responsive */
@media (max-width: 768px) {
  .portal {
    padding: calc(var(--spacing-unit) * 3);
  }

  .header-title h1 {
    font-size: 1.5rem;
  }

  .count-number {
    font-size: 2.5rem;
  }

  .item-specs {
    grid-template-columns: 1fr;
    gap: calc(var(--spacing-unit) * 2);
  }

  .equipment-item {
    padding: calc(var(--spacing-unit) * 2.5);
  }
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
</style>
