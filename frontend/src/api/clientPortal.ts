import axios from 'axios'
import type { ClientEquipmentResponse } from '@/types/clientPortal'
import type { ProfileClientResponse } from '@/types/clientPortal'

const API_BASE_URL = `${import.meta.env.VITE_API_BASE_URL ?? '/api'}/client-portal`

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
})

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

export const clientPortalApi = {
  getMyEquipment(): Promise<ClientEquipmentResponse[]> {
    return apiClient.get('/equipment').then((res) => res.data)
  },

  getMyEquipmentById(equipmentId: number): Promise<ClientEquipmentResponse> {
    return apiClient.get(`/equipment/${equipmentId}`).then((res) => res.data)
  },

  getMyProfile(): Promise<ProfileClientResponse> {
    return apiClient.get('/profile').then((res) => res.data)
  }
}
