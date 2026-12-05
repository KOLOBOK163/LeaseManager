
type Maps = Record<string, Record<string, string>>

const LABELS: Maps = {
  contract: {
    DRAFT: 'Черновик',
    ACTIVE: 'Активен',
    SUSPENDED: 'Приостановлен',
    CLOSED: 'Закрыт',
    CANCELLED: 'Отменен'
  },
  equipment: {
    AVAILABLE: 'Доступно',
    LEASED: 'В лизинге',
    MAINTENANCE: 'На обслуживании',
    SOLD: 'Продано',
    WRITE_OFF: 'Списано'
  },
  schedule: {
    PENDING: 'Ожидает',
    PAID: 'Оплачен',
    OVERDUE: 'Просрочен',
    PARTIAL: 'Частично',
    CANCELLED: 'Отменен'
  },
  incident: {
    REPORTED: 'Зарегистрирован',
    UNDER_INVESTIGATION: 'Расследуется',
    IN_REPAIR: 'В ремонте',
    RESOLVED: 'Решён',
    CLOSED: 'Закрыт',
    CANCELLED: 'Отменён'
  },
  incidentType: {
    BREAKDOWN: 'Поломка',
    DAMAGE: 'Повреждение',
    THEFT: 'Кража',
    FORCE_MAJEURE: 'Форс-мажор',
    LOSS: 'Утрата'
  },
  responsible: {
    LESSOR: 'Лизингодатель',
    LESSEE: 'Лизингополучатель',
    INSURANCE: 'Страховая',
    FORCE_MAJEURE: 'Форс-мажор',
    UNDER_INVESTIGATION: 'Расследуется'
  },
  equipmentType: {
    REFRIGERATOR: 'Холодильник',
    FREEZER: 'Морозильник',
    SHOWCASE: 'Витрина',
    CASH_REGISTER: 'Кассовый аппарат',
    SCALE: 'Весы',
    SHELVING: 'Стеллажи',
    COOLER: 'Охладитель',
    HEAT_DISPLAY: 'Тепловая витрина',
    SLICER: 'Слайсер',
    PACKAGING_MACHINE: 'Упаковочная машина',
    TERMINAL: 'Платёжный терминал',
    SCANNER: 'Сканер',
    OTHER: 'Другое'
  },
  insuranceType: {
    FULL: 'Полное',
    PARTIAL: 'Частичное',
    THEFT_ONLY: 'Только от кражи',
    DAMAGE_ONLY: 'Только от повреждений'
  },
  clientType: {
    INDIVIDUAL: 'Физлицо',
    LEGAL: 'Юрлицо'
  },
  auditAction: {
    CREATE: 'Создание',
    UPDATE: 'Обновление',
    DELETE: 'Удаление',
    LOGIN: 'Вход',
    LOGOUT: 'Выход',
    STATUS_CHANGE: 'Смена статуса',
    APPROVE: 'Одобрение',
    REJECT: 'Отклонение',
    EXPORT: 'Экспорт',
    VIEW: 'Просмотр'
  }
}

const BADGE_VARIANTS: Maps = {
  contract: {
    DRAFT: 'neutral',
    ACTIVE: 'success',
    SUSPENDED: 'warning',
    CLOSED: 'neutral',
    CANCELLED: 'danger'
  },
  equipment: {
    AVAILABLE: 'success',
    LEASED: 'primary',
    MAINTENANCE: 'warning',
    SOLD: 'info',
    WRITE_OFF: 'neutral'
  },
  schedule: {
    PENDING: 'neutral',
    PAID: 'success',
    OVERDUE: 'danger',
    PARTIAL: 'warning',
    CANCELLED: 'neutral'
  },
  incident: {
    REPORTED: 'info',
    UNDER_INVESTIGATION: 'warning',
    IN_REPAIR: 'primary',
    RESOLVED: 'success',
    CLOSED: 'neutral',
    CANCELLED: 'danger'
  },
  clientType: {
    INDIVIDUAL: 'info',
    LEGAL: 'primary'
  }
}

export type StatusKind = keyof typeof LABELS
export type BadgeKind = keyof typeof BADGE_VARIANTS

export function statusLabel(kind: StatusKind, value?: string | null): string {
  if (!value) return '—'
  return LABELS[kind]?.[value] ?? value
}

export function statusBadgeVariant(kind: keyof typeof BADGE_VARIANTS, value?: string | null): string {
  if (!value) return 'neutral'
  return BADGE_VARIANTS[kind]?.[value] ?? 'neutral'
}