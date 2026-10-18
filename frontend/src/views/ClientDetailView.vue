<template>
  <div class="client-detail-page">
    <nav class="breadcrumb">
      <router-link to="/clients" class="breadcrumb-link">Клиенты</router-link>
      <span class="breadcrumb-separator">/</span>
      <span>{{ client?.fullName || client?.companyName }}</span>
    </nav>

    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <!-- Client Info -->
    <div v-else-if="client" class="client-content">
      <header class="client-header">
        <div>
          <h1>{{ client.fullName || client.companyName }}</h1>
          <span :class="['badge', client.clientType === 'INDIVIDUAL' ? 'badge-neutral' : 'badge-success']">
            {{ client.clientType === 'INDIVIDUAL' ? 'Физическое лицо' : 'Юридическое лицо' }}
          </span>
        </div>
        <div class="header-actions">
          <button @click="openEditModal" class="btn btn-primary">Редактировать</button>
        </div>
      </header>

      <!-- Основная контактная информация -->
      <section class="info-section">
        <h2>Контактная информация</h2>
        <dl class="info-grid">
          <div class="info-item">
            <dt>Телефон</dt>
            <dd>{{ client.phoneNumber || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>Email</dt>
            <dd>{{ client.email || '—' }}</dd>
          </div>
          <div v-if="client.inn" class="info-item">
            <dt>ИНН</dt>
            <dd>{{ client.inn }}</dd>
          </div>
        </dl>
      </section>

      <!-- Паспортные данные (только для физ. лиц) -->
      <section v-if="client.clientType === 'INDIVIDUAL'" class="info-section">
        <h2>Паспортные данные</h2>
        <dl class="info-grid">
          <div v-if="client.passportSeries || client.passportNumber" class="info-item">
            <dt>Серия и номер</dt>
            <dd>{{ client.passportSeries }} {{ client.passportNumber }}</dd>
          </div>
          <div v-if="client.birthDate" class="info-item">
            <dt>Дата рождения</dt>
            <dd>{{ formatDate(client.birthDate) }}</dd>
          </div>
          <div v-if="client.passportIssuedBy" class="info-item">
            <dt>Кем выдан</dt>
            <dd>{{ client.passportIssuedBy }}</dd>
          </div>
          <div v-if="client.passportIssueDate" class="info-item">
            <dt>Дата выдачи</dt>
            <dd>{{ formatDate(client.passportIssueDate) }}</dd>
          </div>
          <div v-if="client.passportDepartmentCode" class="info-item">
            <dt>Код подразделения</dt>
            <dd>{{ client.passportDepartmentCode }}</dd>
          </div>
          <div v-if="client.registrationAddress" class="info-item">
            <dt>Адрес регистрации</dt>
            <dd>{{ client.registrationAddress }}</dd>
          </div>
        </dl>
      </section>

      <!-- Реквизиты организации (только для юр. лиц) -->
      <section v-if="client.clientType === 'LEGAL_ENTITY'" class="info-section">
        <h2>Реквизиты организации</h2>
        <dl class="info-grid">
          <div v-if="client.companyName" class="info-item">
            <dt>Наименование</dt>
            <dd>{{ client.companyName }}</dd>
          </div>
          <div v-if="client.kpp" class="info-item">
            <dt>КПП</dt>
            <dd>{{ client.kpp }}</dd>
          </div>
          <div v-if="client.ogrn" class="info-item">
            <dt>ОГРН</dt>
            <dd>{{ client.ogrn }}</dd>
          </div>
          <div v-if="client.legalAddress" class="info-item">
            <dt>Юридический адрес</dt>
            <dd>{{ client.legalAddress }}</dd>
          </div>
          <div v-if="client.actualAddress" class="info-item">
            <dt>Фактический адрес</dt>
            <dd>{{ client.actualAddress }}</dd>
          </div>
          <div v-if="client.contactPersonPosition" class="info-item">
            <dt>Должность контактного лица</dt>
            <dd>{{ client.contactPersonPosition }}</dd>
          </div>
        </dl>
      </section>

      <!-- Банковские реквизиты -->
      <section v-if="client.bankAccount || client.bik || client.bankName" class="info-section">
        <h2>Банковские реквизиты</h2>
        <dl class="info-grid">
          <div v-if="client.bankAccount" class="info-item">
            <dt>Расчетный счет</dt>
            <dd>{{ client.bankAccount }}</dd>
          </div>
          <div v-if="client.bik" class="info-item">
            <dt>БИК</dt>
            <dd>{{ client.bik }}</dd>
          </div>
          <div v-if="client.bankName" class="info-item">
            <dt>Банк</dt>
            <dd>{{ client.bankName }}</dd>
          </div>
        </dl>
      </section>

      <!-- Contracts -->
      <section class="contracts-section">
        <h2>Договоры</h2>
        <div v-if="client.contracts && client.contracts.length > 0" class="table-container">
          <table class="table">
            <thead>
              <tr>
                <th>Номер</th>
                <th>Оборудование</th>
                <th>Сумма</th>
                <th>Период</th>
                <th>Статус</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="contract in client.contracts" :key="contract.id">
                <td>
                  <router-link :to="`/contracts/${contract.id}`" class="link">
                    {{ contract.contractNumber }}
                  </router-link>
                </td>
                <td>{{ contract.equipmentName || '—' }}</td>
                <td>{{ formatCurrency(contract.totalAmount) }}</td>
                <td>{{ formatDate(contract.startDate) }} — {{ formatDate(contract.endDate) }}</td>
                <td>
                  <span :class="getStatusClass(contract.status)">
                    {{ getStatusLabel(contract.status) }}
                  </span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="empty-state">
          <p>У клиента пока нет договоров</p>
        </div>
      </section>
    </div>

    <!-- Модальное окно редактирования -->
    <div v-if="showEditModal" class="modal-overlay" @click="closeEditModal">
      <div class="modal-content" @click.stop>
        <header class="modal-header">
          <h2>Редактировать клиента</h2>
          <button @click="closeEditModal" class="btn-close">&times;</button>
        </header>
        <form @submit.prevent="updateClient" class="modal-body">
          <div class="form-row">
            <div class="form-group">
              <label for="clientType">Тип клиента *</label>
              <select id="clientType" v-model="editForm.clientType" class="input" required>
                <option value="INDIVIDUAL">Физическое лицо</option>
                <option value="LEGAL_ENTITY">Юридическое лицо</option>
              </select>
            </div>
            <div class="form-group">
              <label for="inn">ИНН</label>
              <input id="inn" v-model="editForm.inn" type="text" class="input" :placeholder="editForm.clientType === 'INDIVIDUAL' ? '12 цифр' : '10 цифр'" />
            </div>
          </div>

          <div class="form-group">
            <label for="fullName">ФИО / Наименование *</label>
            <input id="fullName" v-model="editForm.fullName" type="text" class="input" required />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="phoneNumber">Телефон</label>
              <input id="phoneNumber" v-model="editForm.phoneNumber" type="tel" class="input" />
            </div>
            <div class="form-group">
              <label for="email">Email</label>
              <input id="email" v-model="editForm.email" type="email" class="input" />
            </div>
          </div>

          <!-- Поля для физ. лиц -->
          <template v-if="editForm.clientType === 'INDIVIDUAL'">
            <h3 class="form-section-title">Паспортные данные</h3>
            <div class="form-row">
              <div class="form-group">
                <label for="passportSeries">Серия</label>
                <input id="passportSeries" v-model="editForm.passportSeries" type="text" class="input" maxlength="4" />
              </div>
              <div class="form-group">
                <label for="passportNumber">Номер</label>
                <input id="passportNumber" v-model="editForm.passportNumber" type="text" class="input" maxlength="6" />
              </div>
            </div>
            <div class="form-group">
              <label for="passportIssuedBy">Кем выдан</label>
              <input id="passportIssuedBy" v-model="editForm.passportIssuedBy" type="text" class="input" />
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="passportIssueDate">Дата выдачи</label>
                <input id="passportIssueDate" v-model="editForm.passportIssueDate" type="date" class="input" />
              </div>
              <div class="form-group">
                <label for="passportDepartmentCode">Код подразделения</label>
                <input id="passportDepartmentCode" v-model="editForm.passportDepartmentCode" type="text" class="input" maxlength="7" />
              </div>
            </div>
            <div class="form-group">
              <label for="birthDate">Дата рождения</label>
              <input id="birthDate" v-model="editForm.birthDate" type="date" class="input" />
            </div>
            <div class="form-group">
              <label for="registrationAddress">Адрес регистрации</label>
              <input id="registrationAddress" v-model="editForm.registrationAddress" type="text" class="input" />
            </div>
          </template>

          <!-- Поля для юр. лиц -->
          <template v-if="editForm.clientType === 'LEGAL_ENTITY'">
            <h3 class="form-section-title">Реквизиты организации</h3>
            <div class="form-group">
              <label for="companyName">Наименование организации</label>
              <input id="companyName" v-model="editForm.companyName" type="text" class="input" />
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="kpp">КПП</label>
                <input id="kpp" v-model="editForm.kpp" type="text" class="input" maxlength="9" />
              </div>
              <div class="form-group">
                <label for="ogrn">ОГРН</label>
                <input id="ogrn" v-model="editForm.ogrn" type="text" class="input" maxlength="15" />
              </div>
            </div>
            <div class="form-group">
              <label for="legalAddress">Юридический адрес</label>
              <input id="legalAddress" v-model="editForm.legalAddress" type="text" class="input" />
            </div>
            <div class="form-group">
              <label for="actualAddress">Фактический адрес</label>
              <input id="actualAddress" v-model="editForm.actualAddress" type="text" class="input" />
            </div>
            <div class="form-group">
              <label for="contactPersonPosition">Должность контактного лица</label>
              <input id="contactPersonPosition" v-model="editForm.contactPersonPosition" type="text" class="input" />
            </div>
          </template>

          <!-- Банковские реквизиты (для всех) -->
          <h3 class="form-section-title">Банковские реквизиты</h3>
          <div class="form-row">
            <div class="form-group">
              <label for="bankAccount">Расчетный счет</label>
              <input id="bankAccount" v-model="editForm.bankAccount" type="text" class="input" maxlength="20" />
            </div>
            <div class="form-group">
              <label for="bik">БИК</label>
              <input id="bik" v-model="editForm.bik" type="text" class="input" maxlength="9" />
            </div>
          </div>
          <div class="form-group">
            <label for="bankName">Наименование банка</label>
            <input id="bankName" v-model="editForm.bankName" type="text" class="input" />
          </div>

          <div class="modal-footer">
            <button type="button" @click="closeEditModal" class="btn btn-secondary">Отмена</button>
            <button type="submit" class="btn btn-primary" :disabled="saving">
              {{ saving ? 'Сохранение...' : 'Сохранить' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { clientApi, type Client, type UpdateClientRequest } from '@/types/client'

const route = useRoute()
const client = ref<Client | null>(null)
const loading = ref(false)
const showEditModal = ref(false)
const saving = ref(false)

const editForm = ref<UpdateClientRequest>({
  fullName: '',
  clientType: 'INDIVIDUAL',
  inn: '',
  phoneNumber: '',
  email: '',
  // Физ. лица
  passportSeries: '',
  passportNumber: '',
  passportIssuedBy: '',
  passportIssueDate: undefined,
  passportDepartmentCode: '',
  registrationAddress: '',
  birthDate: undefined,
  // Юр. лица
  companyName: '',
  kpp: '',
  ogrn: '',
  legalAddress: '',
  actualAddress: '',
  contactPersonPosition: '',
  // Банковские реквизиты
  bankAccount: '',
  bik: '',
  bankName: ''
})

const formatDate = (date: string | undefined) => {
  if (!date) return '—'
  return new Date(date).toLocaleDateString('ru-RU')
}

const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    minimumFractionDigits: 0
  }).format(amount)
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    DRAFT: 'badge-neutral',
    ACTIVE: 'badge-success',
    SUSPENDED: 'badge-warning',
    CLOSED: 'badge-neutral',
    CANCELLED: 'badge-danger'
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

async function loadClient() {
  loading.value = true
  try {
    const id = Number(route.params.id)
    client.value = await clientApi.getClientById(id)
  } catch (error) {
    console.error('Ошибка загрузки клиента:', error)
  } finally {
    loading.value = false
  }
}

function openEditModal() {
  if (!client.value) return
  
  // Правильный маппинг всех полей из реального типа Client
  editForm.value = {
    fullName: client.value.fullName || '',
    clientType: client.value.clientType,
    inn: client.value.inn || '',
    phoneNumber: client.value.phoneNumber || '',
    email: client.value.email || '',
    
    passportSeries: client.value.passportSeries || '',
    passportNumber: client.value.passportNumber || '',
    passportIssuedBy: client.value.passportIssuedBy || '',
    passportIssueDate: client.value.passportIssueDate || undefined,
    passportDepartmentCode: client.value.passportDepartmentCode || '',
    registrationAddress: client.value.registrationAddress || '',
    birthDate: client.value.birthDate || undefined,
    
    companyName: client.value.companyName || '',
    kpp: client.value.kpp || '',
    ogrn: client.value.ogrn || '',
    legalAddress: client.value.legalAddress || '',
    actualAddress: client.value.actualAddress || '',
    contactPersonPosition: client.value.contactPersonPosition || '',
    
    bankAccount: client.value.bankAccount || '',
    bik: client.value.bik || '',
    bankName: client.value.bankName || ''
  }
  showEditModal.value = true
}

function closeEditModal() {
  showEditModal.value = false
}

async function updateClient() {
  if (!client.value) return
  
  saving.value = true
  try {
    await clientApi.updateClient(client.value.id, editForm.value)
    closeEditModal()
    await loadClient() // Перезагружаем данные для отображения обновлений
  } catch (error) {
    console.error('Ошибка обновления клиента:', error)
    alert('Ошибка при обновлении клиента. Проверьте корректность ИНН и банковских реквизитов.')
  } finally {
    saving.value = false
  }
}

onMounted(() => {
  loadClient()
})
</script>

<style scoped>
/* Сохранен новый дизайн ИИ, добавлены стили для восстановленных элементов */
.client-detail-page {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-5) var(--spacing-4);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: var(--spacing-2);
  margin-bottom: var(--spacing-4);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.breadcrumb-link {
  color: var(--color-accent);
  transition: color var(--transition-base);
}

.breadcrumb-link:hover {
  color: var(--color-accent-hover, var(--color-accent));
}

.breadcrumb-separator {
  color: var(--color-border-strong, var(--color-border));
}

.loading-state {
  display: flex;
  justify-content: center;
  padding: var(--spacing-6);
}

.client-content {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md, 8px);
  padding: var(--spacing-5);
}

.client-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: var(--spacing-4);
  padding-bottom: var(--spacing-4);
  margin-bottom: var(--spacing-5);
  border-bottom: 1px solid var(--color-border);
}

