<template>
  <div class="contract-detail-page">
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>Загрузка данных...</p>
    </div>

    <div v-else-if="!contract" class="error-state">
      <p>Договор не найден</p>
      <button @click="$router.push('/contracts')" class="btn btn-secondary">К списку договоров</button>
    </div>

    <template v-else>
      <nav class="breadcrumb">
        <router-link to="/contracts" class="breadcrumb-link">Договоры</router-link>
        <span class="separator">/</span>
        <span>{{ contract.contractNumber }}</span>
      </nav>

      <header class="page-header">
        <h1>Договор № {{ contract.contractNumber }}</h1>
        <div class="header-actions">
          <button @click="handleExport" class="btn btn-primary" :disabled="exporting">
            <span v-if="exporting" class="spinner-sm"></span>
            <svg v-else xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
              <path d="M.5 9.9a.5.5 0 0 1 .5.5v2.5a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-2.5a.5.5 0 0 1 1 0v2.5a2 2 0 0 1-2 2H2a2 2 0 0 1-2-2v-2.5a.5.5 0 0 1 .5-.5z"/>
              <path d="M7.646 11.854a.5.5 0 0 0 .708 0l3-3a.5.5 0 0 0-.708-.708L8.5 10.293V1.5a.5.5 0 0 0-1 0v8.793L5.354 8.146a.5.5 0 1 0-.708.708l3 3z"/>
            </svg>
            {{ exporting ? 'Экспорт...' : 'Экспорт в Excel' }}
          </button>
          
          <router-link :to="`/contracts/${contract.id}/payments`" class="btn btn-outline">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
              <path d="M4 10.781c.148 1.667 1.513 2.85 3.591 3.003V15h1.043v-1.216c2.27-.179 3.678-1.438 3.678-3.3 0-1.59-.947-2.51-2.956-3.028l-.722-.187V3.467c1.122.11 1.879.714 2.07 1.616h1.47c-.166-1.6-1.54-2.748-3.54-2.987V1H7.591v1.233c-1.939.23-3.27 1.272-3.27 3.138 0 1.72 1.064 2.525 2.874 2.977l.673.179v3.822c-1.166-.11-1.955-.694-2.124-1.614H4.28l-.28 1.222z"/>
            </svg>
            График платежей
          </router-link>
          
          <button @click="showChangeStatusModal = true" class="btn btn-outline">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
              <path d="M8 1a2 2 0 0 1 2 2v2H6V3a2 2 0 0 1 2-2zm3 4V3a3 3 0 1 0-6 0v2H3.36a1.5 1.5 0 0 0-1.483 1.277L.85 13.13A1.5 1.5 0 0 0 2.34 15h11.32a1.5 1.5 0 0 0 1.488-1.87l-1.04-4.853A1.5 1.5 0 0 0 12.64 5H11zm-4 7a1 1 0 1 1-2 0 1 1 0 0 1 2 0zm3-1a1 1 0 1 0 0 2 1 1 0 0 0 0-2z"/>
            </svg>
            Сменить статус
          </button>
          
          <button @click="$router.push('/contracts')" class="btn btn-secondary">
            Назад
          </button>
        </div>
      </header>

      <div class="detail-grid">
        <!-- Информация о договоре -->
        <section class="detail-section">
          <h2>Информация о договоре</h2>
          <dl class="info-grid">
            <div class="info-item">
              <dt>Статус</dt>
              <dd>
                <span :class="getStatusClass(contract.status)">
                  {{ getStatusLabel(contract.status) }}
                </span>
              </dd>
            </div>
            <div class="info-item">
              <dt>Клиент</dt>
              <dd>
                <!-- ✅ ИСПРАВЛЕНО: используем clientId и clientName -->
                <router-link :to="`/clients/${contract.clientId}`" class="link">
                  {{ contract.clientName }}
                </router-link>
              </dd>
            </div>
            <div class="info-item">
              <dt>Оборудование</dt>
              <dd>
                <!-- ✅ ИСПРАВЛЕНО: используем equipmentId и equipmentName -->
                <router-link :to="`/equipment/${contract.equipmentId}`" class="link">
                  {{ contract.equipmentName }}
                </router-link>
              </dd>
            </div>
            <div class="info-item">
              <dt>Сумма договора</dt>
              <dd class="price">{{ formatMoney(contract.totalAmount) }}</dd>
            </div>
            <div class="info-item">
              <dt>Процентная ставка</dt>
              <dd>{{ contract.interestRate ? contract.interestRate + '%' : '—' }}</dd>
            </div>
            <div class="info-item">
              <dt>Период платежей</dt>
              <dd>{{ contract.paymentPeriodMonths ? contract.paymentPeriodMonths + ' мес.' : '—' }}</dd>
            </div>
            <div class="info-item">
              <dt>Дата начала</dt>
              <dd>{{ formatDate(contract.startDate) }}</dd>
            </div>
            <div class="info-item">
              <dt>Дата окончания</dt>
              <dd>{{ formatDate(contract.endDate) }}</dd>
            </div>
            <div class="info-item">
              <dt>Дата создания</dt>
              <dd>{{ formatDate(contract.createdDate) }}</dd>
            </div>
            <div class="info-item full-width" v-if="contract.description">
              <dt>Описание</dt>
              <dd>{{ contract.description }}</dd>
            </div>
          </dl>
        </section>

        <!-- Статистика -->
        <section class="detail-section" v-if="statistics">
          <h2>Статистика</h2>
          <dl class="stats-grid">
            <div class="stat-item">
              <dt>Оплачено</dt>
              <dd class="success">{{ formatMoney(statistics.paidAmount) }}</dd>
            </div>
            <div class="stat-item">
              <dt>Остаток долга</dt>
              <dd>{{ formatMoney(statistics.remainingAmount) }}</dd>
            </div>
            <div class="stat-item">
              <dt>Платежей оплачено</dt>
              <dd>{{ statistics.paidPayments }} из {{ statistics.totalPayments }}</dd>
            </div>
            <div class="stat-item" v-if="statistics.overduePayments > 0">
              <dt>Просроченных</dt>
              <dd class="error">{{ statistics.overduePayments }}</dd>
            </div>
          </dl>
        </section>

        <!-- График платежей -->
        <section class="detail-section">
          <div class="section-header">
            <h2>График платежей</h2>
            <span class="badge badge-neutral">{{ contract.paymentSchedules?.length || 0 }}</span>
          </div>
          
          <div v-if="!contract.paymentSchedules || contract.paymentSchedules.length === 0" class="empty-state-small">
            <p>График платежей не сформирован</p>
          </div>
          <div v-else class="table-container">
            <table class="table">
              <thead>
                <tr>
                  <th style="width: 60px">№</th>
                  <th style="width: 120px">Дата</th>
                  <th style="width: 140px">Сумма</th>
                  <th style="width: 120px">Статус</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="schedule in contract.paymentSchedules" :key="schedule.id">
                  <td>{{ schedule.periodNumber }}</td>
                  <td>{{ formatDate(schedule.paymentDate) }}</td>
                  <td>{{ formatMoney(schedule.totalAmount) }}</td>
                  <td>
                    <span :class="getScheduleStatusClass(schedule.status)">
                      {{ getScheduleStatusLabel(schedule.status) }}
                    </span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <!-- Страхование -->
        <section class="detail-section">
          <div class="section-header">
            <h2>Страхование</h2>
            <button @click="openInsuranceModal" class="btn btn-sm btn-outline">
              {{ hasInsurance ? 'Изменить' : 'Добавить' }}
            </button>
          </div>

          <div v-if="!hasInsurance" class="empty-state-small">
            <p>Страхование не оформлено</p>
          </div>
          <dl v-else class="info-grid">
            <div class="info-item">
              <dt>Страховая компания</dt>
              <dd>{{ contract.insuranceCompany }}</dd>
            </div>
            <div class="info-item">
              <dt>Номер полиса</dt>
              <dd>{{ contract.insurancePolicyNumber }}</dd>
            </div>
            <div class="info-item">
              <dt>Тип страхования</dt>
              <dd>{{ getInsuranceTypeLabel(contract.insuranceType) }}</dd>
            </div>
            <div class="info-item">
              <dt>Сумма покрытия</dt>
              <dd class="price-small">{{ formatMoney(contract.insuranceCoverageAmount) }}</dd>
            </div>
            <div class="info-item">
              <dt>Годовая премия</dt>
              <dd>{{ formatMoney(contract.insurancePremiumAnnual) }}</dd>
            </div>
            <div class="info-item">
              <dt>Ежемесячная премия</dt>
              <dd>{{ formatMoney(contract.insurancePremiumMonthly) }}</dd>
            </div>
            <div class="info-item full-width">
              <dt>Период действия</dt>
              <dd>
                {{ formatDate(contract.insuranceStartDate) }} — {{ formatDate(contract.insuranceExpiryDate) }}
                <span v-if="isInsuranceExpiringSoon" class="badge badge-warning ml-2">
                  Истекает скоро
                </span>
                <span v-if="isInsuranceExpired" class="badge badge-error ml-2">
                  Просрочено
                </span>
              </dd>
            </div>
          </dl>
        </section>
      </div>

      <!-- Модальное окно смены статуса -->
      <div v-if="showChangeStatusModal" class="modal-overlay" @click="showChangeStatusModal = false">
        <div class="modal-content modal-sm" @click.stop>
          <header class="modal-header">
            <h2>Смена статуса</h2>
            <button @click="showChangeStatusModal = false" class="btn-close">&times;</button>
          </header>
          <div class="modal-body">
            <p class="mb-3"><strong>{{ contract.contractNumber }}</strong></p>
            <div class="form-group">
              <label for="newStatus">Новый статус</label>
              <select id="newStatus" v-model="newStatus" class="input">
                <option value="DRAFT">Черновик</option>
                <option value="ACTIVE">Активен</option>
                <option value="SUSPENDED">Приостановлен</option>
                <option value="CLOSED">Закрыт</option>
                <option value="CANCELLED">Отменен</option>
              </select>
            </div>
            <div class="modal-footer">
              <button @click="showChangeStatusModal = false" class="btn btn-secondary">Отмена</button>
              <button @click="submitStatusChange" class="btn btn-primary" :disabled="submittingStatus">
                {{ submittingStatus ? 'Сохранение...' : 'Применить' }}
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Модальное окно страхования -->
      <div v-if="showInsuranceModal" class="modal-overlay" @click="closeInsuranceModal">
        <div class="modal-content" @click.stop>
          <header class="modal-header">
            <h2>{{ hasInsurance ? 'Изменить страхование' : 'Добавить страхование' }}</h2>
            <button @click="closeInsuranceModal" class="btn-close">&times;</button>
          </header>
          <form @submit.prevent="submitInsurance" class="modal-body">
            <div class="form-group">
              <label for="insuranceCompany">Страховая компания</label>
              <input id="insuranceCompany" v-model="insuranceForm.insuranceCompany" type="text" class="input" placeholder="АльфаСтрахование или Ингосстрах" required />
            </div>

            <div class="form-group">
              <label for="insurancePolicyNumber">Номер полиса</label>
              <input id="insurancePolicyNumber" v-model="insuranceForm.insurancePolicyNumber" type="text" class="input" placeholder="INS-2024-0001234" required />
            </div>

            <div class="form-group">
              <label for="insuranceType">Тип страхования</label>
              <select id="insuranceType" v-model="insuranceForm.insuranceType" class="input" required>
                <option value="FULL">Полное</option>
                <option value="PARTIAL">Частичное</option>
                <option value="THEFT_ONLY">Только от кражи</option>
                <option value="DAMAGE_ONLY">Только от повреждений</option>
              </select>
            </div>

            <div class="form-group">
              <label for="insuranceCoverageAmount">Сумма покрытия (₽)</label>
              <input id="insuranceCoverageAmount" v-model.number="insuranceForm.insuranceCoverageAmount" type="number" class="input" placeholder="150000" required />
            </div>

            <div class="form-group">
              <label for="insurancePremiumAnnual">Годовая премия (₽)</label>
              <div class="input-group">
                <input id="insurancePremiumAnnual" v-model.number="insuranceForm.insurancePremiumAnnual" type="number" class="input" placeholder="4500 (авто-расчет)" />
                <button type="button" @click="calculatePremium" class="btn btn-secondary">Рассчитать</button>
              </div>
              <small class="form-hint">Оставьте пустым для автоматического расчёта</small>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label for="insuranceStartDate">Дата начала</label>
                <input id="insuranceStartDate" v-model="insuranceForm.insuranceStartDate" type="date" class="input" required />
              </div>

              <div class="form-group">
                <label for="insuranceExpiryDate">Дата окончания</label>
                <input id="insuranceExpiryDate" v-model="insuranceForm.insuranceExpiryDate" type="date" class="input" required />
              </div>
            </div>

            <div class="modal-footer">
              <button type="button" @click="closeInsuranceModal" class="btn btn-secondary">Отмена</button>
              <button type="submit" class="btn btn-primary" :disabled="submittingInsurance">
                {{ submittingInsurance ? 'Сохранение...' : 'Сохранить' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { contractApi, type Contract, type ContractStatus, type ContractStatistics } from '@/types/contract'
import { insuranceApi } from '@/api/insurance'
import type { InsuranceRequest } from '@/types/insurance'
import { exportApi, downloadFile } from '@/api/export'
import { paymentScheduleApi } from '@/types/payment-schedule'

const route = useRoute()
const contract = ref<Contract | null>(null)
const statistics = ref<ContractStatistics | null>(null)
const loading = ref(true)
const exporting = ref(false)
const showChangeStatusModal = ref(false)
const submittingStatus = ref(false)
const newStatus = ref<ContractStatus>('DRAFT')

const showInsuranceModal = ref(false)
const submittingInsurance = ref(false)

const insuranceForm = ref<InsuranceRequest>({
  insuranceCompany: '',
  insurancePolicyNumber: '',
  insuranceType: 'FULL',
  insuranceCoverageAmount: 0,
  insurancePremiumAnnual: 0,
  insurancePremiumMonthly: 0, 
  insuranceStartDate: '',
  insuranceExpiryDate: ''
})

const hasInsurance = computed(() => {
  return !!(contract.value?.insuranceCompany && contract.value?.insurancePolicyNumber)
})

const isInsuranceExpiringSoon = computed(() => {
  if (!contract.value?.insuranceExpiryDate) return false
  const expiryDate = new Date(contract.value.insuranceExpiryDate)
  const today = new Date()
  const daysUntilExpiry = Math.floor((expiryDate.getTime() - today.getTime()) / (1000 * 60 * 60 * 24))
  return daysUntilExpiry > 0 && daysUntilExpiry <= 30
})

const isInsuranceExpired = computed(() => {
  if (!contract.value?.insuranceExpiryDate) return false
  const expiryDate = new Date(contract.value.insuranceExpiryDate)
  const today = new Date()
  return expiryDate < today
})

const loadContract = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const data = await contractApi.getContractById(id)
    contract.value = data
    newStatus.value = data.status as ContractStatus

    statistics.value = await contractApi.getContractStatistics(id)

    const schedules = await paymentScheduleApi.getSchedulesByContractId(id)
    contract.value.paymentSchedules = schedules

  } catch (error) {
    console.error('Ошибка загрузки договора:', error)
  } finally {
    loading.value = false
  }
}

