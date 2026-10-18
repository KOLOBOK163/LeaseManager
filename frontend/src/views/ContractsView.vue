<template>
  <div class="contracts-page">
    <header class="page-header">
      <h1>Договоры</h1>
      <div class="header-actions">
        <button class="btn btn-outline" @click="handleExportAll" :disabled="exportingAll">
          <span v-if="exportingAll" class="spinner-sm"></span>
          <svg v-else xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
            <path d="M.5 9.9a.5.5 0 0 1 .5.5v2.5a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-2.5a.5.5 0 0 1 1 0v2.5a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2v-2.5a.5.5 0 0 1 .5-.5z"/>
            <path d="M7.646 11.854a.5.5 0 0 0 .708 0l3-3a.5.5 0 0 0-.708-.708L8.5 10.293V1.5a.5.5 0 0 0-1 0v8.793L5.354 8.146a.5.5 0 1 0-.708.708l3 3z"/>
          </svg>
          Экспорт
        </button>
        <button @click="openCreateModal" class="btn btn-primary">
          <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
            <path d="M8 4a.5.5 0 0 1 .5.5v3h3a.5.5 0 0 1 0 1h-3v3a.5.5 0 0 1-1 0v-3h-3a.5.5 0 0 1 0-1h3v-3A.5.5 0 0 1 8 4z"/>
          </svg>
          Новый договор
        </button>
      </div>
    </header>

    <div class="filters-bar">
      <div class="search-group">
        <input
          type="search"
          v-model="searchQuery"
          @input="debouncedSearch"
          placeholder="Поиск по номеру, клиенту, оборудованию..."
          class="input"
        />
      </div>
      <div class="filter-group">
        <select v-model="selectedStatus" @change="loadContracts" class="input">
          <option value="">Все статусы</option>
          <option value="DRAFT">Черновик</option>
          <option value="ACTIVE">Активен</option>
          <option value="SUSPENDED">Приостановлен</option>
          <option value="CLOSED">Закрыт</option>
          <option value="CANCELLED">Отменен</option>
        </select>
        <span class="counter">Всего: {{ contracts.length }}</span>
      </div>
    </div>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <div v-else-if="contracts.length > 0" class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>Номер</th>
            <th>Клиент</th>
            <th>Оборудование</th>
            <th>Сумма</th>
            <th>Период</th>
            <th>Статус</th>
            <th class="text-end">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="contract in contracts" :key="contract.id">
            <td>
              <router-link :to="`/contracts/${contract.id}`" class="link">
                {{ contract.contractNumber }}
              </router-link>
            </td>
            <td>{{ contract.clientName }}</td>
            <td>{{ contract.equipmentName }}</td>
            <td>{{ formatMoney(contract.totalAmount) }}</td>
            <td>{{ formatDate(contract.startDate) }} — {{ formatDate(contract.endDate) }}</td>
            <td>
              <span :class="statusBadgeClass(contract.status)">
                {{ statusLabel(contract.status) }}
              </span>
            </td>
            <td class="text-end actions-cell">
              <button @click="showChangeStatusModal(contract)" class="btn-icon" title="Сменить статус">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                  <path d="M8 1a2 2 0 0 1 2 2v2H6V3a2 2 0 0 1 2-2zm3 4V3a3 3 0 1 0-6 0v2H3.36a1.5 1.5 0 0 0-1.483 1.277L.85 13.13A1.5 1.5 0 0 0 2.34 15h11.32a1.5 1.5 0 0 0 1.488-1.87l-1.04-4.853A1.5 1.5 0 0 0 12.64 5H11zm-4 7a1 1 0 1 1-2 0 1 1 0 0 1 2 0zm3-1a1 1 0 1 0 0 2 1 1 0 0 0 0-2z"/>
                </svg>
              </button>
              <button @click="editContract(contract)" class="btn-icon" title="Редактировать">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                  <path d="M12.146.146a.5.5 0 0 1 .708 0l3 3a.5.5 0 0 1 0 .708l-10 10a.5.5 0 0 1-.168.11l-5 2a.5.5 0 0 1-.65-.65l2-5a.5.5 0 0 1 .11-.168l10-10zM11.207 2.5 13.5 4.793 14.793 3.5 12.5 1.207 11.207 2.5zm1.586 3L10.5 3.207 4 9.707V10h.5a.5.5 0 0 1 .5.5v.5h.5a.5.5 0 0 1 .5.5v.5h.293l6.5-6.5zm-9.761 5.175-.106.106-1.528 3.821 3.821-1.528.106-.106A.5.5 0 0 1 5 12.5V12h-.5a.5.5 0 0 1-.5-.5V11h-.5a.5.5 0 0 1-.468-.325z"/>
                </svg>
              </button>
              <button @click="deleteContract(contract)" class="btn-icon btn-icon-danger" title="Удалить">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                  <path d="M5.5 5.5A.5.5 0 0 1 6 6v6a.5.5 0 0 1-1 0V6a.5.5 0 0 1 .5-.5zm2.5 0a.5.5 0 0 1 .5.5v6a.5.5 0 0 1-1 0V6a.5.5 0 0 1 .5-.5zm3 .5a.5.5 0 0 0-1 0v6a.5.5 0 0 0 1 0V6z"/>
                  <path d="M14.5 3a1 1 0 0 1-1 1H13v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V4h-.5a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1H6a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1h3.5a1 1 0 0 1 1 1v1zM4.118 4 4 4.059V13a1 1 0 0 0 1 1h6a1 1 0 0 0 1-1V4.059L11.882 4H4.118zM2.5 3V2h11v1h-11z"/>
                </svg>
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-else class="empty-state">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
        <polyline points="14 2 14 8 20 8"/>
        <line x1="16" y1="13" x2="8" y2="13"/>
        <line x1="16" y1="17" x2="8" y2="17"/>
        <polyline points="10 9 9 9 8 9"/>
      </svg>
      <p>Договоры не найдены</p>
    </div>

    <!-- Модальное окно создания/редактирования -->
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content modal-lg" @click.stop>
        <header class="modal-header">
          <h2>{{ showCreateModal ? 'Новый договор' : 'Редактирование договора' }}</h2>
          <button @click="closeModal" class="btn-close">&times;</button>
        </header>
        <form @submit.prevent="submitForm" class="modal-body">
          <div class="form-row">
            <div class="form-group">
              <label for="contractNumber">Номер договора</label>
              <input id="contractNumber" v-model="form.contractNumber" type="text" class="input" placeholder="Автоматически сгенерируется" />
              <small class="form-hint">Оставьте пустым для автогенерации</small>
            </div>
            <div class="form-group">
              <label for="clientId">Клиент *</label>
              <select id="clientId" v-model.number="form.clientId" class="input" required>
                <option value="" disabled>Выберите клиента</option>
                <option v-for="client in clients" :key="client.id" :value="client.id">
                  {{ client.fullName }}{{ client.companyName ? ' (' + client.companyName + ')' : '' }}
                </option>
              </select>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="equipmentId">Оборудование *</label>
              <select id="equipmentId" v-model.number="form.equipmentId" @change="onEquipmentChange" class="input" required>
                <option value="" disabled>Выберите оборудование</option>
                <option v-for="eq in equipment" :key="eq.id" :value="eq.id">
                  {{ eq.name }} ({{ statusLabel(eq.status) }})
                </option>
              </select>
            </div>
            <div class="form-group">
              <label for="totalAmount">Сумма договора *</label>
              <input id="totalAmount" v-model.number="form.totalAmount" type="number" step="0.01" class="input" required />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="startDate">Дата начала *</label>
              <input id="startDate" v-model="form.startDate" type="date" class="input" required />
            </div>
            <div class="form-group">
              <label for="endDate">Дата окончания *</label>
              <input id="endDate" v-model="form.endDate" type="date" class="input" required />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="interestRate">Процентная ставка (%)</label>
              <input id="interestRate" v-model.number="form.interestRate" type="number" step="0.01" class="input" />
            </div>
            <div class="form-group">
              <label for="periodMonths">Период платежей (мес.)</label>
              <input id="periodMonths" v-model.number="form.periodMonths" type="number" class="input" />
              <small class="form-hint">Автоматически рассчитывается из дат</small>
            </div>
          </div>

          <div v-if="monthlyPaymentPreview > 0" class="preview-alert">
            <h6 class="preview-title">📊 Предпросмотр расчёта (аннуитетные платежи)</h6>
            <div class="preview-grid">
              <div class="preview-item">
                <span class="preview-label">Ежемесячный платёж:</span>
                <strong>{{ formatMoney(monthlyPaymentPreview) }}</strong>
              </div>
              <div class="preview-item">
                <span class="preview-label">Количество платежей:</span>
                <strong>{{ form.periodMonths }} мес.</strong>
              </div>
              <div class="preview-item">
                <span class="preview-label">Общая сумма выплат:</span>
                <strong>{{ formatMoney(monthlyPaymentPreview * (form.periodMonths || 0)) }}</strong>
              </div>
            </div>
            <small class="form-hint">* График платежей будет автоматически сгенерирован после создания договора</small>
          </div>

          <div class="form-group">
            <label for="description">Описание</label>
            <textarea id="description" v-model="form.description" class="input" rows="3"></textarea>
          </div>

          <div class="modal-footer">
            <button type="button" @click="closeModal" class="btn btn-secondary">Отмена</button>
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              {{ submitting ? 'Сохранение...' : 'Сохранить' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Модальное окно смены статуса -->
    <div v-if="showStatusModal" class="modal-overlay" @click="showStatusModal = false">
      <div class="modal-content modal-sm" @click.stop>
        <header class="modal-header">
          <h2>Смена статуса</h2>
          <button @click="showStatusModal = false" class="btn-close">&times;</button>
        </header>
        <div class="modal-body">
          <p class="modal-contract-number"><strong>{{ selectedContract?.contractNumber }}</strong></p>
          <div class="form-group">
            <label for="newStatus">Новый статус:</label>
            <select id="newStatus" v-model="newStatus" class="input" required>
              <option value="DRAFT">Черновик</option>
              <option value="ACTIVE">Активен</option>
              <option value="SUSPENDED">Приостановлен</option>
              <option value="CLOSED">Закрыт</option>
              <option value="CANCELLED">Отменен</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showStatusModal = false" class="btn btn-secondary">Отмена</button>
          <button @click="submitStatusChange" class="btn btn-primary" :disabled="submittingStatus">
            {{ submittingStatus ? 'Сохранение...' : 'Применить' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { contractApi, type Contract, type CreateContractRequest, type UpdateContractRequest, type ContractStatus, type Client, type Equipment } from '@/types/contract'
import { exportApi, downloadFile } from '@/api/export'

const contracts = ref<Contract[]>([])
const clients = ref<Client[]>([])
const equipment = ref<Equipment[]>([])
const loading = ref(false)
const exportingAll = ref(false)
const selectedStatus = ref('')
const searchQuery = ref('')
const showCreateModal = ref(false)
const showEditModal = ref(false)
const showStatusModal = ref(false)
const submitting = ref(false)
const submittingStatus = ref(false)
const editingContractId = ref<number | null>(null)
const selectedContract = ref<Contract | null>(null)
const newStatus = ref<ContractStatus>('DRAFT')

const form = reactive<CreateContractRequest>({
  contractNumber: '',
  clientId: 0,
  equipmentId: 0,
  startDate: '',
  endDate: '',
  totalAmount: 0,
  interestRate: undefined,
  periodMonths: undefined,
  description: ''
})

const loadContracts = async () => {
  loading.value = true
  try {
    contracts.value = await contractApi.getContracts(
      selectedStatus.value || undefined,
      searchQuery.value || undefined
    )
  } catch (error) {
    console.error('Ошибка загрузки договоров:', error)
  } finally {
    loading.value = false
  }
}

let searchTimeout: ReturnType<typeof setTimeout>
const debouncedSearch = () => {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    loadContracts()
  }, 300)
}

const loadClients = async () => {
  try {
    clients.value = await contractApi.getClients()
  } catch (error) {
    console.error('Ошибка загрузки клиентов:', error)
  }
}

const loadEquipment = async () => {
  try {
    equipment.value = await contractApi.getEquipment()
  } catch (error) {
    console.error('Ошибка загрузки оборудования:', error)
  }
}

const onEquipmentChange = () => {
  const selectedEquipment = equipment.value.find(eq => eq.id === form.equipmentId)
  if (selectedEquipment) {
    form.totalAmount = Number(selectedEquipment.price)
  }
}

const calculateMonthsDifference = (startDate: string, endDate: string): number => {
  if (!startDate || !endDate) return 0
  const start = new Date(startDate)
  const end = new Date(endDate)
  if (end <= start) return 0
  const yearsDiff = end.getFullYear() - start.getFullYear()
  const monthsDiff = end.getMonth() - start.getMonth()
  return yearsDiff * 12 + monthsDiff
}

const calculateAnnuityPayment = (
  totalAmount: number,
  annualRate: number | undefined,
  periods: number
): number => {
  if (!totalAmount || !periods || periods <= 0) return 0
  if (!annualRate || annualRate === 0) {
    return totalAmount / periods
  }
  const monthlyRate = annualRate / 100 / 12
  const onePlusR = 1 + monthlyRate
  const onePlusRpowN = Math.pow(onePlusR, periods)
  const annuityFactor = (monthlyRate * onePlusRpowN) / (onePlusRpowN - 1)
  return totalAmount * annuityFactor
}

const monthlyPaymentPreview = ref<number>(0)

watch([() => form.startDate, () => form.endDate], ([startDate, endDate]) => {
  if (startDate && endDate) {
    const months = calculateMonthsDifference(startDate, endDate)
    if (months > 0) {
      form.periodMonths = months
    }
  }
})

watch(
  [() => form.totalAmount, () => form.interestRate, () => form.periodMonths],
  ([totalAmount, interestRate, periodMonths]) => {
    if (totalAmount && periodMonths && periodMonths > 0) {
      monthlyPaymentPreview.value = calculateAnnuityPayment(
        totalAmount,
        interestRate,
        periodMonths
      )
    } else {
      monthlyPaymentPreview.value = 0
    }
  }
)

const openCreateModal = () => {
  showCreateModal.value = true
  showEditModal.value = false
  editingContractId.value = null
  resetForm()
}

const editContract = (contract: Contract) => {
  editingContractId.value = contract.id
  form.contractNumber = contract.contractNumber
  form.clientId = contract.clientId
  form.equipmentId = contract.equipmentId
  form.startDate = contract.startDate
  form.endDate = contract.endDate
  form.totalAmount = Number(contract.totalAmount)
  form.interestRate = contract.interestRate ? Number(contract.interestRate) : undefined
  form.periodMonths = contract.paymentPeriodMonths || undefined
  form.description = contract.description || ''
  showEditModal.value = true
}

const submitForm = async () => {
  submitting.value = true
  try {
    if (editingContractId.value) {
      await contractApi.updateContract(editingContractId.value, form as UpdateContractRequest)
    } else {
      const requestData = {
        ...form,
        contractNumber: form.contractNumber?.trim() || null
      }
      const createdContract = await contractApi.createContract(requestData)
      
      if (form.periodMonths && form.periodMonths > 0) {
        try {
          await contractApi.generatePaymentSchedule(createdContract.id, form.periodMonths)
        } catch (error) {
          console.error('Ошибка генерации графика платежей:', error)
          alert('Договор создан, но не удалось сгенерировать график платежей. Вы можете сделать это позже.')
        }
      }
    }
    closeModal()
    loadContracts()
  } catch (error) {
    console.error('Ошибка сохранения договора:', error)
    alert('Ошибка при сохранении договора')
  } finally {
    submitting.value = false
  }
}

const showChangeStatusModal = (contract: Contract) => {
  selectedContract.value = contract
  newStatus.value = contract.status
  showStatusModal.value = true
}

const submitStatusChange = async () => {
  if (!selectedContract.value) return
  submittingStatus.value = true
  try {
    await contractApi.changeStatus(selectedContract.value.id, newStatus.value)
    showStatusModal.value = false
    loadContracts()
  } catch (error) {
    console.error('Ошибка смены статуса:', error)
    alert('Ошибка при смене статуса')
  } finally {
    submittingStatus.value = false
  }
}

const deleteContract = async (contract: Contract) => {
  if (!confirm(`Удалить договор "${contract.contractNumber}"?`)) return
  try {
    await contractApi.deleteContract(contract.id)
    loadContracts()
  } catch (error) {
    console.error('Ошибка удаления договора:', error)
    alert('Ошибка при удалении договора')
  }
}

const handleExportAll = async () => {
  exportingAll.value = true
  try {
    const blob = await exportApi.exportAllContracts()
    const filename = `contracts_${new Date().toISOString().split('T')[0]}.xlsx`
    downloadFile(blob, filename)
  } catch (error) {
    console.error('Ошибка экспорта договоров:', error)
    alert('Ошибка при экспорте договоров')
  } finally {
    exportingAll.value = false
  }
}

const closeModal = () => {
  showCreateModal.value = false
  showEditModal.value = false
  editingContractId.value = null
  resetForm()
}

const resetForm = () => {
  form.contractNumber = ''
  form.clientId = 0
  form.equipmentId = 0
  form.startDate = ''
  form.endDate = ''
  form.totalAmount = 0
  form.interestRate = undefined
  form.periodMonths = undefined
  form.description = ''
}

const statusBadgeClass = (status: string) => {
  const classes: Record<string, string> = {
    DRAFT: 'badge badge-secondary',
    ACTIVE: 'badge badge-success',
    SUSPENDED: 'badge badge-warning',
    CLOSED: 'badge badge-dark',
    CANCELLED: 'badge badge-danger'
  }
  return classes[status] || 'badge badge-secondary'
}

const statusLabel = (status: string) => {
  const labels: Record<string, string> = {
    DRAFT: 'Черновик',
    ACTIVE: 'Активен',
    SUSPENDED: 'Приостановлен',
    CLOSED: 'Закрыт',
    CANCELLED: 'Отменен',
    AVAILABLE: 'Доступно',
    LEASED: 'В лизинге',
    MAINTENANCE: 'На обслуживании',
    SOLD: 'Продано',
    WRITE_OFF: 'Списано'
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
  loadContracts()
  loadClients()
  loadEquipment()
})
</script>

<style scoped>
.contracts-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--spacing-5, 1.5rem) var(--spacing-4, 1rem);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-5, 1.5rem);
}

