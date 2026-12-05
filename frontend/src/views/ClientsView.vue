<template>
  <div class="clients-page">
    <header class="page-header">
      <h1>Клиенты</h1>
      <button class="btn btn-primary" @click="openCreateModal">Добавить клиента</button>
    </header>

    <div class="search-bar">
      <input
        v-model="searchQuery"
        type="search"
        placeholder="Поиск по ФИО, наименованию, телефону, email, ИНН..."
        class="input"
        @input="debouncedSearch"
      />
    </div>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <div v-else-if="clients.length > 0" class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ФИО / Наименование организации</th>
            <th>Телефон</th>
            <th>Email</th>
            <th>ИНН</th>
            <th>Тип</th>
            <th class="text-end">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="client in clients" :key="client.id" class="clickable-row" @click="viewClient(client.id)">
            <td>
              <router-link :to="`/clients/${client.id}`" class="link" @click.prevent="viewClient(client.id)">
                {{ getClientDisplayName(client) }}
              </router-link>
            </td>
            <td>{{ client.phoneNumber || '—' }}</td>
            <td>{{ client.email || '—' }}</td>
            <td>{{ client.inn || '—' }}</td>
            <td>
              <span :class="getTypeClass(client.clientType)">
                {{ getTypeLabel(client.clientType) }}
              </span>
            </td>
            <td class="text-end actions-cell" @click.stop>
              <button
                class="btn-icon"
                title="Отправить приглашение"
                :disabled="invitingId === client.id"
                @click="sendInvite(client)"
              >
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                  <polyline points="22,6 12,13 2,6"/>
                </svg>
              </button>
              <button class="btn-icon" title="Редактировать" @click="editClient(client)">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
              </button>
              <button class="btn-icon btn-icon-danger" title="Удалить" @click="deleteClient(client)">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="3 6 5 6 21 6"/>
                  <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                </svg>
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-else class="empty-state">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
        <circle cx="9" cy="7" r="4"/>
        <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
        <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
      </svg>
      <p>Клиенты не найдены</p>
    </div>

    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <header class="modal-header">
          <h2>{{ showCreateModal ? 'Новый клиент' : 'Редактирование клиента' }}</h2>
          <button class="btn-close" @click="closeModal">&times;</button>
        </header>
        <form class="modal-body" @submit.prevent="submitForm">
          <h3 class="form-section-title">Общая информация</h3>
          <div class="form-row">
            <div class="form-group">
              <label for="clientType">Тип клиента *</label>
              <select id="clientType" v-model="form.clientType" class="input" required>
                <option value="INDIVIDUAL">Физическое лицо</option>
                <option value="LEGAL_ENTITY">Юридическое лицо</option>
              </select>
            </div>
            <div class="form-group">
              <label for="fullName">
                {{ form.clientType === 'LEGAL_ENTITY' ? 'ФИО контактного лица' : 'ФИО' }} *
              </label>
              <input id="fullName" v-model="form.fullName" type="text" class="input" required />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="phoneNumber">Телефон</label>
              <input id="phoneNumber" v-model="form.phoneNumber" type="tel" class="input" placeholder="+7 (999) 123-45-67" />
            </div>
            <div class="form-group">
              <label for="email">Email</label>
              <input id="email" v-model="form.email" type="email" class="input" placeholder="example@mail.com" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="inn">ИНН</label>
              <input
                id="inn"
                v-model="form.inn"
                type="text"
                class="input"
                :placeholder="form.clientType === 'INDIVIDUAL' ? '12 цифр' : '10 цифр'"
                :maxlength="form.clientType === 'INDIVIDUAL' ? 12 : 10"
              />
            </div>
            <div v-if="form.clientType === 'LEGAL_ENTITY'" class="form-group">
              <label for="kpp">КПП</label>
              <input id="kpp" v-model="form.kpp" type="text" class="input" placeholder="9 цифр" maxlength="9" />
            </div>
          </div>

          <template v-if="form.clientType === 'INDIVIDUAL'">
            <h3 class="form-section-title">Паспортные данные</h3>
            <div class="form-row">
              <div class="form-group">
                <label for="passportSeries">Серия</label>
                <input id="passportSeries" v-model="form.passportSeries" type="text" class="input" maxlength="4" placeholder="1234" />
              </div>
              <div class="form-group">
                <label for="passportNumber">Номер</label>
                <input id="passportNumber" v-model="form.passportNumber" type="text" class="input" maxlength="6" placeholder="123456" />
              </div>
            </div>
            <div class="form-group">
              <label for="birthDate">Дата рождения</label>
              <input id="birthDate" v-model="form.birthDate" type="date" class="input" />
            </div>
            <div class="form-group">
              <label for="passportIssuedBy">Кем выдан</label>
              <input id="passportIssuedBy" v-model="form.passportIssuedBy" type="text" class="input" placeholder="ОУФМС России по..." />
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="passportIssueDate">Дата выдачи</label>
                <input id="passportIssueDate" v-model="form.passportIssueDate" type="date" class="input" />
              </div>
              <div class="form-group">
                <label for="passportDepartmentCode">Код подразделения</label>
                <input id="passportDepartmentCode" v-model="form.passportDepartmentCode" type="text" class="input" maxlength="7" placeholder="123-456" />
              </div>
            </div>
            <div class="form-group">
              <label for="registrationAddress">Адрес регистрации</label>
              <input id="registrationAddress" v-model="form.registrationAddress" type="text" class="input" placeholder="г. Москва, ул. Ленина, д. 1, кв. 1" />
            </div>
          </template>

          <template v-if="form.clientType === 'LEGAL_ENTITY'">
            <h3 class="form-section-title">Реквизиты организации</h3>
            <div class="form-group">
              <label for="companyName">Наименование организации</label>
              <input id="companyName" v-model="form.companyName" type="text" class="input" placeholder='ООО "Ромашка"' />
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="ogrn">ОГРН / ОГРНИП</label>
                <input id="ogrn" v-model="form.ogrn" type="text" class="input" placeholder="13 или 15 цифр" maxlength="15" />
              </div>
              <div class="form-group">
                <label for="contactPersonPosition">Должность контактного лица</label>
                <input id="contactPersonPosition" v-model="form.contactPersonPosition" type="text" class="input" placeholder="Генеральный директор" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="legalAddress">Юридический адрес</label>
                <input id="legalAddress" v-model="form.legalAddress" type="text" class="input" />
              </div>
              <div class="form-group">
                <label for="actualAddress">Фактический адрес</label>
                <input id="actualAddress" v-model="form.actualAddress" type="text" class="input" placeholder="Если отличается от юридического" />
              </div>
            </div>
          </template>

          <h3 class="form-section-title">Банковские реквизиты</h3>
          <div class="form-row">
            <div class="form-group">
              <label for="bankAccount">Расчетный счет</label>
              <input id="bankAccount" v-model="form.bankAccount" type="text" class="input" placeholder="20 цифр" maxlength="20" />
            </div>
            <div class="form-group">
              <label for="bik">БИК банка</label>
              <input id="bik" v-model="form.bik" type="text" class="input" placeholder="9 цифр" maxlength="9" />
            </div>
          </div>
          <div class="form-group">
            <label for="bankName">Наименование банка</label>
            <input id="bankName" v-model="form.bankName" type="text" class="input" placeholder="ПАО Сбербанк" />
          </div>

          <div class="modal-footer">
            <button type="button" class="btn btn-secondary" @click="closeModal">Отмена</button>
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
import { useToast } from '@/composables/useToast'
const toast = useToast()