.client-header h1 {
  font-size: var(--font-size-3xl);
  margin: 0 0 var(--spacing-2) 0;
}

.header-actions {
  display: flex;
  gap: var(--spacing-2);
}

.info-section {
  margin-bottom: var(--spacing-5);
}

.info-section h2, .form-section-title {
  font-size: var(--font-size-lg);
  font-weight: 600;
  margin-bottom: var(--spacing-3);
  color: var(--color-text);
}

.form-section-title {
  margin-top: var(--spacing-4);
  padding-top: var(--spacing-4);
  border-top: 1px solid var(--color-border);
  font-size: var(--font-size-base);
  color: var(--color-text-secondary);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: var(--spacing-4);
  margin: 0;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1);
}

.info-item dt {
  font-size: var(--font-size-xs);
  font-weight: 600;
  color: var(--color-text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.info-item dd {
  font-size: var(--font-size-base);
  font-weight: 500;
  color: var(--color-text);
  margin: 0;
}

.contracts-section h2 {
  font-size: var(--font-size-lg);
  font-weight: 600;
  margin-bottom: var(--spacing-3);
}

.table-container {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm, 4px);
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: var(--font-size-sm);
}

.table th, .table td {
  padding: var(--spacing-3);
  text-align: left;
  border-bottom: 1px solid var(--color-border);
}

.table th {
  font-weight: 600;
  color: var(--color-text-secondary);
  background: var(--color-background);
}

.link {
  color: var(--color-accent);
  font-weight: 500;
  text-decoration: none;
}

.link:hover {
  color: var(--color-accent-hover, var(--color-accent));
  text-decoration: underline;
}

.empty-state {
  text-align: center;
  padding: var(--spacing-5);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm, 4px);
  color: var(--color-text-secondary);
}

