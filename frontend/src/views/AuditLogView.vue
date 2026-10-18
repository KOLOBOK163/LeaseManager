<template>
  <div class="audit-log-page">
    <header class="page-header">
      <h1>Журнал аудита</h1>
    </header>

    <!-- Фильтры -->
    <div class="filters-section">
      <div class="filters-grid">
        <div class="form-group">
          <label for="filterAction">Действие</label>
          <select id="filterAction" v-model="filters.action" class="input">
            <option value="">Все действия</option>
            <option value="CREATE">Создание</option>
            <option value="UPDATE">Обновление</option>
            <option value="DELETE">Удаление</option>
            <option value="LOGIN">Вход</option>
            <option value="LOGOUT">Выход</option>
            <option value="STATUS_CHANGE">Смена статуса</option>
          </select>
        </div>

        <div class="form-group">
          <label for="filterStartDate">Дата от</label>
          <input id="filterStartDate" v-model="filters.startDate" type="date" class="input" />
        </div>

        <div class="form-group">
          <label for="filterEndDate">Дата до</label>
          <input id="filterEndDate" v-model="filters.endDate" type="date" class="input" />
        </div>

        <div class="form-group filter-actions">
          <button @click="resetFilters" class="btn btn-secondary w-full" style="margin-bottom: var(--spacing-2);">
            Сбросить
          </button>
          <button @click="applyFilters" class="btn btn-primary w-full">
            Применить
          </button>
        </div>
      </div>
    </div>

    <!-- Лог -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>Загрузка данных...</p>
    </div>

    <div v-else-if="logs.length === 0" class="empty-state">
      <p>Записи не найдены</p>
    </div>

    <div v-else class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th style="width: 180px">Дата и время</th>
            <th style="width: 150px">Пользователь</th>
            <th style="width: 130px">Действие</th>
            <th style="width: 120px">Сущность</th>
            <th>Описание</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in logs" :key="log.id">
            <td>{{ formatDateTime(log.timestamp) }}</td>
            <td>{{ log.username }}</td>
            <td>
              <span :class="getActionClass(log.action)" class="badge">
                {{ getActionLabel(log.action) }}
              </span>
            </td>
            <td>{{ log.entityType || '—' }}</td>
            <td class="details-cell">{{ log.description || '—' }}</td>
          </tr>
        </tbody>
      </table>

      <!-- Пагинация -->
      <div class="pagination-container">
        <div class="text-muted">
          Показано {{ logs.length }} из {{ totalItems }} записей
        </div>
        <nav>
          <ul class="pagination">
            <li class="page-item" :class="{ disabled: currentPage === 0 }">
              <button class="page-link" @click="changePage(currentPage - 1)" :disabled="currentPage === 0">
                Назад
              </button>
            </li>
            <li class="page-item active">
              <span class="page-link">{{ currentPage + 1 }}</span>
            </li>
            <li class="page-item" :class="{ disabled: currentPage >= totalPages - 1 }">
              <button class="page-link" @click="changePage(currentPage + 1)" :disabled="currentPage >= totalPages - 1">
                Вперёд
              </button>
            </li>
          </ul>
        </nav>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { auditApi, type AuditLog } from '@/types/audit'

const logs = ref<AuditLog[]>([])
const loading = ref(false)

// ВОССТАНОВЛЕНО: Переменные для серверной пагинации
const currentPage = ref(0)
const totalPages = ref(0)
const totalItems = ref(0)

// ВОССТАНОВЛЕНО: Фильтры, включая даты
const filters = reactive({
  action: '',
  startDate: '',
  endDate: ''
})

// ВОССТАНОВЛЕНО: Серверный запрос с пагинацией и фильтрами
const loadLogs = async (page: number = 0) => {
  loading.value = true
  try {
    const response = await auditApi.getLogsWithFilters(
      {
        action: filters.action && filters.action.trim() !== '' ? filters.action : undefined,
        startDate: filters.startDate && filters.startDate.trim() !== '' ? `${filters.startDate}T00:00:00` : undefined,
        endDate: filters.endDate && filters.endDate.trim() !== '' ? `${filters.endDate}T23:59:59` : undefined
      },
      page
    )

    logs.value = response.logs
    currentPage.value = response.currentPage
    totalPages.value = response.totalPages
    totalItems.value = response.totalItems
  } catch (error) {
    console.error('Failed to load audit logs:', error)
  } finally {
    loading.value = false
  }
}

const applyFilters = () => {
  currentPage.value = 0 // Сброс на первую страницу при новом поиске
  loadLogs(0)
}

const changePage = (page: number) => {
  if (page >= 0 && page < totalPages.value) {
    loadLogs(page)
  }
}

const resetFilters = () => {
  filters.action = ''
  filters.startDate = ''
  filters.endDate = ''
  applyFilters()
}

// ВОССТАНОВЛЕНО: Полный список действий и классов для бейджей
const getActionLabel = (action: string) => {
  const labels: Record<string, string> = {
    CREATE: 'Создание',
    UPDATE: 'Обновление',
    DELETE: 'Удаление',
    LOGIN: 'Вход',
    LOGOUT: 'Выход',
    STATUS_CHANGE: 'Смена статуса',
    APPROVE: 'Одобрение',
    REJECT: 'Отклонение',
    EXPORT: 'Экспорт',
    VIEW: 'Просмотр'
  }
  return labels[action] || action
}

