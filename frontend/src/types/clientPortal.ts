// Типы для клиентского портала

export interface ClientEquipmentResponse {
  id: number
  name: string
  categoryId: number
  categoryName: string
  model: string | null
  manufacturer: string | null
  serialNumber: string | null
  yearOfManufacture: number | null
  description: string | null
}
