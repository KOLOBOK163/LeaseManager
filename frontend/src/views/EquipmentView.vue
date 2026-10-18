<template>
  <div class="equipment-page">
    <header class="page-header">
      <h1>Оборудование</h1>
      <button @click="openCreateModal" class="btn btn-primary">
        <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16" class="icon-sm">
          <path d="M8 4a.5.5 0 0 1 .5.5v3h3a.5.5 0 0 1 0 1h-3v3a.5.5 0 0 1-1 0v-3h-3a.5.5 0 0 1 0-1h3v-3A.5.5 0 0 1 8 4z"/>
        </svg>
        Добавить оборудование
      </button>
    </header>

    <div class="filters-bar">
      <div class="search-group">
        <!-- Убрали @input="debouncedSearch", так как фильтрация теперь реактивная и мгновенная -->
        <input
          type="search"
          v-model="searchQuery"
          placeholder="Поиск по названию, модели, производителю, категории..."
          class="input"
        />
      </div>
      <div class="filter-group">
        <select v-model="selectedStatus" @change="loadEquipment" class="input">
          <option value="">Все статусы</option>
          <option value="AVAILABLE">Доступно</option>
          <option value="LEASED">В лизинге</option>
          <option value="MAINTENANCE">На обслуживании</option>
          <option value="SOLD">Продано</option>
          <option value="WRITE_OFF">Списано</option>
        </select>
        <!-- Исправлен счетчик -->
        <span class="counter">Найдено: {{ filteredEquipment.length }}</span>
      </div>
    </div>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <!-- Исправлено условие и цикл на filteredEquipment -->
    <div v-else-if="filteredEquipment.length > 0" class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>Название</th>
            <th>Модель</th>
            <th>Производитель</th>
            <th>Категория</th>
            <th>Статус</th>
            <th>Цена</th>
            <th class="text-end">Действия</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in filteredEquipment" :key="item.id">
            <td>
              <router-link :to="`/equipment/${item.id}`" class="link">
                {{ item.name }}
              </router-link>
            </td>
            <td>{{ item.model || '—' }}</td>
            <td>{{ item.manufacturer || '—' }}</td>
            <td>{{ item.categoryName || '—' }}</td>
            <td>
              <span :class="getStatusClass(item.status)">
                {{ getStatusLabel(item.status) }}
              </span>
            </td>
            <td>{{ formatCurrency(item.price) }}</td>
            <td class="text-end actions-cell">
              <button @click="editEquipment(item)" class="btn-icon" title="Редактировать">
                <svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" fill="currentColor" viewBox="0 0 16 16">
                  <path d="M12.146.146a.5.5 0 0 1 .708 0l3 3a.5.5 0 0 1 0 .708l-10 10a.5.5 0 0 1-.168.11l-5 2a.5.5 0 0 1-.65-.65l2-5a.5.5 0 0 1 .11-.168l10-10zM11.207 2.5 13.5 4.793 14.793 3.5 12.5 1.207 11.207 2.5zm1.586 3L10.5 3.207 4 9.707V10h.5a.5.5 0 0 1 .5.5v.5h.5a.5.5 0 0 1 .5.5v.5h.293l6.5-6.5zm-9.761 5.175-.106.106-1.528 3.821 3.821-1.528.106-.106A.5.5 0 0 1 5 12.5V12h-.5a.5.5 0 0 1-.5-.5V11h-.5a.5.5 0 0 1-.468-.325z"/>
                </svg>
              </button>
              <button @click="deleteEquipment(item)" class="btn-icon btn-icon-danger" title="Удалить">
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
        <rect x="2" y="7" width="20" height="14" rx="2" ry="2"/>
        <path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/>
      </svg>
      <p>Оборудование не найдено</p>
    </div>

    <!-- Модальное окно создания/редактирования -->
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content modal-lg" @click.stop>
        <header class="modal-header">
          <h2>{{ showCreateModal ? 'Новое оборудование' : 'Редактирование оборудования' }}</h2>
          <button @click="closeModal" class="btn-close">&times;</button>
        </header>
        <form @submit.prevent="submitForm" class="modal-body">
          <h3 class="form-section-title">Основная информация</h3>
          
          <div class="form-row">
            <div class="form-group">
              <label for="name">Название *</label>
              <input id="name" v-model="form.name" type="text" class="input" required />
            </div>
            <div class="form-group">
              <label for="categoryId">Категория *</label>
              <select id="categoryId" v-model="form.categoryId" class="input" required>
                <option value="" disabled>Выберите категорию</option>
                <option v-for="cat in categories" :key="cat.id" :value="cat.id">
                  {{ cat.name }}
                </option>
              </select>
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="model">Модель</label>
              <input id="model" v-model="form.model" type="text" class="input" />
            </div>
            <div class="form-group">
              <label for="manufacturer">Производитель</label>
              <input id="manufacturer" v-model="form.manufacturer" type="text" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="price">Цена (₽) *</label>
              <input id="price" v-model.number="form.price" type="number" step="0.01" class="input" required />
            </div>
            <div class="form-group">
              <label for="status">Статус</label>
              <select id="status" v-model="form.status" class="input">
                <option value="AVAILABLE">Доступно</option>
                <option value="LEASED">В лизинге</option>
                <option value="MAINTENANCE">На обслуживании</option>
                <option value="SOLD">Продано</option>
                <option value="WRITE_OFF">Списано</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label for="serialNumber">Серийный номер</label>
            <input id="serialNumber" v-model="form.serialNumber" type="text" class="input" />
          </div>

          <div class="form-group">
            <label for="description">Описание</label>
            <textarea id="description" v-model="form.description" class="input" rows="3"></textarea>
          </div>

          <h3 class="form-section-title">Торговые характеристики</h3>

          <div class="form-row">
            <div class="form-group">
              <label for="equipmentType">Тип оборудования</label>
              <select id="equipmentType" v-model="form.equipmentType" class="input">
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
              <label for="dimensions">Габариты (Д×Ш×В, см)</label>
              <input id="dimensions" v-model="form.dimensions" type="text" class="input" placeholder="1200x700x1800" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="weight">Вес (кг)</label>
              <input id="weight" v-model.number="form.weight" type="number" step="0.01" class="input" />
            </div>
            <div class="form-group">
              <label for="volume">Объём (л)</label>
              <input id="volume" v-model.number="form.volume" type="number" step="0.01" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="powerConsumption">Потребляемая мощность (кВт)</label>
              <input id="powerConsumption" v-model.number="form.powerConsumption" type="number" step="0.001" class="input" />
            </div>
            <div class="form-group">
              <label for="voltage">Напряжение (В)</label>
              <input id="voltage" v-model.number="form.voltage" type="number" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="minTemperature">Мин. температура (°C)</label>
              <input id="minTemperature" v-model.number="form.minTemperature" type="number" class="input" />
            </div>
            <div class="form-group">
              <label for="maxTemperature">Макс. температура (°C)</label>
              <input id="maxTemperature" v-model.number="form.maxTemperature" type="number" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="energyClass">Класс энергоэффективности</label>
              <input id="energyClass" v-model="form.energyClass" type="text" class="input" placeholder="A++" />
            </div>
            <div class="form-group">
              <label for="bodyMaterial">Материал корпуса</label>
              <input id="bodyMaterial" v-model="form.bodyMaterial" type="text" class="input" />
            </div>
          </div>

          <div class="form-group">
            <label for="countryOfOrigin">Страна производства</label>
            <input id="countryOfOrigin" v-model="form.countryOfOrigin" type="text" class="input" />
          </div>

          <h3 class="form-section-title">Установка и обслуживание</h3>

          <div class="form-row">
            <div class="form-group">
              <label for="installationAddress">Адрес установки</label>
              <input id="installationAddress" v-model="form.installationAddress" type="text" class="input" />
            </div>
            <div class="form-group">
              <label for="installationDate">Дата установки</label>
              <input id="installationDate" v-model="form.installationDate" type="date" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="warrantyMonths">Гарантийный срок (мес.)</label>
              <input id="warrantyMonths" v-model.number="form.warrantyMonths" type="number" class="input" />
            </div>
            <div class="form-group">
              <label for="serviceContractNumber">Сервисный контракт №</label>
              <input id="serviceContractNumber" v-model="form.serviceContractNumber" type="text" class="input" />
            </div>
          </div>

          <div class="form-row">
            <div class="form-group">
              <label for="lastMaintenanceDate">Дата последнего ТО</label>
              <input id="lastMaintenanceDate" v-model="form.lastMaintenanceDate" type="date" class="input" />
            </div>
            <div class="form-group">
              <label for="nextMaintenanceDate">Дата следующего ТО</label>
              <input id="nextMaintenanceDate" v-model="form.nextMaintenanceDate" type="date" class="input" />
            </div>
          </div>

          <div class="form-group">
            <label for="maintenanceNotes">Примечания по обслуживанию</label>
            <textarea id="maintenanceNotes" v-model="form.maintenanceNotes" class="input" rows="2"></textarea>
          </div>

          <div class="modal-footer">
            <button type="button" @click="closeModal" class="btn btn-secondary">Отмена</button>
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
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { equipmentApi, type Equipment, type CreateEquipmentRequest, type UpdateEquipmentRequest, type Category } from '@/types/equipment'

