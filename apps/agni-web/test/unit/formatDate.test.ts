import { describe, it, expect, vi, afterEach } from 'vitest'
import { dateToCalendarDate, formatDate, getDaysRemaining } from '~/utils/formatDate'

describe('formatDate', () => {
  it('formats a date with French locale', () => {
    const date = new Date(2024, 2, 15, 12, 0, 0)
    const result = formatDate(date)
    expect(result).toContain('mar')
    expect(result).toContain('2024')
  })

  it('formats different months', () => {
    const jan = formatDate(new Date(2024, 0, 1))
    expect(jan).toContain('janv')

    const dec = formatDate(new Date(2024, 11, 25))
    expect(dec).toContain('déc')
  })

  it('includes time when requested', () => {
    const result = formatDate(new Date(2024, 2, 15, 14, 30), true)

    expect(result).toContain('2024')
    expect(result).toMatch(/14\s?[:h]\s?30/)
  })

  it('converts a Date to CalendarDate', () => {
    const result = dateToCalendarDate(new Date(2024, 2, 15))

    expect(result.year).toBe(2024)
    expect(result.month).toBe(3)
    expect(result.day).toBe(15)
  })
})

describe('getDaysRemaining', () => {
  afterEach(() => {
    vi.useRealTimers()
  })

  it('returns positive days for future date', () => {
    vi.useFakeTimers()
    vi.setSystemTime(new Date(2024, 5, 1))

    const future = new Date(2024, 5, 11)
    expect(getDaysRemaining(future)).toBe(10)
  })

  it('returns 0 for same day', () => {
    vi.useFakeTimers()
    vi.setSystemTime(new Date(2024, 5, 1))

    const sameDay = new Date(2024, 5, 1)
    expect(getDaysRemaining(sameDay)).toBe(0)
  })

  it('returns negative days for past date', () => {
    vi.useFakeTimers()
    vi.setSystemTime(new Date(2024, 5, 11))

    const past = new Date(2024, 5, 1)
    expect(getDaysRemaining(past)).toBe(-10)
  })

  it('accepts date strings', () => {
    vi.useFakeTimers()
    vi.setSystemTime(new Date(2024, 5, 1))

    expect(getDaysRemaining('2024-06-06T00:00:00')).toBe(5)
  })
})
