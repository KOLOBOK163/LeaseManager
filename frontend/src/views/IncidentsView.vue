<template>
  <div class="incidents-page">
    <header class="page-header">
      <h1>Инциденты с оборудованием</h1>
      <button @click="showCreateModal = true" class="btn btn-primary">
        Зарегистрировать инцидент
      </button>
    </header>

    <!-- Фильтры -->
    <div class="filters-section">
      <div class="filters-grid">
        <div class="form-group">
          <label for="filterType">Тип инцидента</label>
          <select id="filterType" v-model="filters.type" class="input">
            <option value="">Все</option>
            <option value="BREAKDOWN">Поломка</option>
            <option value="DAMAGE">Повреждение</option>
            <option value="THEFT">Кража</option>
            <option value="FORCE_MAJEURE">Форс-мажор</option>
            <option value="LOSS">Утрата</option>
          </select>
        </div>

        <div class="form-group">
          <label for="filterStatus">Статус</label>
          <select id="filterStatus" v-model="filters.status" class="input">
            <option value="">Все</option>
            <option value="REPORTED">Зарегистрирован</option>
            <option value="UNDER_INVESTIGATION">Расследуется</option>
            <option value="IN_REPAIR">В ремонте</option>
            <option value="RESOLVED">Решён</option>
            <option value="CLOSED">Закрыт</option>
          </select>
        </div>

        <div class="form-group">
          <label for="filterResponsible">Ответственная сторона</label>
          <select id="filterResponsible" v-model="filters.responsible" class="input">
            <option value="">Все</option>
            <option value="LESSOR">Лизингодатель</option>
            <option value="LESSEE">Лизингополучатель</option>
            <option value="INSURANCE">Страховая</option>
          </select>
        </div>

        <div class="form-group filter-actions">
          <button @click="resetFilters" class="btn btn-secondary w-full">
            Сбросить
          </button>
        </div>
      </div>
    </div>

    <!-- Список инцидентов -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <div v-else-if="filteredIncidents.length === 0" class="empty-state">
      <p>Инциденты не найдены</p>
    </div>

    <div v-else class="incidents-grid">
      <div v-for="incident in filteredIncidents" :key="incident.id" class="incident-card">
        <div class="incident-header">
          <h3>
            {{ getIncidentTypeLabel(incident.incidentType) }}
            <span v-if="incident.critical" class="badge bg-danger ms-2">Критический</span>
          </h3>
          <span :class="getStatusClass(incident.status)">
            {{ getStatusLabel(incident.status) }}
          </span>
        </div>

        <dl class="incident-info">
          <div>
            <dt>Оборудование</dt>
            <dd>{{ incident.equipmentName }}</dd>
          </div>
          <div>
            <dt>Дата инцидента</dt>
            <dd>{{ formatDate(incident.incidentDate) }}</dd>
          </div>
          <div>
            <dt>Ответственная сторона</dt>
            <dd>{{ getResponsibleLabel(incident.responsibleParty) }}</dd>
          </div>
          <div v-if="incident.estimatedCost">
            <dt>Оценочный ущерб</dt>
            <dd>{{ formatCurrency(incident.estimatedCost) }}</dd>
          </div>
        </dl>

        <p v-if="incident.description" class="incident-description">{{ incident.description }}</p>

        <div class="incident-actions">
          <button @click="viewIncident(incident)" class="btn btn-secondary btn-sm">
            Подробнее
          </button>
          <button
            v-if="incident.requiresCompensation && !incident.compensationAmount"
            @click="calculateCompensation(incident.id)"
            class="btn btn-warning btn-sm">
            Рассчитать компенсацию
          </button>
          <button
            v-if="incident.status !== 'RESOLVED' && incident.status !== 'CLOSED'"
            @click="resolveIncident(incident)"
            class="btn btn-success btn-sm">
            Закрыть
          </button>
        </div>
      </div>
    </div>

    <!-- Модальное окно создания инцидента -->
    <div v-if="showCreateModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <header class="modal-header">
          <h2>Зарегистрировать инцидент</h2>
          <button @click="closeModal" class="btn-close">&times;</button>
        </header>
        <form @submit.prevent="createIncident" class="modal-body">
          <div class="form-group">
            <label for="equipmentId">Оборудование *</label>
            <select id="equipmentId" v-model.number="newIncident.equipmentId" class="input" required>
              <option value="" disabled>Выберите оборудование</option>
              <option v-for="eq in availableEquipment" :key="eq.id" :value="eq.id">
                {{ eq.name }} - {{ eq.model || 'Без модели' }}
              </option>
            </select>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="incidentType">Тип инцидента *</label>
              <select id="incidentType" v-model="newIncident.incidentType" class="input" required>
                <option value="" disabled>Выберите тип</option>
                <option value="BREAKDOWN">Поломка</option>
                <option value="DAMAGE">Повреждение</option>
                <option value="THEFT">Кража</option>
                <option value="FORCE_MAJEURE">Форс-мажор</option>
                <option value="LOSS">Утрата</option>
              </select>
            </div>

            <div class="form-group">
              <label for="incidentDate">Дата инцидента *</label>
              <input id="incidentDate" v-model="newIncident.incidentDate" type="datetime-local" class="input" required />
            </div>
          </div>

          <div class="form-group">
            <label for="description">Описание *</label>
            <textarea id="description" v-model="newIncident.description" class="input" rows="4" placeholder="Подробное описание произошедшего инцидента" required></textarea>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="responsibleParty">Ответственная сторона</label>
              <select id="responsibleParty" v-model="newIncident.responsibleParty" class="input">
                <option value="UNDER_INVESTIGATION">Не указано (Расследуется)</option>
                <option value="LESSOR">Лизингодатель</option>
                <option value="LESSEE">Лизингополучатель</option>
                <option value="INSURANCE">Страховая компания</option>
              </select>
            </div>

            <div class="form-group">
              <label for="estimatedCost">Оценочная стоимость ущерба (₽)</label>
              <input id="estimatedCost" v-model.number="newIncident.estimatedCost" type="number" class="input" placeholder="50000" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="policeReportNumber">Номер протокола полиции</label>
              <input id="policeReportNumber" v-model="newIncident.policeReportNumber" type="text" class="input" placeholder="ПР-2024-001234" />
            </div>

            <div class="form-group">
              <label for="insuranceClaimNumber">Номер страхового требования</label>
              <input id="insuranceClaimNumber" v-model="newIncident.insuranceClaimNumber" type="text" class="input" placeholder="ISC-2024-005678" />
            </div>
          </div>

          <div class="modal-footer">
            <button type="button" @click="closeModal" class="btn btn-secondary">Отмена</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">
              {{ saving ? 'Регистрация...' : 'Зарегистрировать' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Модальное окно деталей инцидента -->
    <div v-if="showDetailsModal && selectedIncident" class="modal-overlay" @click="closeDetailsModal">
      <div class="modal-content modal-large" @click.stop>
        <header class="modal-header">
          <h2>Детали инцидента #{{ selectedIncident.id }}</h2>
          <button @click="closeDetailsModal" class="btn-close">&times;</button>
        </header>
        <div class="modal-body">
          <div class="details-grid">
            <div class="detail-item">
              <dt>Тип инцидента</dt>
              <dd>
                {{ getIncidentTypeLabel(selectedIncident.incidentType) }}
                <span v-if="selectedIncident.critical" class="badge bg-danger ms-2">Критический</span>
              </dd>
            </div>

            <div class="detail-item">
              <dt>Статус</dt>
              <dd>
                <span :class="getStatusClass(selectedIncident.status)">
                  {{ getStatusLabel(selectedIncident.status) }}
                </span>
              </dd>
            </div>

            <div class="detail-item">
              <dt>Оборудование</dt>
              <dd>{{ selectedIncident.equipmentName }}</dd>
            </div>

            <div class="detail-item" v-if="selectedIncident.contractNumber">
              <dt>Договор</dt>
              <dd>{{ selectedIncident.contractNumber }}</dd>
            </div>

            <div class="detail-item">
              <dt>Дата инцидента</dt>
              <dd>{{ formatDate(selectedIncident.incidentDate) }}</dd>
            </div>

            <div class="detail-item">
              <dt>Ответственная сторона</dt>
              <dd>{{ getResponsibleLabel(selectedIncident.responsibleParty) }}</dd>
            </div>

            <div class="detail-item" v-if="selectedIncident.estimatedCost">
              <dt>Оценочный ущерб</dt>
              <dd>{{ formatCurrency(selectedIncident.estimatedCost) }}</dd>
            </div>

            <div class="detail-item" v-if="selectedIncident.compensationAmount">
              <dt>Сумма компенсации</dt>
              <dd class="text-success">{{ formatCurrency(selectedIncident.compensationAmount) }}</dd>
            </div>

            <div class="detail-item full-width">
              <dt>Описание</dt>
              <dd>{{ selectedIncident.description }}</dd>
            </div>

            <div class="detail-item full-width" v-if="selectedIncident.resolutionNotes">
              <dt>Примечания к решению</dt>
              <dd class="text-muted">{{ selectedIncident.resolutionNotes }}</dd>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="closeDetailsModal" class="btn btn-secondary">Закрыть</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { incidentApi } from '@/api/incident'
import { equipmentApi } from '@/types/equipment'
import type { Incident, CreateIncidentRequest, IncidentType, IncidentStatus, ResponsibleParty } from '@/types/incident'

const incidents = ref<Incident[]>([])
const loading = ref(false)
const showCreateModal = ref(false)
const saving = ref(false)
const availableEquipment = ref<Array<{id: number, name: string, model: string}>>([])
const selectedIncident = ref<Incident | null>(null)
const showDetailsModal = ref(false)

function getLocalDateTimeString(date: Date): string {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day}T${hours}:${minutes}:00`
}

const newIncident = ref<CreateIncidentRequest>({
  equipmentId: 0,
  incidentType: 'BREAKDOWN' as IncidentType,
  incidentDate: getLocalDateTimeString(new Date()),
  description: '',
  responsibleParty: 'UNDER_INVESTIGATION' as ResponsibleParty,
  estimatedCost: undefined,
  policeReportNumber: '',
  insuranceClaimNumber: ''
})

const filters = ref({
  type: '',
  status: '',
  responsible: ''
})

const filteredIncidents = computed(() => {
  return incidents.value.filter(incident => {
    if (filters.value.type && incident.incidentType !== filters.value.type) return false
    if (filters.value.status && incident.status !== filters.value.status) return false
    if (filters.value.responsible && incident.responsibleParty !== filters.value.responsible) return false
    return true
  })
})

const formatDate = (date: string) => {
  return new Date(date).toLocaleString('ru-RU')
}

const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    minimumFractionDigits: 0
  }).format(amount)
}

const getIncidentTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    BREAKDOWN: 'Поломка',
    DAMAGE: 'Повреждение',
    THEFT: 'Кража',
    FORCE_MAJEURE: 'Форс-мажор',
    LOSS: 'Утрата'
  }
  return labels[type] || type
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    REPORTED: 'badge bg-info',
    UNDER_INVESTIGATION: 'badge bg-warning text-dark',
    IN_REPAIR: 'badge bg-primary',
    RESOLVED: 'badge bg-success',
    CLOSED: 'badge bg-secondary',
    CANCELLED: 'badge bg-danger'
  }
  return classes[status] || 'badge bg-secondary'
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    REPORTED: 'Зарегистрирован',
    UNDER_INVESTIGATION: 'Расследуется',
    IN_REPAIR: 'В ремонте',
    RESOLVED: 'Решён',
    CLOSED: 'Закрыт',
    CANCELLED: 'Отменён'
  }
  return labels[status] || status
}

const getResponsibleLabel = (responsible: string) => {
  const labels: Record<string, string> = {
    LESSOR: 'Лизингодатель',
    LESSEE: 'Лизингополучатель',
    INSURANCE: 'Страховая',
    FORCE_MAJEURE: 'Форс-мажор',
    UNDER_INVESTIGATION: 'Расследуется'
  }
  return labels[responsible] || responsible
}

function resetFilters() {
  filters.value = {
    type: '',
    status: '',
    responsible: ''
  }
}

function closeModal() {
  showCreateModal.value = false
  newIncident.value = {
    equipmentId: 0,
    incidentType: 'BREAKDOWN' as IncidentType,
    incidentDate: getLocalDateTimeString(new Date()),
    description: '',
    responsibleParty: 'UNDER_INVESTIGATION' as ResponsibleParty,
    estimatedCost: undefined,
    policeReportNumber: '',
    insuranceClaimNumber: ''
  }
}

async function createIncident() {
  saving.value = true
  try {
    await incidentApi.createIncident(newIncident.value)
    closeModal()
    await loadIncidents()
  } catch (error) {
    console.error('Ошибка создания инцидента:', error)
    alert('Ошибка при регистрации инцидента')
  } finally {
    saving.value = false
  }
}

function viewIncident(incident: Incident) {
  selectedIncident.value = incident
  showDetailsModal.value = true
}

async function calculateCompensation(id: number) {
  try {
    const response = await incidentApi.calculateCompensation(id)
    alert(`Расчётная компенсация: ${formatCurrency(response.data)}`)
    await loadIncidents()
  } catch (error) {
    console.error('Ошибка расчёта компенсации:', error)
    alert('Ошибка при расчёте компенсации')
  }
}

async function resolveIncident(incident: Incident) {
  if (!confirm(`Закрыть инцидент "${getIncidentTypeLabel(incident.incidentType)}"?`)) return
  
  try {
    await incidentApi.updateIncident(incident.id, {
      status: 'RESOLVED' as IncidentStatus,
      resolutionNotes: 'Инцидент решён'
    })
    await loadIncidents()
  } catch (error) {
    console.error('Ошибка закрытия инцидента:', error)
    alert('Ошибка при закрытии инцидента')
  }
}

function closeDetailsModal() {
  showDetailsModal.value = false
  selectedIncident.value = null
}

async function loadEquipment() {
  try {
      const response = await equipmentApi.getEquipment()
      availableEquipment.value = response.map((eq) => ({
        id: eq.id,
        name: eq.name,
        model: eq.model || 'Без модели'
      }))
  } catch (error) {
    console.error('Ошибка загрузки оборудования:', error)
  }
}

async function loadIncidents() {
  loading.value = true
  try {
    const response = await incidentApi.getAllIncidents()
    incidents.value = response.data
  } catch (error) {
    console.error('Ошибка загрузки инцидентов:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadIncidents()
  loadEquipment()
})
</script>

<style scoped>
.incidents-page {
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
}

.filters-section {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  padding: var(--spacing-4, 1rem);
  margin-bottom: var(--spacing-4, 1rem);
}

.filters-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-3, 0.75rem);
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

.filter-actions {
  justify-content: flex-end;
}

.w-full {
  width: 100%;
}

.loading-state,
.empty-state {
  padding: var(--spacing-6, 1.5rem);
  text-align: center;
  color: var(--color-text-secondary, #64748b);
}

.incidents-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: var(--spacing-4, 1rem);
}

.incident-card {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  padding: var(--spacing-4, 1rem);
}

.incident-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--spacing-3, 0.75rem);
  padding-bottom: var(--spacing-3, 0.75rem);
  border-bottom: 1px solid var(--color-border, #e2e8f0);
}

.incident-header h3 {
  font-size: var(--font-size-lg, 1.125rem);
  font-weight: 600;
  margin: 0;
  display: flex;
  align-items: center;
  gap: var(--spacing-2, 0.5rem);
}

.incident-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-3, 0.75rem);
  margin: 0 0 var(--spacing-3, 0.75rem) 0;
}

.incident-info > div {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1, 0.25rem);
}

.incident-info dt {
  font-size: var(--font-size-xs, 0.75rem);
  font-weight: 500;
  text-transform: uppercase;
  color: var(--color-text-secondary, #64748b);
  letter-spacing: 0.05em;
}

.incident-info dd {
  margin: 0;
  font-size: var(--font-size-base, 1rem);
  color: var(--color-text, #0f172a);
}

.incident-description {
  margin: 0;
  padding-top: var(--spacing-3, 0.75rem);
  border-top: 1px solid var(--color-border, #e2e8f0);
  color: var(--color-text-secondary, #64748b);
  font-size: var(--font-size-sm, 0.875rem);
  line-height: 1.5;
}

.ms-2 {
  margin-left: var(--spacing-2, 0.5rem);
}

.btn-secondary {
  background: var(--color-surface, #ffffff);
  color: var(--color-text, #0f172a);
  border: 1px solid var(--color-border, #e2e8f0);
}

.btn-secondary:hover {
  background: var(--color-background, #f8fafc);
}

@media (max-width: 768px) {
  .incidents-page {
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

  .filters-grid {
    grid-template-columns: 1fr;
  }

  .incidents-grid {
    grid-template-columns: 1fr;
  }

  .incident-info {
    grid-template-columns: 1fr;
  }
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
  background: white;
  border-radius: 12px;
  width: 100%;
  max-width: 600px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-5, 1.5rem);
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h2 {
  font-size: var(--font-size-xl, 1.25rem);
  font-weight: 600;
}

.btn-close {
  background: none;
  border: none;
  font-size: 28px;
  color: #6b7280;
  cursor: pointer;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  transition: all 0.2s;
}

.btn-close:hover {
  background: #f3f4f6;
  color: var(--color-text, #0f172a);
}

.modal-body {
  padding: var(--spacing-5, 1.5rem);
}

.modal-footer {
  display: flex;
  gap: var(--spacing-3, 0.75rem);
  justify-content: flex-end;
  margin-top: var(--spacing-5, 1.5rem);
}

.incident-actions {
  display: flex;
  gap: var(--spacing-2, 0.5rem);
  margin-top: var(--spacing-3, 0.75rem);
  flex-wrap: wrap;
}

.btn-sm {
  padding: var(--spacing-1, 0.25rem) var(--spacing-2, 0.5rem);
  font-size: var(--font-size-sm, 0.875rem);
}

.btn-warning {
  background: #f59e0b;
  color: white;
}

.btn-warning:hover {
  background: #d97706;
}

.btn-success {
  background: #10b981;
  color: white;
}

.btn-success:hover {
  background: #059669;
}

.modal-large {
  max-width: 800px;
}

.details-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--spacing-4, 1rem);
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1, 0.25rem);
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-item dt {
  font-size: var(--font-size-sm, 0.875rem);
  font-weight: 600;
  color: var(--color-text-secondary, #64748b);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.detail-item dd {
  font-size: var(--font-size-base, 1rem);
  color: var(--color-text, #0f172a);
  margin: 0;
}

.text-success {
  color: #10b981;
  font-weight: 600;
}

.text-muted {
  color: var(--color-text-secondary, #64748b);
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
</style>