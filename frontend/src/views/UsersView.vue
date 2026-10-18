<template>
  <div class="users-page">
    <header class="page-header">
      <h1>Управление пользователями</h1>
      <button @click="showCreateModal = true" class="btn">
        Добавить пользователя
      </button>
    </header>

    <div v-if="loading" class="loading-state">
      <div class="loading-spinner"></div>
    </div>

    <div v-else-if="users.length === 0" class="empty-state">
      <p>Пользователи не найдены</p>
    </div>

    <div v-else class="table-container">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Имя пользователя</th>
            <th>ФИО</th>
            <th>Email</th>
            <th>Роль</th>
            <th>Статус</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td><strong>{{ user.username }}</strong></td>
            <td>{{ user.fullName }}</td>
            <td>{{ user.email }}</td>
            <td>
              <span :class="getRoleClass(user.role)">
                {{ getRoleLabel(user.role) }}
              </span>
            </td>
            <td>
              <span :class="user.active ? 'badge badge-success' : 'badge badge-neutral'">
                {{ user.active ? 'Активен' : 'Заблокирован' }}
              </span>
            </td>
            <td class="actions-cell">
              <button
                :class="user.active ? 'btn-sm btn-warning' : 'btn-sm btn-success'"
                @click="toggleUserActive(user)"
                :title="user.active ? 'Заблокировать' : 'Разблокировать'">
                {{ user.active ? '🔒' : '🔓' }}
              </button>
              <button @click="showChangePasswordModal(user)" class="btn-sm" title="Сменить пароль">
                🔑
              </button>
              <button @click="editUser(user)" class="btn-sm" title="Редактировать">
                ✏️
              </button>
              <button
                @click="confirmDeleteUser(user)"
                class="btn-sm btn-secondary"
                title="Удалить"
                :disabled="user.username === currentUsername">
                🗑️
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Модальное окно создания/редактирования -->
    <div v-if="showCreateModal || showEditModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <header class="modal-header">
          <h2>{{ showEditModal ? 'Редактирование пользователя' : 'Новый пользователь' }}</h2>
          <button @click="closeModal" class="btn-close">&times;</button>
        </header>
        <form @submit.prevent="submitForm" class="modal-body">
          <div class="form-group">
            <label for="username">Имя пользователя *</label>
            <input id="username" v-model="form.username" type="text" class="input" required />
          </div>

          <div class="form-group">
            <label for="fullName">ФИО *</label>
            <input id="fullName" v-model="form.fullName" type="text" class="input" :required="showCreateModal" />
          </div>

          <div class="form-group">
            <label for="email">Email *</label>
            <input id="email" v-model="form.email" type="email" class="input" :required="showCreateModal" />
          </div>

          <div class="form-group">
            <label for="password">Пароль {{ showEditModal ? '(оставьте пустым, чтобы не менять)' : '*' }}</label>
            <input id="password" v-model="form.password" type="password" class="input" :required="showCreateModal" minlength="6" />
          </div>

          <div class="form-group">
            <label for="role">Роль *</label>
            <select id="role" v-model="form.role" class="input" required>
              <option value="MANAGER">Менеджер</option>
              <option value="ADMIN">Администратор</option>
              <option value="CLIENT">Клиент</option>
            </select>
          </div>

          <div class="modal-footer">
            <button type="button" @click="closeModal" class="btn btn-secondary">Отмена</button>
            <button type="submit" class="btn" :disabled="submitting">
              {{ submitting ? 'Сохранение...' : 'Сохранить' }}
            </button>
          </div>
        </form>
      </div>
    </div>

    <!-- Модальное окно смены пароля -->
    <div v-if="showPasswordModal" class="modal-overlay" @click="showPasswordModal = false">
      <div class="modal-content modal-small" @click.stop>
        <header class="modal-header">
          <h2>Смена пароля</h2>
          <button @click="showPasswordModal = false" class="btn-close">&times;</button>
        </header>
        <div class="modal-body">
          <p class="mb-3"><strong>{{ selectedUser?.username }}</strong></p>
          <div class="form-group">
            <label for="newPassword">Новый пароль *</label>
            <input id="newPassword" v-model="newPassword" type="password" class="input" minlength="6" required />
            <small class="form-hint">Минимум 6 символов</small>
          </div>
        </div>
        <div class="modal-footer">
          <button @click="showPasswordModal = false" class="btn btn-secondary">Отмена</button>
          <button @click="submitPasswordChange" class="btn" :disabled="submittingPassword">
            {{ submittingPassword ? 'Изменение...' : 'Изменить пароль' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted } from 'vue'
import { usersApi, type User, type UserRole, type CreateUserRequest, type UpdateUserRequest } from '@/types/user'

const users = ref<User[]>([])
const loading = ref(true)
const submitting = ref(false)
const submittingPassword = ref(false)
const showCreateModal = ref(false)
const showEditModal = ref(false)
const showPasswordModal = ref(false)
const editingUserId = ref<number | null>(null)
const selectedUser = ref<User | null>(null)
const newPassword = ref('')

// Получение имени текущего пользователя из localStorage
const currentUsername = computed(() => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    try {
      const user = JSON.parse(userStr)
      return user.username
    } catch {
      return null
    }
  }
  return null
})