import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { clientApi, type Client, type CreateClientRequest, type UpdateClientRequest } from '@/types/client'
import { scoringApi } from '@/types/scoring'

const router = useRouter()
const clients = ref<Client[]>([])
const loading = ref(false)
const searchQuery = ref('')
const showCreateModal = ref(false)
const showEditModal = ref(false)
const saving = ref(false)
const editingClientId = ref<number | null>(null)

const form = ref<CreateClientRequest>({
  fullName: '',
  clientType: 'INDIVIDUAL',
  inn: '',
  phoneNumber: '',
  email: '',

  passportSeries: '',
  passportNumber: '',
  passportIssuedBy: '',
  passportIssueDate: '',
  passportDepartmentCode: '',
  registrationAddress: '',
  birthDate: '',

  companyName: '',
  kpp: '',
  ogrn: '',
  legalAddress: '',
  actualAddress: '',
  contactPersonPosition: '',

  bankAccount: '',
  bik: '',
  bankName: ''
})

const getTypeClass = (type: string) => {

  return type === 'INDIVIDUAL' ? 'badge badge-info' : 'badge badge-primary'
}

const getTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    'LEGAL_ENTITY': 'Юр. лицо',
    'INDIVIDUAL': 'Физ. лицо'
  }
  return labels[type] || type
}

const getClientDisplayName = (client: Client) => {
  if (client.clientType === 'LEGAL_ENTITY' && client.companyName) {
    return client.companyName
  }
  return client.fullName
}

async function loadClients(query?: string) {
  loading.value = true
  try {
    clients.value = await clientApi.getClients(query)
  } catch (error) {
    console.error('Ошибка загрузки клиентов:', error)
  } finally {
    loading.value = false
  }
}

