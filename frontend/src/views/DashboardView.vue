<template>
  <div class="dashboard-page">
    <header class="page-header">
      <h1>Панель управления</h1>
    </header>

    <!-- Статистика -->
    <section class="stats-section">
      <dl class="stats-grid">
        <div class="stat-item">
          <dt>Активных договоров</dt>
          <dd>{{ stats.activeContracts }}</dd>
        </div>
        <div class="stat-item">
          <dt>Клиентов</dt>
          <dd>{{ stats.totalClients }}</dd>
        </div>
        <div class="stat-item" :class="{ 'stat-warning': stats.overduePayments > 0 }">
          <dt>Просроченных платежей</dt>
          <dd>{{ stats.overduePayments }}</dd>
        </div>
        <div class="stat-item">
          <dt>Свободного оборудования</dt>
          <dd>{{ stats.freeEquipment }}</dd>
        </div>
      </dl>
    </section>

    <!-- График платежей -->
    <section class="chart-section">
      <h2>Поступления по месяцам</h2>
      <div v-if="loadingChart" class="loading-state">
        <div class="loading-spinner"></div>
      </div>
      <div v-else-if="chartError" class="error-state">
        <p>{{ chartError }}</p>
      </div>
      <div v-else class="chart-container">
        <Line :data="chartData" :options="chartOptions" />
      </div>
    </section>

    <!-- Предстоящие платежи -->
    <section class="payments-section">
      <h2>Ближайшие платежи на этой неделе</h2>

      <div v-if="loadingPayments" class="loading-state">
        <div class="loading-spinner"></div>
      </div>

      <div v-else-if="upcomingPayments.length === 0" class="empty-state">
        <p>Нет платежей на ближайшие 7 дней</p>
      </div>

      <div v-else class="table-container">
        <table class="table">
          <thead>
            <tr>
              <th>Дата</th>
              <th>Договор</th>
              <th>Клиент</th>
              <th>Сумма</th>
              <th>Статус</th>
              <th class="text-end">Действия</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="payment in upcomingPayments" :key="payment.paymentScheduleId">
              <td>{{ formatDate(payment.paymentDate) }}</td>
              <td>
                <router-link :to="`/contracts/${payment.contractId}`" class="link">
                  {{ payment.contractNumber }}
                </router-link>
              </td>
              <td>{{ payment.clientName }}</td>
              <td><strong>{{ formatCurrency(payment.amount) }}</strong></td>
              <td>
                <span :class="getStatusBadgeClass(payment.status)">
                  {{ getStatusLabel(payment.status) }}
                </span>
              </td>
              <td class="text-end">
                <router-link
                  :to="`/contracts/${payment.contractId}/payments`"
                  class="btn btn-sm btn-outline-primary"
                >
                  Перейти
                </router-link>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { Line } from 'vue-chartjs'
import type { ChartData } from 'chart.js'
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js'
import { dashboardApi, type DashboardStats, type UpcomingPayment, type PaymentChart } from '@/api/dashboard'

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
)

const stats = reactive<DashboardStats>({
  activeContracts: 0,
  totalClients: 0,
  overduePayments: 0,
  freeEquipment: 0
})

const upcomingPayments = ref<UpcomingPayment[]>([])
const paymentChart = ref<PaymentChart | null>(null)

const loadingChart = ref(true)
const loadingPayments = ref(true)
const chartError = ref('')

const chartMonths = ref<string[]>([])
const chartAmounts = ref<number[]>([])

const chartData = computed<ChartData<'line'>>(() => ({
  labels: chartMonths.value,
  datasets: [
    {
      label: 'Поступления (руб.)',
      data: chartAmounts.value,
      borderColor: 'rgb(13, 110, 253)',
      backgroundColor: 'rgba(13, 110, 253, 0.1)',
      fill: true,
      tension: 0.4,
      pointRadius: 4,
      pointHoverRadius: 6
    }
  ]
}))

const chartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: {
      display: false
    },
    tooltip: {
      backgroundColor: '#0f172a',
      titleColor: '#ffffff',
      bodyColor: '#ffffff',
      padding: 12,
      displayColors: false,
      callbacks: {
        label: function(context: any) {
          return 'Сумма: ' + formatCurrency(context.parsed.y)
        }
      }
    }
  },
  scales: {
    y: {
      beginAtZero: true,
      ticks: {
        callback: function(value: any) {
          return new Intl.NumberFormat('ru-RU', {
            style: 'currency',
            currency: 'RUB',
            minimumFractionDigits: 0,
            notation: 'compact'
          }).format(value)
        },
        color: '#64748b',
        font: {
          family: 'inherit',
          size: 12
        }
      },
      grid: {
        color: '#e2e8f0'
      }
    },
    x: {
      ticks: {
        color: '#64748b',
        font: {
          family: 'inherit',
          size: 12
        }
      },
      grid: {
        display: false
      }
    }
  }
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('ru-RU', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric'
  })
}

const formatCurrency = (amount: number) => {
  return new Intl.NumberFormat('ru-RU', {
    style: 'currency',
    currency: 'RUB',
    minimumFractionDigits: 0
  }).format(amount)
}

