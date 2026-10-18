<template>
  <div class="payment-schedules-page">
    <header class="page-header">
      <h1>График платежей по договору № {{ contractNumber }}</h1>
      <div class="header-actions">
        <button class="btn btn-primary" @click="showRegisterPaymentModal = true">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="me-1">
            <path d="M8 4a.5.5 0 0 1 .5.5v3h3a.5.5 0 0 1 0 1h-3v3a.5.5 0 0 1-1 0v-3h-3a.5.5 0 0 1 0-1h3v-3A.5.5 0 0 1 8 4z"/>
          </svg>
          Регистрация платежа
        </button>
        <button class="btn btn-secondary" @click="$router.push('/contracts')">
          Назад к договорам
        </button>
      </div>
    </header>

    <!-- Статистика -->
    <div class="stats-grid">
      <div class="stat-card border-success">
        <dt>Всего платежей</dt>
        <dd>{{ schedules.length }}</dd>
      </div>
      <div class="stat-card border-success">
        <dt>Оплачено</dt>
        <dd class="success">{{ paidCount }}</dd>
      </div>
      <div class="stat-card border-warning">
        <dt>Ожидают оплаты</dt>
        <dd class="warning">{{ pendingCount }}</dd>
      </div>
      <div class="stat-card border-danger">
        <dt>Просрочено</dt>
        <dd class="error">{{ overdueCount }}</dd>
      </div>
    </div>

    <!-- Таблица платежей -->
    <div class="table-section">
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
      </div>

      <div v-else-if="schedules.length === 0" class="empty-state">
        <p>График платежей не найден</p>
      </div>

      <div v-else class="table-container">
        <table class="table">
          <thead>
            <tr>
              <th>№</th>
              <th>Дата платежа</th>
              <th>Сумма</th>
              <th>Основной долг</th>
              <th>Проценты</th>
              <th>Статус</th>
              <th class="text-end">Действия</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="schedule in schedules" :key="schedule.id" :class="{ 'row-overdue': schedule.overdue }">
              <td><strong>{{ schedule.periodNumber }}</strong></td>
              <td :class="{ 'text-danger fw-bold': schedule.overdue && !isPaid(schedule.status) }">
                {{ formatDate(schedule.paymentDate) }}
                <span v-if="schedule.overdue && !isPaid(schedule.status)" class="badge badge-error ms-1">
                  Просрочено
                </span>
              </td>
              <td>{{ formatMoney(schedule.totalAmount) }}</td>
              <td>{{ formatMoney(schedule.principalPart) }}</td>
              <td>{{ formatMoney(schedule.interestPart) }}</td>
              <td>
                <span :class="statusBadgeClass(schedule.status)">
                  {{ statusLabel(schedule.status) }}
                </span>
              </td>
              <td class="actions-cell">
                <button 
                  v-if="!isPaid(schedule.status) && !isCancelled(schedule.status)" 
                  class="btn btn-sm btn-success" 
                  @click="markAsPaid(schedule)"
                  :disabled="submittingId === schedule.id"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="me-1">
                    <path d="M16 8A8 8 0 1 1 0 8a8 8 0 0 1 16 0zm-3.97-3.03a.75.75 0 0 0-1.08.022L7.477 9.417 5.384 7.323a.75.75 0 0 0-1.06 1.06L6.97 11.03a.75.75 0 0 0 1.079-.02l3.992-4.99a.75.75 0 0 0-.01-1.05z"/>
                  </svg>
                  {{ submittingId === schedule.id ? '...' : 'Оплатить' }}
                </button>
                <button 
                  v-if="!isPaid(schedule.status) && !isCancelled(schedule.status)" 
                  class="btn btn-sm btn-outline-secondary ms-1" 
                  @click="cancelSchedule(schedule)"
                  :disabled="submittingId === schedule.id"
                >
                  Отменить
                </button>
              </td>
            </tr>
          </tbody>
          <tfoot>
            <tr class="total-row">
              <td><strong>Итого:</strong></td>
              <td></td>
              <td><strong>{{ formatMoney(totalAmount) }}</strong></td>
              <td><strong>{{ formatMoney(totalPrincipal) }}</strong></td>
              <td><strong>{{ formatMoney(totalInterest) }}</strong></td>
              <td></td>
              <td></td>
            </tr>
          </tfoot>
        </table>
      </div>
    </div>

    <!-- Модальное окно оплаты -->
    <div v-if="showPaymentModal" class="modal-overlay" @click="showPaymentModal = false">
      <div class="modal-content modal-sm" @click.stop>
        <header class="modal-header">
          <h2>Подтверждение оплаты</h2>
          <button @click="showPaymentModal = false" class="btn-close">&times;</button>
        </header>
        <div class="modal-body">
          <p class="mb-2">Платёж № <strong>{{ selectedSchedule?.periodNumber }}</strong></p>
          <p class="mb-3">Сумма: <strong>{{ formatMoney(selectedSchedule?.totalAmount || 0) }}</strong></p>
          <div class="form-group">
            <label for="paymentComment">Комментарий (необязательно)</label>
            <textarea id="paymentComment" class="input" v-model="paymentComment" rows="3" placeholder="Введите комментарий"></textarea>
          </div>
          <div class="modal-footer">
            <button @click="showPaymentModal = false" class="btn btn-secondary">Отмена</button>
            <button @click="confirmPayment" class="btn btn-success" :disabled="submitting">
              {{ submitting ? 'Сохранение...' : 'Подтвердить оплату' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- Модальное окно регистрации платежа -->
    <div v-if="showRegisterPaymentModal" class="modal-overlay" @click="showRegisterPaymentModal = false">
      <div class="modal-content" @click.stop>
        <header class="modal-header">
          <h2>Регистрация платежа от лизингополучателя</h2>
          <button @click="showRegisterPaymentModal = false" class="btn-close">&times;</button>
        </header>
        <form @submit.prevent="submitRegisteredPayment" class="modal-body">
          <div class="form-group">
            <label for="scheduleId">График платежа *</label>
            <select id="scheduleId" v-model.number="registerForm.scheduleId" class="input" required>
              <option value="" disabled>Выберите график</option>
              <option v-for="s in pendingSchedules" :key="s.id" :value="s.id">
                № {{ s.periodNumber }} от {{ formatDate(s.paymentDate) }} - {{ formatMoney(s.totalAmount) }}
              </option>
            </select>
          </div>

          <div class="form-group">
            <label for="amount">Сумма платежа *</label>
            <input id="amount" v-model.number="registerForm.amount" type="number" step="0.01" class="input" required />
          </div>

          <div class="form-group">
            <label for="paymentDate">Дата поступления *</label>
            <input id="paymentDate" v-model="registerForm.paymentDate" type="datetime-local" class="input" required />
          </div>

          <div class="form-group">
            <label for="paymentType">Тип платежа</label>
            <select id="paymentType" v-model="registerForm.paymentType" class="input">
              <option value="PRINCIPAL">Основной долг</option>
              <option value="INTEREST">Проценты</option>
              <option value="PENALTY">Штраф/пеня</option>
              <option value="ADDITIONAL">Дополнительно</option>
            </select>
          </div>

          <div class="form-group">
            <label for="paymentMethod">Способ оплаты</label>
            <select id="paymentMethod" v-model="registerForm.paymentMethod" class="input">
              <option value="BANK_TRANSFER">Безналичный расчёт</option>
              <option value="CASH">Наличные</option>
              <option value="CARD">Банковская карта</option>
            </select>
          </div>

          <div class="form-group">
            <label for="documentNumber">Номер документа</label>
            <input id="documentNumber" v-model="registerForm.documentNumber" type="text" class="input" placeholder="Платёжное поручение №..." />
          </div>

          <div class="form-group">
            <label for="comment">Комментарий</label>
            <textarea id="comment" v-model="registerForm.comment" class="input" rows="3" placeholder="Комментарий к платежу"></textarea>
          </div>

          <div class="modal-footer">
            <button type="button" @click="showRegisterPaymentModal = false" class="btn btn-secondary">Отмена</button>
            <button type="submit" class="btn btn-primary" :disabled="submittingRegister">
              {{ submittingRegister ? 'Сохранение...' : 'Зарегистрировать платёж' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { paymentScheduleApi, type PaymentSchedule, type MarkAsPaidRequest, type PaymentType, type PaymentMethod } from '@/types/payment-schedule'

const route = useRoute()
const router = useRouter()

const contractId = computed(() => Number(route.params.contractId))
const contractNumber = ref('')

const schedules = ref<PaymentSchedule[]>([])
const loading = ref(true)
const submittingId = ref<number | null>(null)
const submitting = ref(false)
const submittingRegister = ref(false)
const showPaymentModal = ref(false)
const showRegisterPaymentModal = ref(false)
const selectedSchedule = ref<PaymentSchedule | null>(null)
const paymentComment = ref('')

const registerForm = reactive({
  scheduleId: 0,
  amount: 0,
  paymentDate: new Date().toISOString().slice(0, 16),
  paymentType: 'PRINCIPAL' as PaymentType,
  paymentMethod: 'BANK_TRANSFER' as PaymentMethod,
  documentNumber: '',
  comment: ''
})

const pendingSchedules = computed(() => {
  return schedules.value.filter(s => s.status === 'PENDING' || s.status === 'OVERDUE')
})

const loadSchedules = async () => {
  loading.value = true
  try {
    // Загружаем график платежей
    schedules.value = await paymentScheduleApi.getSchedulesByContractId(contractId.value)

    // Загружаем информацию о договоре для получения номера
    const { contractApi } = await import('@/types/contract')
    const contract = await contractApi.getContractById(contractId.value)
    contractNumber.value = contract.contractNumber
  } catch (error) {
    console.error('Failed to load payment schedules:', error)
  } finally {
    loading.value = false
  }
}

const markAsPaid = (schedule: PaymentSchedule) => {
  selectedSchedule.value = schedule
  paymentComment.value = ''
  showPaymentModal.value = true
}

const confirmPayment = async () => {
  if (!selectedSchedule.value) return
  submitting.value = true
  try {
    const request: MarkAsPaidRequest = paymentComment.value ? { comment: paymentComment.value } : {}
    await paymentScheduleApi.markAsPaid(selectedSchedule.value.id, request)
    showPaymentModal.value = false
    await loadSchedules()
  } catch (error) {
    console.error('Failed to mark as paid:', error)
    alert('Ошибка при подтверждении оплаты')
  } finally {
    submitting.value = false
  }
}

const cancelSchedule = async (schedule: PaymentSchedule) => {
  if (!confirm(`Отменить платёж № ${schedule.periodNumber}?`)) return
  submittingId.value = schedule.id
  try {
    await paymentScheduleApi.cancelSchedule(schedule.id)
    await loadSchedules()
  } catch (error) {
    console.error('Failed to cancel schedule:', error)
    alert('Ошибка при отмене платежа')
  } finally {
    submittingId.value = null
  }
}

const submitRegisteredPayment = async () => {
  submittingRegister.value = true
  try {
    const { paymentApi } = await import('@/types/payment-schedule')
    await paymentApi.registerPayment({
      scheduleId: registerForm.scheduleId,
      amount: registerForm.amount,
      paymentDate: registerForm.paymentDate,
      paymentType: registerForm.paymentType,
      paymentMethod: registerForm.paymentMethod,
      documentNumber: registerForm.documentNumber || undefined,
      comment: registerForm.comment || undefined
    })
    showRegisterPaymentModal.value = false
    // Сброс формы
    registerForm.scheduleId = 0
    registerForm.amount = 0
    registerForm.documentNumber = ''
    registerForm.comment = ''
    await loadSchedules()
    alert('Платёж успешно зарегистрирован')
  } catch (error) {
    console.error('Failed to register payment:', error)
    alert('Ошибка при регистрации платежа')
  } finally {
    submittingRegister.value = false
  }
}

const isPaid = (status: string) => status === 'PAID'
const isCancelled = (status: string) => status === 'CANCELLED'

const paidCount = computed(() => schedules.value.filter(s => s.status === 'PAID').length)
const pendingCount = computed(() => schedules.value.filter(s => s.status === 'PENDING').length)
const overdueCount = computed(() => schedules.value.filter(s => s.overdue || s.status === 'OVERDUE').length)

const totalAmount = computed(() => schedules.value.reduce((sum, s) => sum + s.totalAmount, 0))
const totalPrincipal = computed(() => schedules.value.reduce((sum, s) => sum + s.principalPart, 0))
const totalInterest = computed(() => schedules.value.reduce((sum, s) => sum + s.interestPart, 0))

const statusBadgeClass = (status: string) => {
  const classes: Record<string, string> = {
    PENDING: 'badge bg-secondary',
    PAID: 'badge bg-success',
    OVERDUE: 'badge bg-danger',
    PARTIAL: 'badge bg-warning text-dark',
    CANCELLED: 'badge bg-dark'
  }
  return classes[status] || 'badge bg-secondary'
}

const statusLabel = (status: string) => {
  const labels: Record<string, string> = {
    PENDING: 'Ожидает',
    PAID: 'Оплачен',
    OVERDUE: 'Просрочен',
    PARTIAL: 'Частично',
    CANCELLED: 'Отменен'
  }
  return labels[status] || status
}

const formatMoney = (amount: number) => {
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    minimumFractionDigits: 0
  }).format(amount)
}

const formatDate = (dateString: string) => {
  if (!dateString) return '—'
  return new Date(dateString).toLocaleDateString('ru-RU')
}

onMounted(() => {
  loadSchedules()
})
</script>

<style scoped>
.payment-schedules-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--spacing-5, 1.5rem) var(--spacing-4, 1rem);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-5, 1.5rem);
  gap: var(--spacing-3, 0.75rem);
  flex-wrap: wrap;
}

