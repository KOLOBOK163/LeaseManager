<template>
  <div class="equipment-detail-page">
    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <div v-else-if="error" class="error-state">
      <p>{{ error }}</p>
      <button @click="goBack" class="btn btn-secondary">Назад к списку</button>
    </div>

    <template v-else-if="equipment">
      <nav class="breadcrumb">
        <router-link to="/equipment" class="breadcrumb-link">Оборудование</router-link>
        <span class="breadcrumb-separator">/</span>
        <span>{{ equipment.name }}</span>
      </nav>

      <header class="page-header">
        <h1>{{ equipment.name }}</h1>
        <div class="header-actions">
          <button @click="showStatusModal = true" class="btn btn-outline">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
              <path d="M8 1a2 2 0 0 1 2 2v2H6V3a2 2 0 0 1 2-2zm3 4V3a3 3 0 1 0-6 0v2H3.36a1.5 1.5 0 0 0-1.483 1.277L.85 13.13A1.5 1.5 0 0 0 2.34 15h11.32a1.5 1.5 0 0 0 1.488-1.87l-1.04-4.853A1.5 1.5 0 0 0 12.64 5H11zm-4 7a1 1 0 1 1-2 0 1 1 0 0 1 2 0zm3-1a1 1 0 1 0 0 2 1 1 0 0 0 0-2z"/>
            </svg>
            Сменить статус
          </button>
          <button @click="openEditModal" class="btn btn-primary">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
              <path d="M12.146.146a.5.5 0 0 1 .708 0l3 3a.5.5 0 0 1 0 .708l-10 10a.5.5 0 0 1-.168.11l-5 2a.5.5 0 0 1-.65-.65l2-5a.5.5 0 0 1 .11-.168l10-10zM11.207 2.5 13.5 4.793 14.793 3.5 12.5 1.207 11.207 2.5zm1.586 3L10.5 3.207 4 9.707V10h.5a.5.5 0 0 1 .5.5v.5h.5a.5.5 0 0 1 .5.5v.5h.293l6.5-6.5zm-9.761 5.175-.106.106-1.528 3.821 3.821-1.528.106-.106A.5.5 0 0 1 5 12.5V12h-.5a.5.5 0 0 1-.5-.5V11h-.5a.5.5 0 0 1-.468-.325z"/>
            </svg>
            Редактировать
          </button>
          <button @click="confirmDelete" class="btn btn-danger">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
              <path d="M5.5 5.5A.5.5 0 0 1 6 6v6a.5.5 0 0 1-1 0V6a.5.5 0 0 1 .5-.5zm2.5 0a.5.5 0 0 1 .5.5v6a.5.5 0 0 1-1 0V6a.5.5 0 0 1 .5-.5zm3 .5a.5.5 0 0 0-1 0v6a.5.5 0 0 0 1 0V6z"/>
              <path d="M14.5 3a1 1 0 0 1-1 1H13v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V4h-.5a1 1 0 0 1-1-1V2a1 1 0 0 1 1-1H6a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1h3.5a1 1 0 0 1 1 1v1zM4.118 4 4 4.059V13a1 1 0 0 0 1 1h6a1 1 0 0 0 1-1V4.059L11.882 4H4.118zM2.5 3V2h11v1h-11z"/>
            </svg>
            Удалить
          </button>
          <button @click="createContract" class="btn btn-success" v-if="equipment.status === 'AVAILABLE'">
            <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
              <path d="M14 4.5V14a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V2a2 2 0 0 1 2-2h5.5L14 4.5zm-3 0A1.5 1.5 0 0 1 9.5 3V1H4a1 1 0 0 0-1 1v12a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1V4.5h-2z"/>
              <path d="M4.5 12.5A.5.5 0 0 1 5 12h3a.5.5 0 0 1 0 1H5a.5.5 0 0 1-.5-.5zm0-2A.5.5 0 0 1 5 10h6a.5.5 0 0 1 0 1H5a.5.5 0 0 1-.5-.5zm0-2A.5.5 0 0 1 5 8h6a.5.5 0 0 1 0 1H5a.5.5 0 0 1-.5-.5zm-9 0a.5.5 0 0 1 .5-.5h6a.5.5 0 0 1 0 1h-6a.5.5 0 0 1-.5-.5z"/>
            </svg>
            Создать договор
          </button>
          <button @click="goBack" class="btn btn-secondary">Назад</button>
        </div>
      </header>

      <div class="detail-grid">
        <!-- Основная информация -->
        <section class="detail-section">
          <h2>Основная информация</h2>
          <dl class="info-grid">
            <div class="info-item">
              <dt>Статус</dt>
              <dd>
                <span :class="getStatusClass(equipment.status)">
                  {{ getStatusLabel(equipment.status) }}
                </span>
              </dd>
            </div>
            <div class="info-item">
              <dt>Стоимость</dt>
              <dd class="price">{{ formatCurrency(equipment.price) }}</dd>
            </div>
            <div class="info-item">
              <dt>Производитель</dt>
              <dd>{{ equipment.manufacturer || '—' }}</dd>
            </div>
            <div class="info-item">
              <dt>Модель</dt>
              <dd>{{ equipment.model || '—' }}</dd>
            </div>
            <div class="info-item">
              <dt>Год выпуска</dt>
              <dd>{{ equipment.yearOfManufacture || '—' }}</dd>
            </div>
            <div class="info-item">
              <dt>Серийный номер</dt>
              <dd>{{ equipment.serialNumber || '—' }}</dd>
            </div>
            <div class="info-item">
              <dt>Категория</dt>
              <dd>{{ equipment.categoryName || '—' }}</dd>
            </div>
            <div class="info-item">
              <dt>Тип оборудования</dt>
              <dd>{{ getEquipmentTypeLabel(equipment.equipmentType) }}</dd>
            </div>
          </dl>
        </section>

        <!-- Описание -->
        <section class="detail-section" v-if="equipment.description">
          <h2>Описание</h2>
          <p class="description-text">{{ equipment.description }}</p>
        </section>

        <!-- Технические характеристики -->
        <section class="detail-section">
          <h2>Технические характеристики</h2>
          <dl class="info-grid">
            <div class="info-item" v-if="equipment.dimensions">
              <dt>Габариты (Д×Ш×В)</dt>
              <dd>{{ equipment.dimensions }} см</dd>
            </div>
            <div class="info-item" v-if="equipment.weight">
              <dt>Вес</dt>
              <dd>{{ equipment.weight }} кг</dd>
            </div>
            <div class="info-item" v-if="equipment.volume">
              <dt>Объём</dt>
              <dd>{{ equipment.volume }} л</dd>
            </div>
            <div class="info-item" v-if="equipment.powerConsumption">
              <dt>Потребляемая мощность</dt>
              <dd>{{ equipment.powerConsumption }} кВт</dd>
            </div>
            <div class="info-item" v-if="equipment.voltage">
              <dt>Напряжение</dt>
              <dd>{{ equipment.voltage }} В</dd>
            </div>
            <div class="info-item" v-if="equipment.energyClass">
              <dt>Энергокласс</dt>
              <dd><span class="badge badge-success">{{ equipment.energyClass }}</span></dd>
            </div>
            <div class="info-item" v-if="equipment.countryOfOrigin">
              <dt>Страна производства</dt>
              <dd>{{ equipment.countryOfOrigin }}</dd>
            </div>
            <div class="info-item" v-if="equipment.minTemperature !== null && equipment.minTemperature !== undefined && equipment.maxTemperature !== null && equipment.maxTemperature !== undefined">
              <dt>Температурный режим</dt>
              <dd>{{ equipment.minTemperature }}°C ... {{ equipment.maxTemperature }}°C</dd>
            </div>
            <div class="info-item" v-if="equipment.bodyMaterial">
              <dt>Материал корпуса</dt>
              <dd>{{ equipment.bodyMaterial }}</dd>
            </div>
          </dl>
        </section>

        <!-- Гарантия и обслуживание -->
        <section class="detail-section" v-if="equipment.warrantyMonths || equipment.serviceContractNumber">
          <h2>Гарантия и обслуживание</h2>
          <dl class="info-grid">
            <div class="info-item" v-if="equipment.warrantyMonths">
              <dt>Гарантийный срок</dt>
              <dd>{{ equipment.warrantyMonths }} мес.</dd>
            </div>
            <div class="info-item" v-if="equipment.serviceContractNumber">
              <dt>Номер сервисного контракта</dt>
              <dd>{{ equipment.serviceContractNumber }}</dd>
            </div>
            <div class="info-item" v-if="equipment.lastMaintenanceDate">
              <dt>Последнее ТО</dt>
              <dd>{{ formatDate(equipment.lastMaintenanceDate) }}</dd>
            </div>
            <div class="info-item" v-if="equipment.nextMaintenanceDate">
              <dt>Следующее ТО</dt>
              <dd>{{ formatDate(equipment.nextMaintenanceDate) }}</dd>
            </div>
            <div class="info-item full-width" v-if="equipment.maintenanceNotes">
              <dt>Примечания по обслуживанию</dt>
              <dd>{{ equipment.maintenanceNotes }}</dd>
            </div>
          </dl>
        </section>

        <!-- Установка -->
        <section class="detail-section" v-if="equipment.installationAddress || equipment.installationDate">
          <h2>Установка</h2>
          <dl class="info-grid">
            <div class="info-item" v-if="equipment.installationAddress">
              <dt>Адрес установки</dt>
              <dd>{{ equipment.installationAddress }}</dd>
            </div>
            <div class="info-item" v-if="equipment.installationDate">
              <dt>Дата установки</dt>
              <dd>{{ formatDate(equipment.installationDate) }}</dd>
            </div>
          </dl>
        </section>
      </div>
    </template>

    <!-- Модальное окно смены статуса -->
    <div v-if="showStatusModal" class="modal-overlay" @click="showStatusModal = false">
      <div class="modal-content modal-sm" @click.stop>
        <header class="modal-header">
          <h2>Сменить статус</h2>
          <button @click="showStatusModal = false" class="btn-close">&times;</button>
        </header>
        <div class="modal-body">
          <div class="form-group">
            <label for="newStatus">Новый статус</label>
            <select id="newStatus" v-model="newStatus" class="input" required>
              <option value="AVAILABLE">Доступно</option>
              <option value="LEASED">В лизинге</option>
              <option value="MAINTENANCE">На обслуживании</option>
              <option value="SOLD">Продано</option>
              <option value="WRITE_OFF">Списано</option>
            </select>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showStatusModal = false" class="btn btn-secondary">Отмена</button>
          <button @click="changeStatus" class="btn btn-primary" :disabled="submitting">
            {{ submitting ? 'Сохранение...' : 'Изменить' }}
          </button>
        </div>
      </div>
    </div>

    <!-- Модальное окно редактирования -->
    <div v-if="showEditModal" class="modal-overlay" @click="showEditModal = false">
      <div class="modal-content modal-lg" @click.stop>
        <header class="modal-header">
          <h2>Редактировать оборудование</h2>
          <button @click="showEditModal = false" class="btn-close">&times;</button>
        </header>
        <form @submit.prevent="saveChanges" class="modal-body">
          <h3 class="form-section-title">Основная информация</h3>
          <div class="form-row">
            <div class="form-group">
              <label for="editName">Название *</label>
              <input id="editName" v-model="editForm.name" type="text" class="input" required />
            </div>
            <div class="form-group">
              <label for="editCategory">Категория</label>
              <input id="editCategory" :value="equipment?.categoryName" type="text" class="input" disabled title="Категория меняется через общий справочник" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editManufacturer">Производитель</label>
              <input id="editManufacturer" v-model="editForm.manufacturer" type="text" class="input" />
            </div>
            <div class="form-group">
              <label for="editModel">Модель</label>
              <input id="editModel" v-model="editForm.model" type="text" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editPrice">Цена (₽) *</label>
              <input id="editPrice" v-model.number="editForm.price" type="number" step="0.01" class="input" required />
            </div>
            <div class="form-group">
              <label for="editYear">Год выпуска</label>
              <input id="editYear" v-model.number="editForm.yearOfManufacture" type="number" class="input" />
            </div>
          </div>

          <div class="form-group">
            <label for="editSerialNumber">Серийный номер</label>
            <input id="editSerialNumber" v-model="editForm.serialNumber" type="text" class="input" />
          </div>

          <h3 class="form-section-title">Характеристики торгового оборудования</h3>
          <div class="form-row">
            <div class="form-group">
              <label for="editEquipmentType">Тип оборудования</label>
              <select id="editEquipmentType" v-model="editForm.equipmentType" class="input">
                <option value="">Не указан</option>
                <option value="REFRIGERATOR">Холодильник</option>
                <option value="FREEZER">Морозильник</option>
                <option value="SHOWCASE">Витрина</option>
                <option value="CASH_REGISTER">Кассовый аппарат</option>
                <option value="SCALE">Весы</option>
                <option value="SHELVING">Стеллажи</option>
                <option value="COOLER">Охладитель</option>
                <option value="HEAT_DISPLAY">Тепловая витрина</option>
                <option value="SLICER">Слайсер</option>
                <option value="PACKAGING_MACHINE">Упаковочная машина</option>
                <option value="TERMINAL">Платёжный терминал</option>
                <option value="SCANNER">Сканер штрих-кодов</option>
                <option value="OTHER">Другое</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editDimensions">Габариты (Д×Ш×В, см)</label>
              <input id="editDimensions" v-model="editForm.dimensions" type="text" class="input" placeholder="1200x750x2000" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editWeight">Вес (кг)</label>
              <input id="editWeight" v-model.number="editForm.weight" type="number" step="0.01" class="input" />
            </div>
            <div class="form-group">
              <label for="editVolume">Объём (л)</label>
              <input id="editVolume" v-model.number="editForm.volume" type="number" step="0.01" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editPower">Потребляемая мощность (кВт)</label>
              <input id="editPower" v-model.number="editForm.powerConsumption" type="number" step="0.001" class="input" />
            </div>
            <div class="form-group">
              <label for="editVoltage">Напряжение (В)</label>
              <input id="editVoltage" v-model.number="editForm.voltage" type="number" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editMinTemp">Мин. температура (°C)</label>
              <input id="editMinTemp" v-model.number="editForm.minTemperature" type="number" class="input" />
            </div>
            <div class="form-group">
              <label for="editMaxTemp">Макс. температура (°C)</label>
              <input id="editMaxTemp" v-model.number="editForm.maxTemperature" type="number" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editBodyMaterial">Материал корпуса</label>
              <input id="editBodyMaterial" v-model="editForm.bodyMaterial" type="text" class="input" />
            </div>
            <div class="form-group">
              <label for="editEnergyClass">Энергокласс</label>
              <input id="editEnergyClass" v-model="editForm.energyClass" type="text" class="input" placeholder="A++" />
            </div>
          </div>

          <div class="form-group">
            <label for="editCountry">Страна производства</label>
            <input id="editCountry" v-model="editForm.countryOfOrigin" type="text" class="input" />
          </div>

          <h3 class="form-section-title">Установка и обслуживание</h3>
          <div class="form-group">
            <label for="editInstallAddress">Адрес установки</label>
            <input id="editInstallAddress" v-model="editForm.installationAddress" type="text" class="input" />
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editInstallDate">Дата установки</label>
              <input id="editInstallDate" v-model="editForm.installationDate" type="date" class="input" />
            </div>
            <div class="form-group">
              <label for="editWarranty">Гарантийный срок (мес.)</label>
              <input id="editWarranty" v-model.number="editForm.warrantyMonths" type="number" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="editLastMaintenance">Дата последнего ТО</label>
              <input id="editLastMaintenance" v-model="editForm.lastMaintenanceDate" type="date" class="input" />
            </div>
            <div class="form-group">
              <label for="editNextMaintenance">Дата следующего ТО</label>
              <input id="editNextMaintenance" v-model="editForm.nextMaintenanceDate" type="date" class="input" />
            </div>
          </div>

          <div class="form-group">
            <label for="editServiceContract">Номер сервисного контракта</label>
            <input id="editServiceContract" v-model="editForm.serviceContractNumber" type="text" class="input" />
          </div>

          <div class="form-group">
            <label for="editMaintenanceNotes">Примечание по обслуживанию</label>
            <textarea id="editMaintenanceNotes" v-model="editForm.maintenanceNotes" class="input" rows="3"></textarea>
          </div>

          <div class="form-group">
            <label for="editDescription">Общее описание</label>
            <textarea id="editDescription" v-model="editForm.description" class="input" rows="3"></textarea>
          </div>

          <div class="modal-footer">
            <button type="button" @click="showEditModal = false" class="btn btn-secondary">Отмена</button>
            <button type="submit" class="btn btn-primary" :disabled="submitting">
              {{ submitting ? 'Сохранение...' : 'Сохранить' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { equipmentApi, type Equipment, type EquipmentType, type UpdateEquipmentRequest } from '@/types/equipment'

const route = useRoute()
const router = useRouter()

const equipment = ref<Equipment | null>(null)
const loading = ref(true)
const error = ref('')
const showStatusModal = ref(false)
const showEditModal = ref(false)
const submitting = ref(false)
const newStatus = ref('')

const editForm = ref<UpdateEquipmentRequest>({
  name: '',
  categoryId: 0,
  price: 0,
  model: '',
  manufacturer: '',
  serialNumber: '',
  yearOfManufacture: undefined,
  status: 'AVAILABLE',
  description: '',
  equipmentType: undefined,
  dimensions: '',
  weight: undefined,
  powerConsumption: undefined,
  voltage: undefined,
  minTemperature: undefined,
  maxTemperature: undefined,
  volume: undefined,
  bodyMaterial: '',
  installationAddress: '',
  installationDate: undefined,
  nextMaintenanceDate: undefined,
  warrantyMonths: undefined,
  serviceContractNumber: '',
  energyClass: '',
  countryOfOrigin: '',
  lastMaintenanceDate: undefined,
  maintenanceNotes: ''
})

const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    minimumFractionDigits: 0
  }).format(amount)
}

