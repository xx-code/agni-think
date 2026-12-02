export type GetScheduleInvoiceResponse = {
    id: string
    name: string
    accountId: string
    categoryId: string
    tagIds: string[]
    type: string
    invoiceType: string
    amount: number
    pause: boolean
    dueDate: string
    editable: boolean
    repeater?: {
        period: string
        interval: number
    }
    endDate?: string,
    freezeEndDate?: string
    freezeRepeater?: {
        period: string
        interval: number
    }
}

export type CreateScheduleInvoiceRequest = {
    name: string
    accountId: string
    amount: number
    categoryId?: string
    description: string 
    tagIds: string[]
    invoiceType?: string
    type: string
    schedule: {
        repeater?: {
            period: string
            interval: number
        }
        dueDate: string
    } 
    endDate?: string
    freezeSchedule?: {
        repeater?: {
            period: string
            interval: number
        }
        dueDate: string
    }
}

export type UpdateScheduleInvoiceRequest = {
    name?: string
    accountId?: string
    amount?: number
    categoryId?: string
    tagIds?: string[]
    type?: string
    invoiceType?: string
    isPause?: boolean
    schedule?: {
        repeater?: {
            period: string
            interval: number
        }
        dueDate: string
    }
    endDate?: string
    freezeSchedule?: {
        repeater?: {
            period: string
            interval: number
        }
        dueDate: string
    }
}

export type ScheduleInvoiceQueryFilter = QueryFilterRequest & {
    types: string[] 
}