const handleExport = async () => {
  if (!contract.value) return
  exporting.value = true
  try {
    const blob = await exportApi.exportContract(contract.value.id)
    const filename = `contract_${contract.value.contractNumber}_${new Date().toISOString().split('T')[0]}.xlsx`
    downloadFile(blob, filename)
  } catch (error) {
    console.error('Ошибка экспорта:', error)
    alert('Ошибка при экспорте договора')
  } finally {
    exporting.value = false
  }
}

const submitStatusChange = async () => {
  if (!contract.value) return
  submittingStatus.value = true
  try {
    await contractApi.changeStatus(contract.value.id, newStatus.value)
    await loadContract()
    showChangeStatusModal.value = false
  } catch (error) {
    console.error('Ошибка смены статуса:', error)
    alert('Ошибка при смене статуса')
  } finally {
    submittingStatus.value = false
  }
}

const calculatePremium = async () => {
  const equipmentId = contract.value?.equipmentId
  if (!equipmentId) {
    alert('Не удалось определить ID оборудования для расчёта')
    return
  }
  
  try {
    const response = await insuranceApi.calculatePremium(equipmentId)
    insuranceForm.value.insurancePremiumAnnual = response.data
    insuranceForm.value.insurancePremiumMonthly = Math.round(response.data / 12)
  } catch (error) {
    console.error('Ошибка расчёта премии:', error)
    alert('Ошибка при расчёте премии')
  }
}