const getStatusClass = (status: string) => {
  const classes: Record<string, string> = {
    AVAILABLE: 'badge-success',
    LEASED: 'badge-primary',
    MAINTENANCE: 'badge-warning',
    SOLD: 'badge-info',
    WRITE_OFF: 'badge-secondary'
  }
  return `badge ${classes[status] || 'badge-secondary'}`
}

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    AVAILABLE: 'Доступно',
    LEASED: 'В лизинге',
    MAINTENANCE: 'На обслуживании',
    SOLD: 'Продано',
    WRITE_OFF: 'Списано'
  }
  return labels[status] || status
}

const getEquipmentTypeLabel = (type?: string) => {
  if (!type) return '—'
  const labels: Record<string, string> = {
    REFRIGERATOR: 'Холодильник',
    FREEZER: 'Морозильник',
    SHOWCASE: 'Витрина',
    CASH_REGISTER: 'Кассовый аппарат',
    SCALE: 'Весы',
    SHELVING: 'Стеллажи',
    COOLER: 'Охладитель',
    HEAT_DISPLAY: 'Тепловая витрина',
    SLICER: 'Слайсер',
    PACKAGING_MACHINE: 'Упаковочная машина',
    TERMINAL: 'Платёжный терминал',
    SCANNER: 'Сканер штрих-кодов',
    OTHER: 'Другое'
  }
  return labels[type] || type
}

