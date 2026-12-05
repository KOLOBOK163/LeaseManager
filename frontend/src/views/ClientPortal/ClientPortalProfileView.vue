<template>
  <div class="portal">
    <header class="portal-header">
      <div class="header-content">
        <div class="header-title">
          <h1>Мой профиль</h1>
          <p class="subtitle">Управление личными данными и реквизитами</p>
        </div>
      </div>
    </header>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
      <p>Загрузка данных профиля</p>
    </div>

    <div v-else-if="error" class="error-state">
      <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <p class="error-message">{{ error }}</p>
      <button class="btn-retry" @click="loadProfile">Повторить</button>
    </div>

    <main v-else-if="profile" class="profile-content">

      <section class="profile-section">
        <h2 class="section-title">Основная информация</h2>
        <dl class="info-grid">
          <div class="info-item">
            <dt>Тип клиента</dt>
            <dd class="badge" :class="profile.clientType === 'INDIVIDUAL' ? 'badge-info' : 'badge-success'">
              {{ profile.clientType === 'INDIVIDUAL' ? 'Физическое лицо' : 'Юридическое лицо / ИП' }}
            </dd>
          </div>
          <div class="info-item">
            <dt>ФИО / Наименование</dt>
            <dd class="highlight">{{ profile.fullName || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>Email</dt>
            <dd>{{ profile.email || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>Телефон</dt>
            <dd>{{ profile.phoneNumber || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>ИНН</dt>
            <dd>{{ profile.inn || '—' }}</dd>
          </div>
        </dl>
      </section>

      <section v-if="profile.clientType === 'INDIVIDUAL'" class="profile-section">
        <h2 class="section-title">Паспортные данные</h2>
        <dl class="info-grid">
          <div class="info-item">
            <dt>Серия и номер</dt>
            <dd>{{ profile.passportSeries && profile.passportNumber ? `${profile.passportSeries} ${profile.passportNumber}` : '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>Дата выдачи</dt>
            <dd>{{ formatDate(profile.passportIssueDate) }}</dd>
          </div>
          <div class="info-item full-width">
            <dt>Кем выдан</dt>
            <dd>{{ profile.passportIssuedBy || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>Код подразделения</dt>
            <dd>{{ profile.passportDepartmentCode || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>Дата рождения</dt>
            <dd>{{ formatDate(profile.birthDate) }}</dd>
          </div>
          <div class="info-item full-width">
            <dt>Адрес регистрации</dt>
            <dd>{{ profile.registrationAddress || '—' }}</dd>
          </div>
        </dl>
      </section>

      <section v-else class="profile-section">
        <h2 class="section-title">Реквизиты организации</h2>
        <dl class="info-grid">
          <div class="info-item">
            <dt>КПП</dt>
            <dd>{{ profile.kpp || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>ОГРН / ОГРНИП</dt>
            <dd>{{ profile.ogrn || '—' }}</dd>
          </div>
          <div class="info-item full-width">
            <dt>Юридический адрес</dt>
            <dd>{{ profile.legalAddress || '—' }}</dd>
          </div>
          <div class="info-item full-width">
            <dt>Фактический адрес</dt>
            <dd>{{ profile.actualAddress || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>Должность контактного лица</dt>
            <dd>{{ profile.contactPersonPosition || '—' }}</dd>
          </div>
        </dl>
      </section>

      <section v-if="profile?.bankAccount || profile?.bik || profile?.bankName" class="profile-section">
        <h2 class="section-title">Банковские реквизиты</h2>
        <dl class="info-grid">
          <div class="info-item full-width">
            <dt>Расчётный счёт</dt>
            <dd class="mono">{{ profile?.bankAccount || '—' }}</dd>
          </div>
          <div class="info-item">
            <dt>БИК</dt>
            <dd class="mono">{{ profile?.bik || '—' }}</dd>
          </div>
          <div class="info-item full-width">
            <dt>Наименование банка</dt>
            <dd>{{ profile?.bankName || '—' }}</dd>
          </div>
        </dl>
      </section>

    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { clientPortalApi } from '@/api/clientPortal'
import type { ProfileClientResponse } from '@/types/clientPortal'

const profile = ref<ProfileClientResponse | null>(null)
const loading = ref(false)
const error = ref<string | null>(null)

async function loadProfile() {
  loading.value = true
  error.value = null

  try {
    profile.value = await clientPortalApi.getMyProfile()
  } catch (err: any) {
    console.error('Ошибка загрузки профиля:', err)
    error.value = 'Не удалось загрузить данные профиля. Попробуйте позже.'
  } finally {
    loading.value = false
  }
}

function formatDate(dateString?: string) {
  if (!dateString) return '—'
  return new Date(dateString).toLocaleDateString('ru-RU', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>

.portal {
  --color-text: #0a0a0a;
  --color-text-secondary: #525252;
  --color-border: #e5e5e5;
  --color-surface: #ffffff;
  --color-accent: #2563eb;
  --color-accent-hover: #1d4ed8;
  --spacing-unit: 8px;

  font-family: 'Inter', system-ui, sans-serif;
  max-width: 1000px;
  margin: 0 auto;
  padding: calc(var(--spacing-unit) * 4);
  color: var(--color-text);
}

.portal-header {
  margin-bottom: calc(var(--spacing-unit) * 6);
  padding-bottom: calc(var(--spacing-unit) * 4);
  border-bottom: 1px solid var(--color-border);
}

.header-title h1 {
  font-size: 2rem;
  font-weight: 700;
  letter-spacing: -0.03em;
  margin: 0 0 calc(var(--spacing-unit) * 1) 0;
  line-height: 1.2;
}

.subtitle {
  font-size: 1rem;
  color: var(--color-text-secondary);
  margin: 0;
}

.loading-state, .error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  gap: calc(var(--spacing-unit) * 3);
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-accent);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-state svg {
  color: #dc2626;
}

.error-message {
  font-size: 0.9375rem;
  color: var(--color-text-secondary);
  margin: 0;
  text-align: center;
  max-width: 400px;
}

.btn-retry {
  margin-top: calc(var(--spacing-unit) * 2);
  padding: calc(var(--spacing-unit) * 1.5) calc(var(--spacing-unit) * 3);
  background: var(--color-accent);
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.btn-retry:hover {
  background: var(--color-accent-hover);
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: calc(var(--spacing-unit) * 3);
}

.profile-section {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 12px;
  padding: calc(var(--spacing-unit) * 3);
}

.section-title {
  font-size: 1.125rem;
  font-weight: 600;
  margin: 0 0 calc(var(--spacing-unit) * 3) 0;
  padding-bottom: calc(var(--spacing-unit) * 2);
  border-bottom: 1px solid var(--color-border);
  color: var(--color-text);
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: calc(var(--spacing-unit) * 3) calc(var(--spacing-unit) * 4);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: calc(var(--spacing-unit) * 0.5);
}

.info-item.full-width {
  grid-column: 1 / -1;
}

.info-item dt {
  font-size: 0.75rem;
  font-weight: 500;
  color: var(--color-text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin: 0;
}

.info-item dd {
  font-size: 0.9375rem;
  font-weight: 500;
  color: var(--color-text);
  margin: 0;
  word-break: break-word;
}

.info-item dd.highlight {
  font-size: 1.125rem;
  font-weight: 600;
  color: var(--color-accent);
}

.info-item dd.mono {
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Fira Mono', 'Droid Sans Mono', 'Source Code Pro', monospace;
  font-size: 0.875rem;
  letter-spacing: 0.05em;
}

.badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 0.75rem;
  font-weight: 600;
  width: fit-content;
}

.badge-info {
  background: #e0f2fe;
  color: #0369a1;
}

.badge-success {
  background: #dcfce7;
  color: #15803d;
}

@media (max-width: 768px) {
  .portal {
    padding: calc(var(--spacing-unit) * 3);
  }

  .header-title h1 {
    font-size: 1.5rem;
  }

  .info-grid {
    grid-template-columns: 1fr;
    gap: calc(var(--spacing-unit) * 3);
  }

  .profile-section {
    padding: calc(var(--spacing-unit) * 2.5);
  }
}
</style>