const resetInsuranceForm = () => {
  insuranceForm.value = {
    insuranceCompany: '',
    insurancePolicyNumber: '',
    insuranceType: 'FULL',
    insuranceCoverageAmount: 0,
    insurancePremiumAnnual: 0,
    insurancePremiumMonthly: 0,
    insuranceStartDate: '',
    insuranceExpiryDate: ''
  }
}

const closeInsuranceModal = () => {
  showInsuranceModal.value = false
  resetInsuranceForm()
}

const openInsuranceModal = () => {
  if (hasInsurance.value && contract.value) {
    insuranceForm.value = {
      insuranceCompany: contract.value.insuranceCompany || '',
      insurancePolicyNumber: contract.value.insurancePolicyNumber || '',
      insuranceType: contract.value.insuranceType || 'FULL',
      insuranceCoverageAmount: contract.value.insuranceCoverageAmount || 0,
      insurancePremiumAnnual: contract.value.insurancePremiumAnnual || 0,
      insurancePremiumMonthly: contract.value.insurancePremiumMonthly || 0,
      insuranceStartDate: contract.value.insuranceStartDate || '',
      insuranceExpiryDate: contract.value.insuranceExpiryDate || ''
    }
  }
  showInsuranceModal.value = true
}

const submitInsurance = async () => {
  if (!contract.value) return
  submittingInsurance.value = true
  try {
    const contractId = contract.value.id
    if (hasInsurance.value) {
      await insuranceApi.updateInsurance(contractId, insuranceForm.value)
    } else {
      await insuranceApi.addInsurance(contractId, insuranceForm.value)
    }
    await loadContract()
    closeInsuranceModal()
    alert('Страхование успешно сохранено')
  } catch (error) {
    console.error('Ошибка сохранения страхования:', error)
    alert('Ошибка при сохранении страхования')
  } finally {
    submittingInsurance.value = false
  }
}

