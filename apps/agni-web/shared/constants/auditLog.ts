export enum AuditLogType {
    Update = "Update",
    Create = "Create",
    Delete = "Delete",
    Archive = "Archive"
}

export const AUDIT_LOG_TYPE_LABEL: Record<AuditLogType, string> = { 
    [AuditLogType.Archive]: 'Archivage',
    [AuditLogType.Create]: 'Création',
    [AuditLogType.Delete]: 'Suppression',
    [AuditLogType.Update]: 'Mise à jour'
}

export const AUDIT_LOG_TYPE_CLASS_TAG: Record<AuditLogType, string> = { 
    [AuditLogType.Archive]: 'text-warning bg-warning/10',
    [AuditLogType.Create]: 'text-success bg-success/10',
    [AuditLogType.Delete]: 'text-error bg-error/10',
    [AuditLogType.Update]: 'text-info bg-info/10'
}

export const getLabelAuditLogType = (type?: string): string => {
    if (!type) return 'Non spécifié'
    return AUDIT_LOG_TYPE_LABEL[type as AuditLogType] ?? 'Non spécifié'
}

export const getClassTagAuditLogType = (type?: string): string => {
    if (!type) return 'text-muted bg-elevated'
    return AUDIT_LOG_TYPE_CLASS_TAG[type as AuditLogType] ?? 'text-muted bg-elevated'
}