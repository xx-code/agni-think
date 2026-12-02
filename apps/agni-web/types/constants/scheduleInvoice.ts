export enum ScheduleInvoiceType {
    Standard = "Standard",
    Freeze = "Freeze",
    Saving = "Saving"
}

export const SCHEDULE_INVOICE_TYPE_CONFIG: Record<ScheduleInvoiceType, string> = {
    [ScheduleInvoiceType.Standard]: 'Fix/Variable',
    [ScheduleInvoiceType.Saving]: 'Contribution',
    [ScheduleInvoiceType.Freeze]: 'Freeze',
}

export const getLabelScheduleInvoiceType = (type: string): string => {
    if (!type) return 'Non spécifié'
    return SCHEDULE_INVOICE_TYPE_CONFIG[type as ScheduleInvoiceType] ?? 'Non spécifié'
} 