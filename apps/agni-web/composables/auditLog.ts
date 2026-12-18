import { refDebounced } from '@vueuse/core'
import type { TableColumn } from '@nuxt/ui'
import { toListAuditLog } from '~/mappers/auditLog'
import { API_ROUTES } from '~/shared/routes'
import type { ListResponse } from '~/types/api'
import type { AuditLogQueryFilter, AuditLogResponse } from '~/types/api/audit-log'
import { getClassTagAuditLogType, getLabelAuditLogType } from '~/types/constants/auditLog'
import type { AuditLog } from '~/types/ui/audit-log'

const UBadge = resolveComponent('UBadge')

export function useAuditLogTable() {
    const columns: TableColumn<AuditLog>[] = [
        {
            accessorKey: 'performAt',
            header: 'Date',
            cell: ({ row }) => formatDate(row.original.performAt, true)
        },
        {
            accessorKey: 'action',
            header: 'Action',
            cell: ({ row }) => h(UBadge, {
                label: getLabelAuditLogType(row.original.action),
                variant: 'subtle',
                color: 'neutral',
                class: getClassTagAuditLogType(row.original.action)
            })
        },
        { accessorKey: 'module', header: 'Module' },
        {
            accessorKey: 'description',
            header: 'Description',
            cell: ({ row }) => h('p', { class: 'max-w-md truncate', title: row.original.description }, row.original.description)
        },
        {
            accessorKey: 'success',
            header: 'Statut',
            cell: ({ row }) => h('span', {
                class: row.original.success ? 'text-success' : 'text-danger'
            }, row.original.success ? 'Succès' : 'Échec')
        }
    ]

    // --- UI state ---
    const pagination = reactive({ page: 1, pageSize: 10, total: 0 })
    const search = ref('')
    const actionFilter = ref<string>('ALL')

    // Debounce for search
    const debouncedSearch = refDebounced(search, 300)

    // Paramètres de requête dérivés
    const query = computed<AuditLogQueryFilter>(() => {
        return {
            offset: (pagination.page - 1) * pagination.pageSize,
            limit: pagination.pageSize,
            search: debouncedSearch.value.trim() || undefined,
            queryAll: false,
            actionType: actionFilter.value === 'ALL' ? undefined : actionFilter.value
        } as AuditLogQueryFilter
    })

    // --- Fetch ---
    const { data: result, status, refresh } = useAsyncData(
        'audit-logs',
        () => ApiLinkBuilder
            .route<ListResponse<AuditLogResponse>>(API_ROUTES.AUDIT_LOGS.GET_ALL_AUDIT_LOGS)
            .query(query.value)
            .mapper(toListAuditLog)
            .execute(),
        {
            watch: [query],   // refetch auto 
            lazy: true        // not stop navigator
        }
    )

    // filter -> page 1
    watch([debouncedSearch, actionFilter], () => {
        pagination.page = 1
    })

    // Synchronise API
    watch(result, (r) => {
        pagination.total = r?.total ?? 0
    }, { immediate: true })

    const data = computed<AuditLog[]>(() => result.value?.items ?? [])
    const loading = computed(() => status.value === 'pending')

    return {
        data,
        columns,
        pagination,
        loading,
        search,
        actionFilter,
        refresh
    }
}