.page-header h1 {
  font-size: var(--font-size-3xl, 1.875rem);
  margin: 0;
}

.header-actions {
  display: flex;
  gap: var(--spacing-2, 0.5rem);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-4, 1rem);
  margin-bottom: var(--spacing-5, 1.5rem);
}

.stat-card {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  padding: var(--spacing-4, 1rem);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-2, 0.5rem);
  transition: transform 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-card dt {
  font-size: var(--font-size-xs, 0.75rem);
  font-weight: 500;
  text-transform: uppercase;
  color: var(--color-text-secondary, #64748b);
  letter-spacing: 0.05em;
}

.stat-card dd {
  margin: 0;
  font-size: var(--font-size-3xl, 1.875rem);
  font-weight: 700;
  line-height: 1.2;
  color: var(--color-text, #0f172a);
}

.stat-card dd.success { color: #16a34a; }
.stat-card dd.warning { color: #d97706; }
.stat-card dd.error { color: #dc2626; }

.stat-card.border-success { border-color: #16a34a; }
.stat-card.border-warning { border-color: #d97706; }
.stat-card.border-danger { border-color: #dc2626; }

.table-section {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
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

.row-overdue {
  background: rgba(239, 68, 68, 0.05);
}

.row-overdue td {
  border-bottom-color: #fecaca;
}

.actions-cell {
  display: flex;
  gap: var(--spacing-1, 0.25rem);
  justify-content: flex-end;
}

.total-row {
  background: var(--color-background, #f8fafc);
  font-weight: 600;
}

.ms-1 { margin-left: var(--spacing-1, 0.25rem); }
.mb-2 { margin-bottom: var(--spacing-2, 0.5rem); }
.mb-3 { margin-bottom: var(--spacing-3, 0.75rem); }

/* Кнопки */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-2, 0.5rem);
  padding: var(--spacing-2, 0.5rem) var(--spacing-3, 0.75rem);
  font-size: var(--font-size-sm, 0.875rem);
  font-weight: 500;
  border-radius: var(--radius-sm, 4px);
  cursor: pointer;
  transition: all var(--transition-base, 0.2s);
  border: 1px solid transparent;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary {
  background: var(--color-accent, #3b82f6);
  color: white;
}
.btn-primary:hover:not(:disabled) { background: var(--color-accent-hover, #2563eb); }

.btn-secondary {
  background: var(--color-surface, #ffffff);
  color: var(--color-text, #0f172a);
  border-color: var(--color-border, #e2e8f0);
}
.btn-secondary:hover:not(:disabled) { background: var(--color-background, #f8fafc); }

.btn-success {
  background: #16a34a;
  color: white;
}
.btn-success:hover:not(:disabled) { background: #15803d; }

.btn-outline-secondary {
  background: transparent;
  color: var(--color-text, #0f172a);
  border-color: var(--color-border, #e2e8f0);
}
.btn-outline-secondary:hover:not(:disabled) {
  background: var(--color-background, #f8fafc);
  border-color: var(--color-text-secondary, #94a3b8);
}

.btn-sm {
  padding: var(--spacing-1, 0.25rem) var(--spacing-2, 0.5rem);
  font-size: var(--font-size-xs, 0.75rem);
}

/* Бейджи */
.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
}
.badge-success { background: #dcfce7; color: #166534; }
.badge-neutral { background: #f1f5f9; color: #475569; }
.badge-warning { background: #fef3c7; color: #92400e; }
.badge-error { background: #fee2e2; color: #991b1b; }
.badge-dark { background: #334155; color: #f8fafc; }

/* Модальные окна */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: var(--spacing-4, 1rem);
}

.modal-content {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
  max-width: 600px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.modal-content.modal-sm {
  max-width: 400px;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-4, 1rem);
  border-bottom: 1px solid var(--color-border, #e2e8f0);
}

.modal-header h2 {
  font-size: var(--font-size-xl, 1.25rem);
  margin: 0;
  font-weight: 600;
}

.btn-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  line-height: 1;
  color: var(--color-text-secondary, #64748b);
  cursor: pointer;
  padding: 0;
  width: 2rem;
  height: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm, 4px);
}
.btn-close:hover {
  background: var(--color-background, #f8fafc);
  color: var(--color-text, #0f172a);
}

.modal-body {
  padding: var(--spacing-4, 1rem);
}

.form-group {
  margin-bottom: var(--spacing-4, 1rem);
}

.form-group label {
  display: block;
  font-size: var(--font-size-sm, 0.875rem);
  font-weight: 500;
  margin-bottom: var(--spacing-2, 0.5rem);
  color: var(--color-text, #0f172a);
}

.input, select.input, textarea.input {
  width: 100%;
  padding: var(--spacing-2, 0.5rem) var(--spacing-3, 0.75rem);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-sm, 4px);
  background: var(--color-background, #f8fafc);
  color: var(--color-text, #0f172a);
  font-size: var(--font-size-sm, 0.875rem);
  transition: border-color var(--transition-base, 0.2s);
}

.input:focus, select.input:focus, textarea.input:focus {
  outline: none;
  border-color: var(--color-accent, #3b82f6);
  background: var(--color-surface, #ffffff);
}

textarea.input {
  resize: vertical;
  min-height: 80px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-3, 0.75rem);
  padding-top: var(--spacing-4, 1rem);
  border-top: 1px solid var(--color-border, #e2e8f0);
}

@media (max-width: 768px) {
  .payment-schedules-page {
    padding: var(--spacing-4, 1rem) var(--spacing-3, 0.75rem);
  }

  .page-header {
    flex-direction: column;
    align-items: stretch;
  }

  .page-header h1 {
    font-size: var(--font-size-2xl, 1.5rem);
  }

  .header-actions {
    flex-direction: column;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>