const formatDate = (dateString: string | undefined) => {
  if (!dateString) return '—'
  return new Date(dateString).toLocaleDateString('ru-RU')
}

async function changeStatus() {
  if (!equipment.value || !newStatus.value) return

  submitting.value = true

  try {
    await equipmentApi.changeStatus(equipment.value.id, newStatus.value as any)
    showStatusModal.value = false
    await loadEquipment()
  } catch (err) {
    console.error('Ошибка смены статуса:', err)
    alert('Ошибка при смене статуса')
  } finally {
    submitting.value = false
  }
}

function openEditModal() {
  if (!equipment.value) return

  editForm.value = {
    name: equipment.value.name,
    categoryId: equipment.value.categoryId,
    price: equipment.value.price,
    model: equipment.value.model || '',
    manufacturer: equipment.value.manufacturer || '',
    serialNumber: equipment.value.serialNumber || '',
    yearOfManufacture: equipment.value.yearOfManufacture,
    status: equipment.value.status,
    description: equipment.value.description || '',
    equipmentType: equipment.value.equipmentType,
    dimensions: equipment.value.dimensions || '',
    weight: equipment.value.weight,
    powerConsumption: equipment.value.powerConsumption,
    voltage: equipment.value.voltage,
    minTemperature: equipment.value.minTemperature,
    maxTemperature: equipment.value.maxTemperature,
    volume: equipment.value.volume,
    bodyMaterial: equipment.value.bodyMaterial || '',
    installationAddress: equipment.value.installationAddress || '',
    installationDate: equipment.value.installationDate,
    nextMaintenanceDate: equipment.value.nextMaintenanceDate,
    warrantyMonths: equipment.value.warrantyMonths,
    serviceContractNumber: equipment.value.serviceContractNumber || '',
    energyClass: equipment.value.energyClass || '',
    countryOfOrigin: equipment.value.countryOfOrigin || '',
    lastMaintenanceDate: equipment.value.lastMaintenanceDate,
    maintenanceNotes: equipment.value.maintenanceNotes || ''
  }
  showEditModal.value = true
}

