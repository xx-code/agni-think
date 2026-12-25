<script setup lang="ts">
import { AuditLogType, AUDIT_LOG_TYPE_LABEL } from '~/shared/constants/auditLog'

const { data, columns, pagination, loading, search, actionFilter } = useAuditLogTable()

const actionOptions = [
  { label: 'Toutes les actions', value: 'ALL' },
  ...Object.values(AuditLogType).map(v => ({ label: AUDIT_LOG_TYPE_LABEL[v], value: v }))
]
</script>

<template>
    <UiPage>
        <UiPageHeader 
            title="Journaux d'audit"
            subtitle="Historique des actions effectuées dans l'application"
        />

        <AppDataTable
            v-model:page="pagination.page"
            v-model:page-size="pagination.pageSize"
            :total="pagination.total"
            :data="data"
            :columns="columns"
            :loading="loading"
            empty-title="Aucun journal trouvé"
            empty-description="Aucun résultat ne correspond à vos filtres."
        >
            <template #toolbar>
                <h2 class="text-sm font-semibold">Historique des actions</h2>

                <div class="flex flex-col gap-2 sm:flex-row sm:items-center">
                    <UInput
                        v-model="search"
                        icon="i-lucide-search"
                        placeholder="Rechercher (module, description)…"
                        color="neutral"
                        class="w-full sm:w-80"
                    />
                    <USelect
                        v-model="actionFilter"
                        :items="actionOptions"
                        color="neutral"
                        class="w-48"
                    />
                </div>
            </template>

            <template #empty-actions>
                <UButton
                    label="Réinitialiser les filtres"
                    color="neutral"
                    variant="link"
                    @click="search = ''; actionFilter = 'ALL'"
                />
            </template>
        </AppDataTable>
    </UiPage>
</template>
