import { render, screen } from '@testing-library/vue'
import { describe, expect, it } from 'vitest'
import StatCard from '../shared/components/StatCard.vue'

describe('StatCard', () => {
  it('renders label and value', () => {
    render(StatCard, {
      props: {
        label: 'Active employees',
        value: 42,
        icon: 'pi pi-users'
      }
    })

    expect(screen.getByText('Active employees')).toBeTruthy()
    expect(screen.getByText('42')).toBeTruthy()
  })
})
