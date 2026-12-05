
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

export interface ProfileClientResponse {
  id: number
  fullName: string
  email: string
  phoneNumber: string
  clientType: 'INDIVIDUAL' | 'LEGAL_ENTITY'
  inn: string
  passportSeries?: string
  passportNumber?: string
  passportIssuedBy?: string
  passportIssueDate?: string
  passportDepartmentCode?: string
  registrationAddress?: string
  birthDate?: string
  companyName?: string
  kpp?: string
  ogrn?: string
  legalAddress?: string
  actualAddress?: string
  contactPersonPosition?: string
  bankAccount?: string
  bik?: string
  bankName?: string
  createdDate: string
  updatedDate?: string
}
