import type { QueryFilterRequest } from ".";
import type { AuditLogType } from "../../shared/constants/auditLog";

export type AuditLogResponse = {
    id: string;
    module: string;
    description: string;
    userId: string;
    action: string;
    success: boolean;
    performAt: string;
}

export type AuditLogQueryFilter = QueryFilterRequest & {
    actionType?: AuditLogType
}