const form = reactive<CreateUserRequest>({
  username: '',
  password: '',
  role: 'MANAGER',
  fullName: '',
  email: ''
})

const loadUsers = async () => {
  loading.value = true
  try {
    users.value = await usersApi.getAllUsers()
  } catch (error) {
    console.error('Failed to load users:', error)
    alert('Ошибка при загрузке пользователей')
  } finally {
    loading.value = false
  }
}

const toggleUserActive = async (user: User) => {
  const action = user.active ? 'заблокировать' : 'разблокировать'
  if (!confirm(`Вы уверены, что хотите ${action} пользователя "${user.username}"?`)) return

  try {
    await usersApi.toggleActive(user.id, !user.active)
    await loadUsers()
  } catch (error: any) {
    console.error('Failed to toggle user active status:', error)
    const message = error.response?.data?.message || 'Ошибка при изменении статуса пользователя'
    alert(message)
  }
}

const editUser = (user: User) => {
  editingUserId.value = user.id
  form.username = user.username
  form.password = ''
  form.role = user.role
  form.fullName = user.fullName
  form.email = user.email
  showEditModal.value = true
}

const submitForm = async () => {
  submitting.value = true
  try {
    if (editingUserId.value) {
      const updateData: UpdateUserRequest = {
        username: form.username || undefined,
        role: form.role || undefined,
        fullName: form.fullName || undefined,
        email: form.email || undefined
      }
      if (form.password && form.password.length > 0) {
        updateData.password = form.password
      }
      await usersApi.updateUser(editingUserId.value, updateData)
    } else {
      await usersApi.createUser(form as CreateUserRequest)
    }
    closeModal()
    await loadUsers()
  } catch (error: any) {
    console.error('Failed to save user:', error)
    const message = error.response?.data?.message || 'Ошибка при сохранении пользователя'
    alert(message)
  } finally {
    submitting.value = false
  }
}

const showChangePasswordModal = (user: User) => {
  selectedUser.value = user
  newPassword.value = ''
  showPasswordModal.value = true
}

const submitPasswordChange = async () => {
  if (!selectedUser.value || newPassword.value.length < 6) {
    alert('Пароль должен быть не менее 6 символов')
    return
  }

  submittingPassword.value = true
  try {
    await usersApi.changePassword(selectedUser.value.id, newPassword.value)
    showPasswordModal.value = false
    alert('Пароль успешно изменён')
  } catch (error: any) {
    console.error('Failed to change password:', error)
    const message = error.response?.data?.message || 'Ошибка при смене пароля'
    alert(message)
  } finally {
    submittingPassword.value = false
  }
}