const getInsuranceTypeLabel = (type?: string) => {
  if (!type) return '—'
  const labels: Record<string, string> = {
    FULL: 'Полное',
    PARTIAL: 'Частичное',
    THEFT_ONLY: 'Только от кражи',
    DAMAGE_ONLY: 'Только от повреждений'
  }
  return labels[type] || type
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    DRAFT: 'badge-neutral',
    ACTIVE: 'badge-success',
    SUSPENDED: 'badge-warning',
    CLOSED: 'badge-neutral',
    CANCELLED: 'badge-error'
  }
  return `badge ${classes[status] || 'badge-neutral'}`
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    DRAFT: 'Черновик',
    ACTIVE: 'Активен',
    SUSPENDED: 'Приостановлен',
    CLOSED: 'Закрыт',
    CANCELLED: 'Отменен'
  }
  return labels[status] || status
}

const getScheduleStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    PENDING: 'badge-neutral',
    PAID: 'badge-success',
    OVERDUE: 'badge-error',
    PARTIAL: 'badge-warning',
    CANCELLED: 'badge-neutral'
  }
  return `badge ${classes[status] || 'badge-neutral'}`
}

const getScheduleStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    PENDING: 'Ожидает',
    PAID: 'Оплачен',
    OVERDUE: 'Просрочен',
    PARTIAL: 'Частично',
    CANCELLED: 'Отменен'
  }
  return labels[status] || status
}