const router = useRouter()
const equipment = ref<Equipment[]>([])
const categories = ref<Category[]>([])
const loading = ref(false)
const saving = ref(false)
const searchQuery = ref('')
const selectedStatus = ref('')
const showCreateModal = ref(false)
const showEditModal = ref(false)
const editingEquipmentId = ref<number | null>(null)

// ✅ ИСПРАВЛЕНО: Умная фильтрация на стороне клиента
const filteredEquipment = computed(() => {
  let result = equipment.value

  // 1. Сначала фильтруем по статусу, если он выбран
  if (selectedStatus.value) {
    result = result.filter(item => item.status === selectedStatus.value)
  }

  // 2. Затем фильтруем по поисковому запросу
  if (searchQuery.value.trim()) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item =>
      item.name.toLowerCase().includes(query) ||
      (item.model && item.model.toLowerCase().includes(query)) ||
      (item.manufacturer && item.manufacturer.toLowerCase().includes(query)) ||
      (item.categoryName && item.categoryName.toLowerCase().includes(query)) // Добавили поиск по категории
    )
  }

  return result
})

const form = reactive<CreateEquipmentRequest>({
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

const loadEquipment = async () => {
  loading.value = true
  try {
    // Загружаем все данные, а фильтрацию по статусу и поиску делает computed property
    equipment.value = await equipmentApi.getEquipment(selectedStatus.value || undefined)
  } catch (error) {
    console.error('Ошибка загрузки оборудования:', error)
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    categories.value = await equipmentApi.getCategories()
  } catch (error) {
    console.error('Ошибка загрузки категорий:', error)
  }
}

const openCreateModal = () => {
  showCreateModal.value = true
  showEditModal.value = false
  editingEquipmentId.value = null
  resetForm()
}

const editEquipment = (item: Equipment) => {
  editingEquipmentId.value = item.id
  Object.assign(form, {
    name: item.name,
    categoryId: item.categoryId,
    price: Number(item.price),
    model: item.model || '',
    manufacturer: item.manufacturer || '',
    serialNumber: item.serialNumber || '',
    yearOfManufacture: item.yearOfManufacture,
    status: item.status,
    description: item.description || '',
    equipmentType: item.equipmentType,
    dimensions: item.dimensions || '',
    weight: item.weight,
    powerConsumption: item.powerConsumption,
    voltage: item.voltage,
    minTemperature: item.minTemperature,
    maxTemperature: item.maxTemperature,
    volume: item.volume,
    bodyMaterial: item.bodyMaterial || '',
    installationAddress: item.installationAddress || '',
    installationDate: item.installationDate,
    nextMaintenanceDate: item.nextMaintenanceDate,
    warrantyMonths: item.warrantyMonths,
    serviceContractNumber: item.serviceContractNumber || '',
    energyClass: item.energyClass || '',
    countryOfOrigin: item.countryOfOrigin || '',
    lastMaintenanceDate: item.lastMaintenanceDate,
    maintenanceNotes: item.maintenanceNotes || ''
  })
  showEditModal.value = true
}

const submitForm = async () => {
  saving.value = true
  try {
    if (editingEquipmentId.value) {
      await equipmentApi.updateEquipment(editingEquipmentId.value, form as UpdateEquipmentRequest)
    } else {
      await equipmentApi.createEquipment(form)
    }
    closeModal()
    await loadEquipment()
  } catch (error) {
    console.error('Ошибка сохранения оборудования:', error)
    alert('Ошибка при сохранении оборудования')
  } finally {
    saving.value = false
  }
}

const deleteEquipment = async (item: Equipment) => {
  if (!confirm(`Удалить оборудование "${item.name}"?`)) return
  try {
    await equipmentApi.deleteEquipment(item.id)
    await loadEquipment()
  } catch (error) {
    console.error('Ошибка удаления оборудования:', error)
    alert('Ошибка при удалении оборудования')
  }
}

const closeModal = () => {
  showCreateModal.value = false
  showEditModal.value = false
  editingEquipmentId.value = null
  resetForm()
}

const resetForm = () => {
  Object.assign(form, {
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
}

onMounted(() => {
  loadEquipment()
  loadCategories()
})
</script>

<style scoped>
/* Стили остались без изменений, они корректны */
.equipment-page {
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

.link {
  color: var(--color-accent, #3b82f6);
  font-weight: 500;
  text-decoration: none;
}

.link:hover {
  color: var(--color-accent-hover, #2563eb);
  text-decoration: underline;
}

.text-end {
  text-align: right;
}

.actions-cell {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-2, 0.5rem);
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
}

.empty-state svg {
  color: var(--color-border-strong, #cbd5e1);
}

.empty-state p {
  color: var(--color-text-secondary, #64748b);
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
.badge-primary { background: #dbeafe; color: #1e40af; }
.badge-warning { background: #fef3c7; color: #92400e; }
.badge-info { background: #e0f2fe; color: #075985; }
.badge-secondary { background: #f1f5f9; color: #475569; }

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

.btn-primary {
  background: var(--color-accent, #3b82f6);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: var(--color-accent-hover, #2563eb);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: var(--color-surface, #ffffff);
  color: var(--color-text, #0f172a);
  border-color: var(--color-border, #e2e8f0);
}

.btn-secondary:hover {
  background: var(--color-background, #f8fafc);
}

.icon-sm {
  width: 16px;
  height: 16px;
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
  max-width: 800px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
}

.modal-content.modal-lg {
  max-width: 900px;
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
  color: var(--color-text, #0f172a);
  background: var(--color-background, #f8fafc);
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
  .equipment-page {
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

  .modal-content {
    max-height: 100vh;
    border-radius: 0;
  }

  .modal-header, .modal-footer {
    border-radius: 0;
  }
}
</style>