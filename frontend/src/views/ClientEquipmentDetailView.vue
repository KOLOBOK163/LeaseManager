<template>
  <div class="detail-page">
    <nav class="breadcrumb">
      <button @click="goBack" class="back-link">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="19" y1="12" x2="5" y2="12"/>
          <polyline points="12 19 5 12 12 5"/>
        </svg>
        Назад к списку
      </button>
    </nav>

    <!-- Загрузка -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>Загрузка</p>
    </div>

    <!-- Ошибка -->
    <div v-else-if="error" class="error-state">
      <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <p>{{ error }}</p>
      <button @click="loadEquipment" class="btn-retry">Повторить</button>
    </div>

    <!-- Контент -->
    <article v-else-if="equipment" class="equipment-detail">
      <header class="detail-header">
        <div class="header-content">
          <h1>{{ equipment.name }}</h1>
          <span class="category-badge">{{ equipment.categoryName }}</span>
        </div>
      </header>

      <section class="detail-section">
        <h2 class="section-title">Характеристики</h2>
        <dl class="specs-grid">
          <div class="spec-item">
            <dt>Производитель</dt>
            <dd>{{ equipment.manufacturer || '—' }}</dd>
          </div>
          <div class="spec-item">
            <dt>Модель</dt>
            <dd>{{ equipment.model || '—' }}</dd>
          </div>
          <div class="spec-item">
            <dt>Серийный номер</dt>
            <dd>{{ equipment.serialNumber || '—' }}</dd>
          </div>
          <div class="spec-item">
            <dt>Год выпуска</dt>
            <dd>{{ equipment.yearOfManufacture || '—' }}</dd>
          </div>
        </dl>
      </section>

      <section v-if="equipment.description" class="detail-section">
        <h2 class="section-title">Описание</h2>
        <p class="description">{{ equipment.description }}</p>
      </section>
    </article>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { clientPortalApi } from '@/api/clientPortal'
import type { ClientEquipmentResponse } from '@/types/clientPortal'

const route = useRoute()
const router = useRouter()

const equipment = ref<ClientEquipmentResponse | null>(null)
const loading = ref(false)
const error = ref<string | null>(null)

const equipmentId = Number(route.params.id)

async function loadEquipment() {
  loading.value = true
  error.value = null

  try {
    equipment.value = await clientPortalApi.getMyEquipmentById(equipmentId)
  } catch (err: any) {
    console.error('Ошибка загрузки:', err)
    error.value = 'Не удалось загрузить информацию'
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/client-portal')
}

onMounted(() => {
  loadEquipment()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

.detail-page {
  --color-text: #0a0a0a;
  --color-text-secondary: #525252;
  --color-border: #e5e5e5;
  --color-surface: #ffffff;
  --color-accent: #2563eb;
  --color-accent-hover: #1d4ed8;
  --spacing-unit: 8px;
  
  font-family: 'Inter', system-ui, sans-serif;
  max-width: 900px;
  margin: 0 auto;
  padding: calc(var(--spacing-unit) * 4);
  color: var(--color-text);
}

/* Breadcrumb */
.breadcrumb {
  margin-bottom: calc(var(--spacing-unit) * 4);
}

.back-link {
  display: inline-flex;
  align-items: center;
  gap: calc(var(--spacing-unit) * 1);
  padding: calc(var(--spacing-unit) * 1) 0;
  background: none;
  border: none;
  font-size: 0.875rem;
  font-weight: 500;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: color 0.2s, gap 0.2s;
}

.back-link:hover {
  color: var(--color-accent);
  gap: calc(var(--spacing-unit) * 1.5);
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

.error-state p {
  font-size: 0.9375rem;
  color: var(--color-text-secondary);
  margin: 0;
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

/* Detail */
.equipment-detail {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  padding: calc(var(--spacing-unit) * 4);
}

.detail-header {
  margin-bottom: calc(var(--spacing-unit) * 5);
  padding-bottom: calc(var(--spacing-unit) * 4);
  border-bottom: 1px solid var(--color-border);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: calc(var(--spacing-unit) * 2);
}

.header-content h1 {
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: -0.03em;
  margin: 0;
  line-height: 1.2;
}

.category-badge {
  font-size: 0.8125rem;
  font-weight: 500;
  color: var(--color-accent);
  white-space: nowrap;
  letter-spacing: 0.01em;
}

/* Section */
.detail-section {
  margin-bottom: calc(var(--spacing-unit) * 5);
}

.detail-section:last-child {
  margin-bottom: 0;
}

.section-title {
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  color: var(--color-text-secondary);
  margin: 0 0 calc(var(--spacing-unit) * 3) 0;
}

/* Specs */
.specs-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: calc(var(--spacing-unit) * 3) calc(var(--spacing-unit) * 4);
  margin: 0;
}

.spec-item {
  display: flex;
  flex-direction: column;
  gap: calc(var(--spacing-unit) * 1);
}

.spec-item dt {
  font-size: 0.8125rem;
  font-weight: 500;
  color: var(--color-text-secondary);
  margin: 0;
}

.spec-item dd {
  font-size: 1.0625rem;
  font-weight: 600;
  color: var(--color-text);
  margin: 0;
  letter-spacing: -0.01em;
}

/* Description */
.description {
  font-size: 0.9375rem;
  line-height: 1.6;
  color: var(--color-text);
  margin: 0;
  max-width: 65ch;
}

/* Responsive */
@media (max-width: 768px) {
  .detail-page {
    padding: calc(var(--spacing-unit) * 3);
  }

  .equipment-detail {
    padding: calc(var(--spacing-unit) * 3);
  }

  .header-content {
    flex-direction: column;
  }

  .header-content h1 {
    font-size: 1.5rem;
  }

  .specs-grid {
    grid-template-columns: 1fr;
    gap: calc(var(--spacing-unit) * 2.5);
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