let searchTimeout: ReturnType<typeof setTimeout>
function debouncedSearch() {
  clearTimeout(searchTimeout)
  searchTimeout = setTimeout(() => {
    loadClients(searchQuery.value || undefined)
  }, 300)
}

const invitingId = ref<number | null>(null)

async function sendInvite(client: Client) {
  if (!client.email) {
    toast.warning(`У клиента "${client.fullName}" не указан email`)
    return
  }
  invitingId.value = client.id
  try {
    await clientApi.inviteClient(client.id)
    toast.success(`Приглашение отправлено на ${client.email}`)
  } catch (error: any) {
    toast.error(error.response?.data?.message || 'Не удалось отправить приглашение')
  } finally {
    invitingId.value = null
  }
}

function openCreateModal() {
  showCreateModal.value = true
  showEditModal.value = false
  editingClientId.value = null
  resetForm()
}

function editClient(client: Client) {
  showEditModal.value = true
  showCreateModal.value = false
  editingClientId.value = client.id

  form.value = {
    fullName: client.fullName,
    clientType: client.clientType,
    inn: client.inn || '',
    phoneNumber: client.phoneNumber || '',
    email: client.email || '',
    passportSeries: client.passportSeries || '',
    passportNumber: client.passportNumber || '',
    passportIssuedBy: client.passportIssuedBy || '',
    passportIssueDate: client.passportIssueDate || '',
    passportDepartmentCode: client.passportDepartmentCode || '',
    registrationAddress: client.registrationAddress || '',
    birthDate: client.birthDate || '',
    companyName: client.companyName || '',
    kpp: client.kpp || '',
    ogrn: client.ogrn || '',
    legalAddress: client.legalAddress || '',
    actualAddress: client.actualAddress || '',
    contactPersonPosition: client.contactPersonPosition || '',
    bankAccount: client.bankAccount || '',
    bik: client.bik || '',
    bankName: client.bankName || ''
  }
}

async function submitForm() {
  saving.value = true
  try {
    if (editingClientId.value) {
      await clientApi.updateClient(editingClientId.value, form.value as UpdateClientRequest)
    } else {
      const createdClient = await clientApi.createClient(form.value)

      try {
        await new Promise(resolve => setTimeout(resolve, 500))
        const scoring = await scoringApi.getLatestScoring(createdClient.id)

        if (scoring.status === 'MANUAL_REVIEW') {
          toast.warning(`Клиент "${createdClient.fullName}" требует ручной проверки!\nСкоринговый балл: ${scoring.score}\nСтатус: Требует проверки менеджером`)
        } else if (scoring.status === 'REJECTED') {
          toast.error(`Клиент "${createdClient.fullName}" отклонён системой скоринга.\nСкоринговый балл: ${scoring.score}\nПричина: ${scoring.rejectionReason || 'Недостаточный балл'}`)
        } else if (scoring.status === 'AUTO_APPROVED') {
          toast.success(`Клиент "${createdClient.fullName}" автоматически одобрен!\nСкоринговый балл: ${scoring.score}`)
        }
      } catch (scoringError) {
        console.error('Failed to check scoring:', scoringError)
      }
    }

    closeModal()
    await loadClients(searchQuery.value || undefined)
  } catch (error) {
    console.error('Ошибка сохранения клиента:', error)
    toast.error('Ошибка при сохранении клиента. Проверьте корректность ИНН и банковских реквизитов.')
  } finally {
    saving.value = false
  }
}

async function deleteClient(client: Client) {
  if (!confirm(`Удалить клиента "${getClientDisplayName(client)}"?`)) return
  try {
    await clientApi.deleteClient(client.id)
    await loadClients(searchQuery.value || undefined)
  } catch (error) {
    console.error('Ошибка удаления клиента:', error)
    toast.error('Ошибка при удалении клиента')
  }
}

function closeModal() {
  showCreateModal.value = false
  showEditModal.value = false
  editingClientId.value = null
  resetForm()
}

function resetForm() {
  form.value = {
    fullName: '',
    clientType: 'INDIVIDUAL',
    inn: '',
    phoneNumber: '',
    email: '',
    passportSeries: '',
    passportNumber: '',
    passportIssuedBy: '',
    passportIssueDate: '',
    passportDepartmentCode: '',
    registrationAddress: '',
    birthDate: '',
    companyName: '',
    kpp: '',
    ogrn: '',
    legalAddress: '',
    actualAddress: '',
    contactPersonPosition: '',
    bankAccount: '',
    bik: '',
    bankName: ''
  }
}

function viewClient(id: number) {
  router.push(`/clients/${id}`)
}

onMounted(() => {
  loadClients()
})
</script>

<style scoped>
.clients-page {
  max-width: 1400px;
  margin: 0 auto;
  padding: var(--spacing-5) var(--spacing-4);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-5);
}