const getStatusBadgeClass = (status: string) => {
  switch (status) {
    case 'PENDING': return 'badge bg-warning'
    case 'OVERDUE': return 'badge bg-danger'
    case 'PAID': return 'badge bg-success'
    default: return 'badge bg-secondary'
  }
}

const getStatusLabel = (status: string) => {
  switch (status) {
    case 'PENDING': return 'Ожидается'
    case 'OVERDUE': return 'Просрочен'
    case 'PAID': return 'Оплачен'
    default: return status
  }
}

const loadStats = async () => {
  try {
    const data = await dashboardApi.getStats()
    stats.activeContracts = data.activeContracts
    stats.totalClients = data.totalClients
    stats.overduePayments = data.overduePayments
    stats.freeEquipment = data.freeEquipment
  } catch (e) {
    console.error('Failed to load stats:', e)
  }
}

const loadChartData = async () => {
  loadingChart.value = true
  chartError.value = ''
  try {
    paymentChart.value = await dashboardApi.getPaymentChart()
  } catch (e) {
    chartError.value = 'Не удалось загрузить данные графика'
    console.error('Failed to load chart data:', e)
  } finally {
    loadingChart.value = false
  }
}

const loadUpcomingPayments = async () => {
  loadingPayments.value = true
  try {
    upcomingPayments.value = await dashboardApi.getUpcomingPayments()
  } catch (e) {
    console.error('Failed to load upcoming payments:', e)
  } finally {
    loadingPayments.value = false
  }
}

onMounted(() => {
  loadStats()
  loadChartData()
  loadUpcomingPayments()
})
</script>

<style scoped>
.dashboard-page {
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

/* Статистика */
.stats-section {
  margin-bottom: var(--spacing-5, 1.5rem);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--spacing-4, 1rem);
  margin: 0;
}

.stat-item {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
  padding: var(--spacing-4, 1rem);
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
  font-size: var(--font-size-4xl, 2.25rem);
  font-weight: 700;
  line-height: var(--line-height-tight, 1.2);
  color: var(--color-text, #0f172a);
}

.stat-item.stat-warning dd {
  color: var(--color-error, #dc2626);
}

/* График */
.chart-section {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
  padding: var(--spacing-4, 1rem);
  margin-bottom: var(--spacing-5, 1.5rem);
}

.chart-section h2 {
  font-size: var(--font-size-lg, 1.125rem);
  font-weight: 600;
  margin: 0 0 var(--spacing-4, 1rem) 0;
  padding-bottom: var(--spacing-3, 0.75rem);
  border-bottom: 1px solid var(--color-border, #e2e8f0);
  color: var(--color-text, #0f172a);
}

.chart-container {
  height: 350px;
  position: relative;
}

/* Платежи */
.payments-section {
  background: var(--color-surface, #ffffff);
  border: 1px solid var(--color-border, #e2e8f0);
  border-radius: var(--radius-md, 8px);
  padding: var(--spacing-4, 1rem);
}

.payments-section h2 {
  font-size: var(--font-size-lg, 1.125rem);
  font-weight: 600;
  margin: 0 0 var(--spacing-4, 1rem) 0;
  padding-bottom: var(--spacing-3, 0.75rem);
  border-bottom: 1px solid var(--color-border, #e2e8f0);
  color: var(--color-text, #0f172a);
}

.loading-state, .error-state {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: var(--spacing-6, 1.5rem);
  color: var(--color-text-secondary, #64748b);
}

.error-state {
  color: var(--color-error, #dc2626);
  text-align: center;
}

.empty-state {
  padding: var(--spacing-6, 1.5rem);
  text-align: center;
  color: var(--color-text-secondary, #64748b);
}

.empty-state p {
  margin: 0;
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

.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-1, 0.25rem) var(--spacing-2, 0.5rem);
  font-size: var(--font-size-xs, 0.75rem);
  font-weight: 500;
  border-radius: var(--radius-sm, 4px);
  border: 1px solid transparent;
  cursor: pointer;
  transition: all var(--transition-base, 0.2s);
  text-decoration: none;
}

.btn-outline-primary {
  background: transparent;
  color: var(--color-accent, #3b82f6);
  border-color: var(--color-accent, #3b82f6);
}

.btn-outline-primary:hover {
  background: var(--color-accent, #3b82f6);
  color: white;
}

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
}

.bg-warning { background: #fef3c7; color: #92400e; }
.bg-danger { background: #fee2e2; color: #991b1b; }
.bg-success { background: #dcfce7; color: #166534; }
.bg-secondary { background: #f1f5f9; color: #475569; }

@media (max-width: 768px) {
  .dashboard-page {
    padding: var(--spacing-4, 1rem) var(--spacing-3, 0.75rem);
  }

  .page-header h1 {
    font-size: var(--font-size-2xl, 1.5rem);
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .stat-item dd {
    font-size: var(--font-size-3xl, 1.875rem);
  }

  .chart-container {
    height: 250px;
  }
}
</style>