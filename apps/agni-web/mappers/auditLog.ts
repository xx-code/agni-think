import type { ListResponse } from "~/types/api";
import type { AuditLogResponse } from "~/types/api/audit-log";
import type { AuditLog } from "~/types/ui/audit-log";

export function toAuditLog(data: AuditLogResponse): AuditLog {
    return {...data, performAt: new Date(data.performAt)}
}

export function toListAuditLog(data: ListResponse<AuditLogResponse>): ListResponse<AuditLog> {
    return {
        items: data.items.map(i => toAuditLog(i)),
        total: data.total
    }
}