const confirmDeleteUser = async (user: User) => {
  if (!confirm(`Удалить пользователя "${user.username}"?`)) return

  try {
    await usersApi.deleteUser(user.id)
    await loadUsers()
  } catch (error: any) {
    console.error('Failed to delete user:', error)
    const message = error.response?.data?.message || 'Ошибка при удалении пользователя'
    alert(message)
  }
}

const closeModal = () => {
  showCreateModal.value = false
  showEditModal.value = false
  editingUserId.value = null
  form.username = ''
  form.password = ''
  form.role = 'MANAGER'
  form.fullName = ''
  form.email = ''
}

const getRoleClass = (role: string) => {
  if (role === 'ADMIN') return 'badge badge-error'
  if (role === 'CLIENT') return 'badge badge-info'
  return 'badge badge-neutral'
}

const getRoleLabel = (role: string) => {
  const labels: Record<string, string> = {
    'ADMIN': 'Администратор',
    'MANAGER': 'Менеджер',
    'CLIENT': 'Клиент'
  }
  return labels[role] || role
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.users-page {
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
}

.loading-state,
.empty-state {
  padding: var(--spacing-6);
  text-align: center;
  color: var(--color-text-secondary);
}

.table-container {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  overflow-x: auto;
}

.table {
  width: 100%;
  border-collapse: collapse;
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
  font-size: var(--font-size-xs);
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.actions-cell {
  display: flex;
  gap: var(--spacing-1);
  justify-content: flex-end;
}

.btn {
  padding: var(--spacing-2) var(--spacing-4);
  background: var(--color-accent);
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: var(--font-size-sm);
  font-weight: 500;
  transition: background var(--transition-base);
}

.btn:hover:not(:disabled) {
  background: var(--color-accent-hover);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-secondary {
  background: var(--color-background);
  color: var(--color-text);
}

.btn-secondary:hover {
  background: var(--color-border);
}

.badge {
  display: inline-block;
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: 4px;
  font-size: var(--font-size-xs);
  font-weight: 500;
}

.badge-error {
  background: #fee2e2;
  color: #dc2626;
}

.badge-success {
  background: #dcfce7;
  color: #16a34a;
}

.badge-neutral {
  background: var(--color-background);
  color: var(--color-text-secondary);
}

.badge-info {
  background: #dbeafe;
  color: #2563eb;
}

.btn-sm {
  padding: var(--spacing-1) var(--spacing-2);
  font-size: var(--font-size-sm);
  background: var(--color-accent);
  color: white;
  border: none;
  cursor: pointer;
  transition: background var(--transition-base);
  border-radius: 4px;
}

.btn-sm:hover:not(:disabled) {
  background: var(--color-accent-hover);
}

.btn-sm:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-sm.btn-warning {
  background: var(--color-warning);
}

.btn-sm.btn-warning:hover {
  background: #c2410c;
}

.btn-sm.btn-success {
  background: var(--color-success);
}

.btn-sm.btn-success:hover {
  background: #15803d;
}

.btn-sm.btn-secondary {
  background: #93c5fd;
}

.btn-sm.btn-secondary:hover:not(:disabled) {
  background: #60a5fa;
}

.modal-small {
  max-width: 400px;
}

.mb-3 {
  margin-bottom: var(--spacing-3);
}

.form-hint {
  display: block;
  margin-top: var(--spacing-1);
  font-size: var(--font-size-xs);
  color: var(--color-text-muted);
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
  padding: var(--spacing-5);
  border-bottom: 1px solid var(--color-border);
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

.form-group {
  margin-bottom: var(--spacing-4);
}

.form-group label {
  display: block;
  margin-bottom: var(--spacing-2);
  font-weight: 500;
  color: var(--color-text);
}

.input {
  width: 100%;
  padding: var(--spacing-2) var(--spacing-3);
  border: 1px solid var(--color-border);
  border-radius: 6px;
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
}

@media (max-width: 768px) {
  .users-page {
    padding: var(--spacing-4) var(--spacing-3);
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-3);
  }

  .table {
    font-size: var(--font-size-sm);
  }

  .actions-cell {
    flex-wrap: wrap;
  }
}
</style>