.page-header h1 {
  font-size: var(--font-size-3xl, 1.875rem);
  margin: 0;
  font-weight: 700;
  color: var(--color-text, #0f172a);
}

.header-actions {
  display: flex;
  gap: var(--spacing-2, 0.5rem);
}

.filters-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: var(--spacing-3, 0.75rem);
  margin-bottom: var(--spacing-4, 1rem);
  flex-wrap: wrap;
}

.search-group {
  flex: 1;
  min-width: 300px;
}

.search-group .input {
  width: 100%;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: var(--spacing-3, 0.75rem);
}

.filter-group .input {
  min-width: 200px;
}

.counter {
  font-size: var(--font-size-sm, 0.875rem);
  color: var(--color-text-secondary, #64748b);
  white-space: nowrap;
}

.loading-state {
  display: flex;
  justify-content: center;
  padding: var(--spacing-6, 1.5rem);
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid var(--color-border, #e2e8f0);
  border-top-color: var(--color-accent, #3b82f6);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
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

.text-end {
  text-align: right;
}

.actions-cell {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-2, 0.5rem);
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

.btn-icon {
  padding: var(--spacing-1, 0.25rem);
  background: none;
  border: 1px solid transparent;
  border-radius: var(--radius-sm, 4px);
  color: var(--color-text-secondary, #64748b);
  cursor: pointer;
  transition: all var(--transition-base, 0.2s);
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-icon:hover {
  color: var(--color-accent, #3b82f6);
  border-color: var(--color-border, #e2e8f0);
  background: var(--color-background, #f8fafc);
}

.btn-icon-danger:hover {
  color: #dc2626;
  border-color: #fecaca;
  background: #fef2f2;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-3, 0.75rem);
  padding: var(--spacing-8, 2rem);
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
  text-align: center;
  color: var(--color-text-secondary, #64748b);
}

.empty-state svg {
  color: var(--color-border-strong, #cbd5e1);
}

.empty-state p {
  margin: 0;
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
}

.badge-success { background: #dcfce7; color: #166534; }
.badge-warning { background: #fef3c7; color: #92400e; }
.badge-danger { background: #fee2e2; color: #991b1b; }
.badge-secondary { background: #f1f5f9; color: #475569; }
.badge-dark { background: #1e293b; color: #f8fafc; }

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

.btn-primary:hover:not(:disabled) {
  background: var(--color-accent-hover, #2563eb);
}

.btn-secondary {
  background: var(--color-surface, #ffffff);
  color: var(--color-text, #0f172a);
  border-color: var(--color-border, #e2e8f0);
}

.btn-secondary:hover:not(:disabled) {
  background: var(--color-background, #f8fafc);
}

.btn-outline {
  background: transparent;
  color: var(--color-text, #0f172a);
  border-color: var(--color-border, #e2e8f0);
}

.btn-outline:hover:not(:disabled) {
  background: var(--color-background, #f8fafc);
  border-color: var(--color-text-secondary, #94a3b8);
}

.icon-sm {
  width: 16px;
  height: 16px;
}

.spinner-sm {
  width: 14px;
  height: 14px;
  border: 2px solid currentColor;
  border-right-color: transparent;
  border-radius: 50%;
  animation: spin 0.75s linear infinite;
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
  background: var(--color-surface, #ffffff);
}

textarea.input {
  resize: vertical;
  min-height: 80px;
}

.form-group {
  margin-bottom: var(--spacing-3, 0.75rem);
  display: flex;
  flex-direction: column;
}

.form-group label {
  font-size: var(--font-size-sm, 0.875rem);
  font-weight: 500;
  margin-bottom: var(--spacing-1, 0.25rem);
  color: var(--color-text, #0f172a);
}

.form-hint {
  font-size: var(--font-size-xs, 0.75rem);
  color: var(--color-text-secondary, #64748b);
  margin-top: var(--spacing-1, 0.25rem);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-3, 0.75rem);
  margin-bottom: var(--spacing-3, 0.75rem);
}

.preview-alert {
  background: #eff6ff;
  border: 1px solid #bfdbfe;
  border-radius: var(--radius-md, 8px);
  padding: var(--spacing-3, 0.75rem);
  margin-bottom: var(--spacing-3, 0.75rem);
}

.preview-title {
  font-size: var(--font-size-sm, 0.875rem);
  font-weight: 600;
  color: #1e40af;
  margin: 0 0 var(--spacing-2, 0.5rem) 0;
}

.preview-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-3, 0.75rem);
}

.preview-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1, 0.25rem);
}

.preview-label {
  font-size: var(--font-size-xs, 0.75rem);
  color: #64748b;
}

.preview-item strong {
  font-size: var(--font-size-sm, 0.875rem);
  color: #1e293b;
}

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

.modal-content.modal-lg {
  max-width: 800px;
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
  position: sticky;
  top: 0;
  background: var(--color-surface, #ffffff);
  z-index: 10;
  border-radius: var(--radius-md, 8px) var(--radius-md, 8px) 0 0;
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
  transition: all var(--transition-base, 0.2s);
}

.btn-close:hover {
  background: var(--color-background, #f8fafc);
  color: var(--color-text, #0f172a);
}

.modal-body {
  padding: var(--spacing-4, 1rem);
}

.modal-contract-number {
  margin: 0 0 var(--spacing-3, 0.75rem) 0;
  color: var(--color-text, #0f172a);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-3, 0.75rem);
  padding: var(--spacing-4, 1rem);
  border-top: 1px solid var(--color-border, #e2e8f0);
  position: sticky;
  bottom: 0;
  background: var(--color-surface, #ffffff);
  border-radius: 0 0 var(--radius-md, 8px) var(--radius-md, 8px);
}

@media (max-width: 768px) {
  .contracts-page {
    padding: var(--spacing-4, 1rem) var(--spacing-3, 0.75rem);
  }

  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-3, 0.75rem);
  }

  .page-header h1 {
    font-size: var(--font-size-2xl, 1.5rem);
  }

  .header-actions {
    flex-direction: column;
  }

  .header-actions .btn {
    width: 100%;
  }

  .filters-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-group {
    min-width: auto;
  }

  .filter-group {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-group .input {
    width: 100%;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .preview-grid {
    grid-template-columns: 1fr;
  }

  .modal-content {
    max-height: 100vh;
    border-radius: 0;
  }

  .modal-header, .modal-footer {
    border-radius: 0;
  }
}
</style>