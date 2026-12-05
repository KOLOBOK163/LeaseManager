import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import StatusBadge from './StatusBadge.vue'

describe('StatusBadge', () => {
  it('рендерит лейбл и вариант бейджа', () => {
    const wrapper = mount(StatusBadge, {
      props: { kind: 'contract', value: 'ACTIVE' }
    })
    expect(wrapper.text()).toBe('Активен')
    expect(wrapper.classes()).toContain('status-badge--success')
  })

  it('рендерит неизвестный статус как neutral с исходным значением', () => {
    const wrapper = mount(StatusBadge, {
      props: { kind: 'contract', value: 'MYSTERY' }
    })
    expect(wrapper.text()).toBe('MYSTERY')
    expect(wrapper.classes()).toContain('status-badge--neutral')
  })

  it('показывает прочерк для пустого значения', () => {
    const wrapper = mount(StatusBadge, {
      props: { kind: 'contract', value: null }
    })
    expect(wrapper.text()).toBe('—')
  })
})