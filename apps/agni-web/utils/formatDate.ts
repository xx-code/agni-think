import { CalendarDate, getLocalTimeZone } from "@internationalized/date"

export function formatDate(date: Date, withTime: boolean = false): string {
    let formatOpt:  Intl.DateTimeFormatOptions = {
        day: 'numeric',
        month: 'short',
        year: 'numeric', 
        timeZone: getLocalTimeZone()
    }

    if (withTime)
        formatOpt = {
            ...formatOpt, 
            hour: '2-digit',
            minute: '2-digit',
        }

    return date.toLocaleString('fr-Fr', formatOpt)
}

export function getDaysRemaining(dueDate: Date | string): number {
  const date = typeof dueDate === 'string' ? new Date(dueDate) : dueDate
  const today = new Date()
  const diffTime = date.getTime() - today.getTime()
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24))
}

export function dateToCalendarDate(date: Date): CalendarDate {
    return new CalendarDate(date.getFullYear(), date.getMonth() + 1, date.getDate())
}