.empty-state p {
  margin: 0;
}

/* Modal styles */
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
  padding: var(--spacing-4);
}

.modal-content {
  background: var(--color-surface);
  border-radius: var(--radius-md, 12px);
  width: 100%;
  max-width: 700px; /* Увеличил для комфортного размещения полей */
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-5);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  background: var(--color-surface);
  z-index: 10;
}

.modal-header h2 {
  font-size: var(--font-size-xl);
  font-weight: 600;
  margin: 0;
}

.btn-close {
  background: none;
  border: none;
  font-size: 28px;
  color: var(--color-text-secondary);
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
  background: var(--color-background);
  color: var(--color-text);
}

.modal-body {
  padding: var(--spacing-5);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-4);
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1);
  margin-bottom: var(--spacing-3);
}

.form-group label {
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-text);
}

.input {
  padding: var(--spacing-2) var(--spacing-3);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm, 4px);
  background: var(--color-background);
  color: var(--color-text);
  font-size: var(--font-size-sm);
  transition: border-color var(--transition-base);
}

.input:focus {
  outline: none;
  border-color: var(--color-accent);
}

.modal-footer {
  display: flex;
  gap: var(--spacing-3);
  justify-content: flex-end;
  margin-top: var(--spacing-5);
  padding-top: var(--spacing-4);
  border-top: 1px solid var(--color-border);
}

.btn {
  padding: var(--spacing-2) var(--spacing-4);
  border-radius: var(--radius-sm, 4px);
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base);
  border: 1px solid transparent;
}

.btn-primary {
  background: var(--color-accent);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  opacity: 0.9;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: var(--color-surface);
  color: var(--color-text);
  border-color: var(--color-border);
}

.btn-secondary:hover {
  background: var(--color-background);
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
.badge-danger { background: #fee2e2; color: #991b1b; }

@media (max-width: 768px) {
  .client-detail-page {
    padding: var(--spacing-4) var(--spacing-3);
  }

  .client-content {
    padding: var(--spacing-4);
  }

  .client-header {
    flex-direction: column;
  }

  .client-header h1 {
    font-size: var(--font-size-2xl);
  }

  .info-grid, .form-row {
    grid-template-columns: 1fr;
  }
}
</style>