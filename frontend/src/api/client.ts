import api from './axios'
import type { Client, CreateClientRequest, UpdateClientRequest } from '@/types/client'

export const clientApi = {
  async getClients(search?: string): Promise<Client[]> {
    const params = search ? { search } : {}
    const response = await api.get<Client[]>('/clients', { params })
    return response.data
  },

  async getClientById(id: number): Promise<Client> {
    const response = await api.get<Client>(`/clients/${id}`)
    return response.data
  },

  async createClient(request: CreateClientRequest): Promise<Client> {
    const response = await api.post<Client>('/clients', request)
    return response.data
  },

  async updateClient(id: number, request: UpdateClientRequest): Promise<Client> {
    const response = await api.put<Client>(`/clients/${id}`, request)
    return response.data
  },

  async deleteClient(id: number): Promise<void> {
    await api.delete(`/clients/${id}`)
  }
}