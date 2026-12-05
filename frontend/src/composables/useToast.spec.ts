import { describe, it, expect, beforeEach } from 'vitest'
import { useToast } from './useToast'

describe('useToast', () => {
  beforeEach(() => {

    const { dismiss, toasts } = useToast()
    toasts.value.forEach(t => dismiss(t.id))
  })

  it('добавляет тост нужного типа и текста', () => {
    const { success, toasts } = useToast()
    const id = success('Готово', 0)
    expect(toasts.value).toHaveLength(1)
    expect(toasts.value[0]).toMatchObject({ id, type: 'success', message: 'Готово' })
  })

  it('убирает тост по id', () => {
    const { error, dismiss, toasts } = useToast()
    const id = error('Ошибка', 0)
    dismiss(id)
    expect(toasts.value).toHaveLength(0)
  })

  it('несколько тостов копят стек', () => {
    const { info, warning, toasts } = useToast()
    info('один', 0)
    warning('два', 0)
    expect(toasts.value).toHaveLength(2)
  })
})