async function saveChanges() {
  if (!equipment.value) return

  submitting.value = true

  try {
    await equipmentApi.updateEquipment(equipment.value.id, editForm.value as UpdateEquipmentRequest)
    showEditModal.value = false
    await loadEquipment()
    alert('Оборудование успешно обновлено')
  } catch (err) {
    console.error('Ошибка сохранения:', err)
    alert('Ошибка при сохранении изменений')
  } finally {
    submitting.value = false
  }
}

async function confirmDelete() {
  if (!equipment.value) return

  if (!confirm(`Удалить оборудование "${equipment.value.name}"?`)) return

  try {
    await equipmentApi.deleteEquipment(equipment.value.id)
    router.push('/equipment')
  } catch (err) {
    console.error('Ошибка удаления:', err)
    alert('Ошибка при удалении оборудования')
  }
}

async function loadEquipment() {
  loading.value = true
  error.value = ''

  try {
    const id = Number(route.params.id)
    equipment.value = await equipmentApi.getEquipmentById(id)
  } catch (err) {
    console.error('Ошибка загрузки оборудования:', err)
    error.value = 'Оборудование не найдено'
  } finally {
    loading.value = false
  }
}

function goBack() {
  router.push('/equipment')
}

function createContract() {
  router.push({
    path: '/contracts',
    query: { equipmentId: equipment.value?.id }
  })
}

