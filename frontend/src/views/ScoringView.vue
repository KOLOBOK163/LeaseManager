<template>
  <div class="scoring-page">
    <header class="page-header">
      <h1>Скоринг клиентов</h1>
    </header>

    <section class="detail-section">
      <h2>Требуют ручной проверки</h2>

      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
      </div>

      <div v-else-if="pendingReviews.length === 0" class="empty-state">
        <p>Нет скорингов, требующих проверки</p>
      </div>

      <div v-else class="table-container">
        <table class="table">
          <thead>
            <tr>
              <th>Клиент</th>
              <th>Балл</th>
              <th>Дата проверки</th>
              <th class="text-end">Действия</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in pendingReviews" :key="item.id">
              <td>
                <router-link :to="`/clients/${item.clientId}`" class="link">
                  {{ item.clientName }}
                </router-link>
              </td>
              <td>
                <span :class="getScoreClass(item.score)" class="score-badge">
                  {{ item.score }}
                </span>
              </td>
              <td>{{ formatDate(item.checkedDate) }}</td>
              <td class="actions-cell">
                <button class="btn-sm btn-approve" @click="approve(item)">
                  Одобрить
                </button>
                <button class="btn-sm btn-reject" @click="reject(item)">
                  Отклонить
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { scoringApi, type Scoring } from '@/types/scoring'

const pendingReviews = ref<Scoring[]>([])
const loading = ref(false)

// --- ИСХОДНАЯ ЛОГИКА ---
const loadPendingReviews = async () => {
  loading.value = true
  try {
    pendingReviews.value = await scoringApi.getPendingReviews()
  } catch (error) {
    console.error('Failed to load pending reviews:', error)
  } finally {
    loading.value = false
  }
}

const approve = async (scoring: Scoring) => {
  const comment = prompt('Комментарий к одобрению:')
  if (!comment) return

  try {
    await scoringApi.approve(scoring.id, comment)
    alert('Скоринг одобрен')
    await loadPendingReviews()
  } catch (error) {
    console.error('Failed to approve:', error)
    alert('Ошибка при одобрении')
  }
}

const reject = async (scoring: Scoring) => {
  const reason = prompt('Причина отказа:')
  if (!reason) return

  try {
    await scoringApi.reject(scoring.id, reason)
    alert('Скоринг отклонён')
    await loadPendingReviews()
  } catch (error) {
    console.error('Failed to reject:', error)
    alert('Ошибка при отклонении')
  }
}

// Адаптировано под новые CSS-классы визуала, но с вашей исходной логикой порогов
const getScoreClass = (score: number) => {
  if (score >= 70) return 'score-success'
  if (score >= 50) return 'score-warning'
  return 'score-error'
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('ru-RU')
}

onMounted(() => {
  loadPendingReviews()
})
</script>

<style scoped>
/* --- НОВЫЙ ВИЗУАЛ --- */
.scoring-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-5, 1.5rem) var(--spacing-4, 1rem);
}

.page-header {
  margin-bottom: var(--spacing-5, 1.5rem);
}

.page-header h1 {
  font-size: var(--font-size-3xl, 1.875rem);
  margin: 0;
  font-weight: 700;
  color: var(--color-text, #0f172a);
}

.detail-section {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
  padding: var(--spacing-4, 1rem);
}

.detail-section h2 {
  font-size: var(--font-size-lg, 1.125rem);
  font-weight: 600;
  margin: 0 0 var(--spacing-4, 1rem) 0;
  padding-bottom: var(--spacing-3, 0.75rem);
  border-bottom: 1px solid var(--color-border, #e2e8f0);
  color: var(--color-text, #0f172a);
}

.loading-state,
.empty-state {
  padding: var(--spacing-6, 1.5rem);
  text-align: center;
  color: var(--color-text-secondary, #64748b);
}

.table-container {
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: var(--font-size-sm, 0.875rem);
}

.table th,
.table td {
  padding: var(--spacing-3, 0.75rem);
  text-align: left;
  border-bottom: 1px solid var(--color-border, #e2e8f0);
}

.table th {
  font-weight: 600;
  color: var(--color-text-secondary, #64748b);
  background: var(--color-background, #f8fafc);
}

.text-end {
  text-align: right;
}

.link {
  color: var(--color-accent, #3b82f6);
  font-weight: 500;
  text-decoration: none;
}

.link:hover {
  color: var(--color-accent-hover, #2563eb);
  text-decoration: underline;
}

.score-badge {
  font-weight: 700;
  font-size: var(--font-size-lg, 1.125rem);
}

.score-success {
  color: #16a34a; /* var(--color-success) */
}

.score-warning {
  color: #d97706; /* var(--color-warning) */
}

.score-error {
  color: #dc2626; /* var(--color-error) */
}

.actions-cell {
  display: flex;
  gap: var(--spacing-2, 0.5rem);
  justify-content: flex-end;
}

.btn-sm {
  padding: var(--spacing-1, 0.25rem) var(--spacing-2, 0.5rem);
  font-size: var(--font-size-sm, 0.875rem);
  border-radius: var(--radius-sm, 4px);
  border: 1px solid transparent;
  cursor: pointer;
  transition: all var(--transition-base, 0.2s);
  font-weight: 500;
}

.btn-approve {
  background: #16a34a;
  color: white;
}

.btn-approve:hover {
  background: #15803d;
}

.btn-reject {
  background: var(--color-surface, #ffffff);
  color: #dc2626;
  border: 1px solid #fecaca;
}

.btn-reject:hover {
  background: #fef2f2;
  border-color: #dc2626;
}

@media (max-width: 768px) {
  .scoring-page {
    padding: var(--spacing-4, 1rem) var(--spacing-3, 0.75rem);
  }

  .page-header h1 {
    font-size: var(--font-size-2xl, 1.5rem);
  }
  
  .actions-cell {
    flex-direction: column;
  }
  
  .btn-sm {
    width: 100%;
  }
}
</style>