const getActionClass = (action: string) => {
  const classes: Record<string, string> = {
    CREATE: 'badge-success',
    UPDATE: 'badge-primary',
    DELETE: 'badge-danger',
    LOGIN: 'badge-info',
    LOGOUT: 'badge-secondary',
    STATUS_CHANGE: 'badge-warning',
    APPROVE: 'badge-success',
    REJECT: 'badge-danger',
    EXPORT: 'badge-info',
    VIEW: 'badge-secondary'
  }
  return `badge ${classes[action] || 'badge-secondary'}`
}

const formatDateTime = (dateString: string) => {
  return new Date(dateString).toLocaleString('ru-RU', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
/* НОВЫЙ ДИЗАЙН (сохранен из редизайна, но адаптирован) */
.audit-log-page {
  max-width: 1400px;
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

.filters-section {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
  padding: var(--spacing-4, 1rem);
  margin-bottom: var(--spacing-4, 1rem);
}

.filters-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-3, 0.75rem);
  align-items: end;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  font-size: var(--font-size-sm, 0.875rem);
  font-weight: 500;
  margin-bottom: var(--spacing-2, 0.5rem);
  color: var(--color-text, #0f172a);
}

.input {
  padding: var(--spacing-2, 0.5rem) var(--spacing-3, 0.75rem);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-sm, 4px);
  background: var(--color-background, #f8fafc);
  color: var(--color-text, #0f172a);
  font-size: var(--font-size-sm, 0.875rem);
  transition: border-color var(--transition-base, 0.2s);
}

.input:focus {
  outline: none;
  border-color: var(--color-accent, #3b82f6);
}

.filter-actions {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-2, 0.5rem);
}

.w-full {
  width: 100%;
}

.btn-primary {
  background: var(--color-accent, #3b82f6);
  color: white;
  border: none;
  padding: var(--spacing-2, 0.5rem) var(--spacing-3, 0.75rem);
  border-radius: var(--radius-sm, 4px);
  font-weight: 500;
  cursor: pointer;
  transition: opacity var(--transition-base, 0.2s);
}

.btn-primary:hover {
  opacity: 0.9;
}

.btn-secondary {
  background: var(--color-surface, #ffffff);
  color: var(--color-text, #0f172a);
  border: 1px solid var(--color-border, #e2e8f0);
  padding: var(--spacing-2, 0.5rem) var(--spacing-3, 0.75rem);
  border-radius: var(--radius-sm, 4px);
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base, 0.2s);
}

.btn-secondary:hover {
  background: var(--color-background, #f8fafc);
}

.loading-state,
.empty-state {
  padding: var(--spacing-8, 2rem);
  text-align: center;
  color: var(--color-text-secondary, #64748b);
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
}

.table-container {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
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

.table tbody tr:hover {
  background: var(--color-background, #f8fafc);
}

.details-cell {
  max-width: 300px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* Стили для бейджей */
.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.02em;
}

.badge-success { background: #dcfce7; color: #166534; }
.badge-primary { background: #dbeafe; color: #1e40af; }
.badge-danger { background: #fee2e2; color: #991b1b; }
.badge-warning { background: #fef3c7; color: #92400e; }
.badge-info { background: #e0f2fe; color: #075985; }
.badge-secondary { background: #f1f5f9; color: #475569; }

/* Пагинация */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-3, 0.75rem) var(--spacing-4, 1rem);
  border-top: 1px solid var(--color-border, #e2e8f0);
}

.pagination {
  display: flex;
  list-style: none;
  padding: 0;
  margin: 0;
  gap: var(--spacing-1, 0.25rem);
}

.page-link {
  padding: var(--spacing-1, 0.25rem) var(--spacing-3, 0.75rem);
  border: 1px solid var(--color-border, #e2e8f0);
  background: var(--color-surface, #ffffff);
  color: var(--color-text, #0f172a);
  border-radius: var(--radius-sm, 4px);
  cursor: pointer;
  font-size: var(--font-size-sm, 0.875rem);
  transition: all var(--transition-base, 0.2s);
}

.page-link:hover:not(:disabled) {
  background: var(--color-background, #f8fafc);
  border-color: var(--color-accent, #3b82f6);
}

.page-link:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-item.active .page-link {
  background: var(--color-accent, #3b82f6);
  color: white;
  border-color: var(--color-accent, #3b82f6);
}

@media (max-width: 768px) {
  .audit-log-page {
    padding: var(--spacing-4, 1rem) var(--spacing-3, 0.75rem);
  }

  .page-header h1 {
    font-size: var(--font-size-2xl, 1.5rem);
  }

  .filters-grid {
    grid-template-columns: 1fr;
  }

  .details-cell {
    max-width: 150px;
  }
  
  .pagination-container {
    flex-direction: column;
    gap: var(--spacing-3, 0.75rem);
  }
}
</style>