onMounted(() => {
  loadEquipment()
})
</script>

<style scoped>
.equipment-detail-page {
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

.breadcrumb-separator {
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

.description-text {
  margin: 0;
  color: var(--color-text-secondary, #64748b);
  line-height: 1.6;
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

.btn-danger {
  background: #dc2626;
  color: white;
}

.btn-danger:hover:not(:disabled) {
  background: #b91c1c;
}

.btn-success {
  background: #16a34a;
  color: white;
}

.btn-success:hover:not(:disabled) {
  background: #15803d;
}

.icon-sm {
  width: 16px;
  height: 16px;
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
.badge-primary { background: #dbeafe; color: #1e40af; }
.badge-warning { background: #fef3c7; color: #92400e; }
.badge-info { background: #e0f2fe; color: #075985; }
.badge-secondary { background: #f1f5f9; color: #475569; }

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

.form-section-title {
  font-size: var(--font-size-base, 1rem);
  font-weight: 600;
  color: var(--color-text, #0f172a);
  margin: var(--spacing-4, 1rem) 0 var(--spacing-3, 0.75rem) 0;
  padding-top: var(--spacing-4, 1rem);
  border-top: 1px solid var(--color-border, #e2e8f0);
}

.form-section-title:first-child {
  margin-top: 0;
  padding-top: 0;
  border-top: none;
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

.input:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

textarea.input {
  resize: vertical;
  min-height: 80px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--spacing-3, 0.75rem);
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
  .equipment-detail-page {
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

  .info-grid {
    grid-template-columns: 1fr;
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