import axios from 'axios'
import type { ClientEquipmentResponse } from '@/types/clientPortal'

const API_BASE_URL = 'http://localhost:8080/api/client-portal'

// Создаем экземпляр axios с настройками
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
})

// Добавляем interceptor для добавления токена
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// API методы для клиентского портала
export const clientPortalApi = {
  // Получить всё моё оборудование
  getMyEquipment(): Promise<ClientEquipmentResponse[]> {
    return apiClient.get('/equipment').then((res) => res.data)
  },

  // Получить конкретное оборудование по ID
  getMyEquipmentById(equipmentId: number): Promise<ClientEquipmentResponse> {
    return apiClient.get(`/equipment/${equipmentId}`).then((res) => res.data)
  }
}
