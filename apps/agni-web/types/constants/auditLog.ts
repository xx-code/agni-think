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
    [AuditLogType.Archive]: 'text-amber-700 bg-amber-100',
    [AuditLogType.Create]: 'text-emerald-700 bg-emerald-100',
    [AuditLogType.Delete]: 'text-red-700 bg-red-100',
    [AuditLogType.Update]: 'text-blue-700 bg-blue-100'
}

export const getLabelAuditLogType = (type?: string): string => {
    if (!type) return 'Non spécifié'
    return AUDIT_LOG_TYPE_LABEL[type as AuditLogType] ?? 'Non spécifié'
}

export const getClassTagAuditLogType = (type?: string): string => {
    if (!type) return 'text-gray-500 bg-gray-100'
    return AUDIT_LOG_TYPE_CLASS_TAG[type as AuditLogType] ?? 'text-gray-500 bg-gray-100'
}