const formatMoney = (amount: number | undefined | null) => {
  if (amount === undefined || amount === null) return '—'
  
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    minimumFractionDigits: 0
  }).format(amount)
}

const formatDate = (dateString: string | undefined | null) => {
  if (!dateString) return '—'
  return new Date(dateString).toLocaleDateString('ru-RU')
}

onMounted(() => {
  loadContract()
})
</script>

<style scoped>
/* Стили остаются без изменений, они отличные */
.contract-detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-5, 1.5rem) var(--spacing-4, 1rem);
}

.loading-state,
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-3, 0.75rem);
  padding: var(--spacing-6, 1.5rem);
  text-align: center;
  color: var(--color-text-secondary, #64748b);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: var(--spacing-2, 0.5rem);
  margin-bottom: var(--spacing-4, 1rem);
  font-size: var(--font-size-sm, 0.875rem);
  color: var(--color-text-secondary, #64748b);
}

.breadcrumb-link {
  color: var(--color-accent, #3b82f6);
  text-decoration: none;
}

.breadcrumb-link:hover {
  text-decoration: underline;
}

.separator {
  color: var(--color-border, #e2e8f0);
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
  font-weight: 700;
  color: var(--color-text, #0f172a);
}

.header-actions {
  display: flex;
  gap: var(--spacing-2, 0.5rem);
  flex-wrap: wrap;
}

.detail-grid {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-4, 1rem);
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

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-4, 1rem);
  padding-bottom: var(--spacing-3, 0.75rem);
  border-bottom: 1px solid var(--color-border, #e2e8f0);
}

.section-header h2 {
  margin: 0;
  padding: 0;
  border: none;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: var(--spacing-4, 1rem);
  margin: 0;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1, 0.25rem);
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-item dt {
  font-size: var(--font-size-xs, 0.75rem);
  font-weight: 600;
  text-transform: uppercase;
  color: var(--color-text-secondary, #64748b);
  letter-spacing: 0.05em;
}

.info-item dd {
  margin: 0;
  font-size: var(--font-size-base, 1rem);
  color: var(--color-text, #0f172a);
  font-weight: 500;
}

.info-item .price {
  font-size: var(--font-size-xl, 1.25rem);
  font-weight: 700;
  color: var(--color-accent, #3b82f6);
}

.info-item .price-small {
  font-size: var(--font-size-lg, 1.125rem);
  font-weight: 700;
  color: var(--color-accent, #3b82f6);
}

.link {
  color: var(--color-accent, #3b82f6);
  text-decoration: none;
}

.link:hover {
  color: var(--color-accent-hover, #2563eb);
  text-decoration: underline;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-4, 1rem);
  margin: 0;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-2, 0.5rem);
}

.stat-item dt {
  font-size: var(--font-size-xs, 0.75rem);
  font-weight: 600;
  text-transform: uppercase;
  color: var(--color-text-secondary, #64748b);
  letter-spacing: 0.05em;
}

.stat-item dd {
  margin: 0;
  font-size: var(--font-size-3xl, 1.875rem);
  font-weight: 700;
  line-height: 1.2;
}

.stat-item dd.success {
  color: #16a34a;
}

.stat-item dd.error {
  color: #dc2626;
}

.table-container {
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-sm, 4px);
  overflow-x: auto;
  margin-top: var(--spacing-3, 0.75rem);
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

.empty-state-small {
  padding: var(--spacing-4, 1rem);
  text-align: center;
  color: var(--color-text-secondary, #64748b);
}

.empty-state-small p {
  margin: 0;
}

.ml-2 {
  margin-left: var(--spacing-2, 0.5rem);
}

.mb-3 {
  margin-bottom: var(--spacing-3, 0.75rem);
}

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
  text-decoration: none;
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

.btn-sm {
  padding: var(--spacing-1, 0.25rem) var(--spacing-2, 0.5rem);
  font-size: var(--font-size-xs, 0.75rem);
}

.icon-sm {
  width: 16px;
  height: 16px;
}

.spinner-sm {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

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

.input {
  width: 100%;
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

.form-hint {
  display: block;
  margin-top: var(--spacing-1, 0.25rem);
  font-size: var(--font-size-xs, 0.75rem);
  color: var(--color-text-secondary, #64748b);
}

.input-group {
  display: flex;
  gap: var(--spacing-2, 0.5rem);
}

.input-group .input {
  flex: 1;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-3, 0.75rem);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-2, 0.5rem);
  padding-top: var(--spacing-4, 1rem);
  margin-top: var(--spacing-4, 1rem);
  border-top: 1px solid var(--color-border, #e2e8f0);
}

@media (max-width: 768px) {
  .contract-detail-page {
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

  .header-actions .btn {
    width: 100%;
  }

  .info-grid,
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>