.page-header h1 {
  font-size: var(--font-size-3xl);
  margin: 0;
  font-weight: 700;
  color: var(--color-text);
}

.btn-primary {
  background: var(--color-accent);
  color: white;
  border: none;
  padding: var(--spacing-2) var(--spacing-4);
  border-radius: var(--radius-sm, 4px);
  font-weight: 500;
  cursor: pointer;
  transition: opacity var(--transition-base);
}

.btn-primary:hover:not(:disabled) {
  opacity: 0.9;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.search-bar {
  margin-bottom: var(--spacing-4);
}

.search-bar .input {
  max-width: 400px;
}

.loading-state {
  display: flex;
  justify-content: center;
  padding: var(--spacing-6);
}

.table-container {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md, 8px);
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: var(--font-size-sm);
}

.table th,
.table td {
  padding: var(--spacing-3);
  text-align: left;
  border-bottom: 1px solid var(--color-border);
}

.table th {
  font-weight: 600;
  color: var(--color-text-secondary);
  background: var(--color-background);
}

.clickable-row {
  cursor: pointer;
  transition: background var(--transition-base);
}

.clickable-row:hover {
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

.actions-cell {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-2);
}

.btn-icon {
  padding: var(--spacing-1);
  background: none;
  border: 1px solid transparent;
  border-radius: var(--radius-sm, 4px);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-base);
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-icon:hover {
  color: var(--color-accent);
  border-color: var(--color-border);
  background: var(--color-background);
}

.btn-icon-danger:hover {
  color: #dc2626;
  border-color: #fecaca;
  background: #fef2f2;
}

.text-end {
  text-align: right;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-3);
  padding: var(--spacing-8);
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md, 8px);
  text-align: center;
}

.empty-state svg {
  color: var(--color-border-strong, var(--color-border));
}

.empty-state p {
  color: var(--color-text-secondary);
  margin: 0;
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
}
.badge-primary { background: #dbeafe; color: #1e40af; }
.badge-info { background: #e0f2fe; color: #075985; }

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
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md, 8px);
  max-width: 700px;
  width: 100%;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-4);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  background: var(--color-surface);
  z-index: 10;
  border-radius: var(--radius-md, 8px) var(--radius-md, 8px) 0 0;
}

.modal-header h2 {
  font-size: var(--font-size-xl);
  margin: 0;
  font-weight: 600;
}

.btn-close {
  background: none;
  border: none;
  font-size: 1.5rem;
  line-height: 1;
  color: var(--color-text-secondary);
  cursor: pointer;
  padding: 0;
  width: 2rem;
  height: 2rem;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm, 4px);
  transition: all var(--transition-base);
}

.btn-close:hover {
  color: var(--color-text);
  background: var(--color-background);
}

.modal-body {
  padding: var(--spacing-4);
  overflow-y: auto;
}

.form-section-title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text);
  margin: var(--spacing-4) 0 var(--spacing-3) 0;
  padding-top: var(--spacing-4);
  border-top: 1px solid var(--color-border);
}

.form-section-title:first-child {
  margin-top: 0;
  padding-top: 0;
  border-top: none;
}

.form-group {
  margin-bottom: var(--spacing-3);
  display: flex;
  flex-direction: column;
}

.form-group label {
  font-size: var(--font-size-sm);
  font-weight: 500;
  margin-bottom: var(--spacing-1);
  color: var(--color-text);
}

.input, select.input {
  padding: var(--spacing-2) var(--spacing-3);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm, 4px);
  background: var(--color-background);
  color: var(--color-text);
  font-size: var(--font-size-sm);
  transition: border-color var(--transition-base);
}

.input:focus, select.input:focus {
  outline: none;
  border-color: var(--color-accent);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-3);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-3);
  padding: var(--spacing-4);
  border-top: 1px solid var(--color-border);
  position: sticky;
  bottom: 0;
  background: var(--color-surface);
  border-radius: 0 0 var(--radius-md, 8px) var(--radius-md, 8px);
}

.btn-secondary {
  background: var(--color-surface);
  color: var(--color-text);
  border: 1px solid var(--color-border);
  padding: var(--spacing-2) var(--spacing-4);
  border-radius: var(--radius-sm, 4px);
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base);
}

.btn-secondary:hover {
  background: var(--color-background);
}

@media (max-width: 768px) {
  .clients-page {
    padding: var(--spacing-4) var(--spacing-3);
  }

  .page-header {
    flex-direction: column;
    align-items: stretch;
    gap: var(--spacing-3);
  }

  .page-header h1 {
    font-size: var(--font-size-2xl);
  }

  .search-bar .input {
    max-width: none;
  }

  .form-row {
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