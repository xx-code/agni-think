import type { AuditLogResponse } from "../api/audit-log";

export interface AuditLog extends Omit<AuditLogResponse, 'performAt'>  {
    performAt: Date
}