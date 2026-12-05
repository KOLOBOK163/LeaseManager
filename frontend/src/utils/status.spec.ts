import { describe, it, expect } from 'vitest'
import { statusLabel, statusBadgeVariant } from './status'

describe('statusLabel', () => {
  it('возвращает русский лейбл для известного статуса', () => {
    expect(statusLabel('contract', 'ACTIVE')).toBe('Активен')
    expect(statusLabel('equipment', 'LEASED')).toBe('В лизинге')
    expect(statusLabel('schedule', 'OVERDUE')).toBe('Просрочен')
  })

  it('возвращает само значение для неизвестного статуса', () => {
    expect(statusLabel('contract', 'SOMETHING_NEW')).toBe('SOMETHING_NEW')
  })

  it('возвращает прочерк для пустых значений', () => {
    expect(statusLabel('contract', null)).toBe('—')
    expect(statusLabel('contract', undefined)).toBe('—')
    expect(statusLabel('contract', '')).toBe('—')
  })
})

describe('statusBadgeVariant', () => {
  it('возвращает вариант бейджа для известного статуса', () => {
    expect(statusBadgeVariant('contract', 'ACTIVE')).toBe('success')
    expect(statusBadgeVariant('contract', 'CANCELLED')).toBe('danger')
    expect(statusBadgeVariant('equipment', 'AVAILABLE')).toBe('success')
  })

  it('возвращает neutral по умолчанию', () => {
    expect(statusBadgeVariant('contract', 'UNKNOWN')).toBe('neutral')
    expect(statusBadgeVariant('contract', null)).toBe('neutral')
  })
})