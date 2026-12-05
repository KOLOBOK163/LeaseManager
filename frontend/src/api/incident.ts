import axios from './axios';
import type { Incident, CreateIncidentRequest, UpdateIncidentRequest } from '@/types/incident';

export const incidentApi = {

  createIncident(data: CreateIncidentRequest) {
    return axios.post<Incident>('/incidents', data);
  },

  getIncidentById(id: number) {
    return axios.get<Incident>(`/incidents/${id}`);
  },

  getAllIncidents() {
    return axios.get<Incident[]>('/incidents');
  },

  getIncidentsByEquipment(equipmentId: number) {
    return axios.get<Incident[]>(`/incidents/equipment/${equipmentId}`);
  },

  getIncidentsByContract(contractId: number) {
    return axios.get<Incident[]>(`/incidents/contract/${contractId}`);
  },

  getActiveIncidents() {
    return axios.get<Incident[]>('/incidents/active');
  },

  getIncidentsRequiringCompensation() {
    return axios.get<Incident[]>('/incidents/requiring-compensation');
  },

  updateIncident(id: number, data: UpdateIncidentRequest) {
    return axios.put<Incident>(`/incidents/${id}`, data);
  },

  calculateCompensation(id: number) {
    return axios.get<number>(`/incidents/${id}/calculate-compensation`);
  },

  deleteIncident(id: number) {
    return axios.delete(`/incidents/${id}`);
  }
};
