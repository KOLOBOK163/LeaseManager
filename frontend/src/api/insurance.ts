import axios from './axios';
import type { Insurance, InsuranceRequest } from '@/types/insurance';
import type { Contract } from '@/types/contract';

export const insuranceApi = {

  addInsurance(contractId: number, data: InsuranceRequest) {
    return axios.post<Contract>(`/api/insurance/contract/${contractId}`, data);
  },

  updateInsurance(contractId: number, data: InsuranceRequest) {
    return axios.put<Contract>(`/api/insurance/contract/${contractId}`, data);
  },

  getInsurance(contractId: number) {
    return axios.get<Insurance>(`/api/insurance/contract/${contractId}`);
  },

  calculatePremium(equipmentId: number) {
    return axios.get<number>(`/api/insurance/calculate-premium/equipment/${equipmentId}`);
  },

  calculateMonthlyPremium(annualPremium: number) {
    return axios.get<number>(`/api/insurance/calculate-monthly-premium`, {
      params: { annualPremium }
    });
  },

  getExpiringInsurance(daysAhead: number = 30) {
    return axios.get<Contract[]>(`/api/insurance/expiring`, {
      params: { daysAhead }
    });
  },

  getExpiredInsurance() {
    return axios.get<Contract[]>(`/api/insurance/expired`);
  }
};
