<script setup lang="ts">
import { useIncomeSourceModel } from '~/composables/modal/incomeSource'
import { listCategoriesResponseToListCategories } from '~/mappers/category'
import { listIncomeSourcesResponseToListIncomeSources } from '~/mappers/incomeSource'
import { API_ROUTES } from '~/shared/routes'
import type { ListResponse } from '~/types/api'
import type { GetCategoryResponse, QueryFilterCategoryRequest } from '~/types/api/category'
import type { GetIncomeSourceResponse } from '~/types/api/incomeSource'
import type { GetInternalTypeResponse } from '~/types/api/internal'

const overlay = useOverlay()
const toast = useToast()
const { open } = useIncomeSourceModel(overlay)

const { data, refresh: refreshIncomeSources } = useAsyncData('income-sources+all+setting', async () => {
    const [ incomeSourceFrequencyTypes, incomeSourceTypes,  incomeSources] = await Promise.all([
        ApiLinkBuilder.route<GetInternalTypeResponse[]>(API_ROUTES.INTERNALS.INCOME_SOURCE_FREQUENCY_TYPE).execute(),
        ApiLinkBuilder.route<GetInternalTypeResponse[]>(API_ROUTES.INTERNALS.INCOME_SOURCE_TYPE).execute(),
        ApiLinkBuilder.route<ListResponse<GetIncomeSourceResponse>>(API_ROUTES.INCOME_SOURCES.GET_INCOME_SOURCES).query({ queryAll: true, limit: 0, offset: 0}).mapper(listIncomeSourcesResponseToListIncomeSources).execute(),
    ])

    return {
        incomeSourceFrequencyTypes,
        incomeSourceTypes,
        incomeSources: incomeSources.items
    }
})

const onDeleteIncomeSource = async (id: string) => {
    try {
        await ApiLinkBuilder.route(API_ROUTES.INCOME_SOURCES.DELETE_INCOME_SOURCE).params({id}).execute()
        refreshIncomeSources()
    } catch(err) {
        toast.add({
            title: "Error delete income source",
            description:`Error while delete income source`, 
            color: 'error'
        });       
    }
}
</script>

<template>
    <UiCard>
        <div class="space-y-6">
            <div class="flex items-end justify-between">
                <div>
                    <h2 class="text-2xl font-bold tracking-tight text-default">Sources de Revenus</h2>
                    <p class="text-sm text-muted">Gestion des revenus et salaires</p>
                </div>
                <UButton 
                    label="Nouvelle source" 
                    icon="i-lucide-plus" 
                    size="md"
                    color="primary"
                    @click="open(refreshIncomeSources)"
                />
            </div>

            <!-- Table view for income sources -->
            <div class="overflow-hidden border border-default rounded-xl">
                <table class="min-w-full divide-y divide-default">
                    <thead class="bg-default">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Titre
                            </th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Type
                            </th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Fréquence
                            </th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Fiabilité
                            </th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Montant Net Estimé
                            </th>
                            <th class="px-6 py-3 text-right text-xs font-medium text-muted uppercase tracking-wider">
                                Actions
                            </th>
                        </tr>
                    </thead>
                    <tbody class="bg-default divide-y divide-default">
                        <tr v-for="source of data?.incomeSources" 
                            :key="source.id"
                            class="hover:bg-default transition-colors">
                            <td class="px-6 py-4 whitespace-nowrap">
                                <div class="flex items-center gap-3">
                                    <div class="flex items-center justify-center w-8 h-8 rounded-lg bg-success/10">
                                        <UIcon 
                                            name="i-lucide-trending-up" 
                                            class="w-4 h-4 text-success"
                                        />
                                    </div>
                                    <div>
                                        <span class="text-sm font-medium text-default block">
                                            {{ source.title }}
                                        </span>
                                        <span class="text-xs text-muted">
                                            Depuis {{ new Date(source.startDate).toLocaleDateString('fr-CA') }}
                                        </span>
                                    </div>
                                </div>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-info/10 text-info">
                                    {{ data?.incomeSourceTypes?.find(t => t.id === source.type)?.value || source.type }}
                                </span>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-primary/10 text-primary">
                                    {{ data?.incomeSourceFrequencyTypes?.find(t => t.id === source.payFrequencyType)?.value || source.payFrequencyType }}
                                </span>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap">
                                <div class="flex items-center gap-2">
                                    <div class="flex-1 h-2 bg-accented rounded-full overflow-hidden max-w-[80px]">
                                        <div 
                                            class="h-full rounded-full transition-all"
                                            :class="{
                                                'bg-error': source.reliabilityLevel <= 3,
                                                'bg-warning': source.reliabilityLevel > 3 && source.reliabilityLevel <= 7,
                                                'bg-success': source.reliabilityLevel > 7
                                            }"
                                            :style="{ width: (source.reliabilityLevel * 10) + '%' }">
                                        </div>
                                    </div>
                                    <span class="text-xs font-medium text-toned">
                                        {{ source.reliabilityLevel }}/10
                                    </span>
                                </div>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="text-sm font-semibold text-success">
                                    {{ source.estimateNextNetAmount ? source.estimateNextNetAmount.toFixed(2) + ' $' : 'N/A' }}
                                </span>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap text-right">
                                <div class="flex items-center justify-end gap-2">
                                    <UButton 
                                        variant="ghost" 
                                        color="neutral" 
                                        icon="i-lucide-pencil" 
                                        size="xs"
                                        @click="open(refreshIncomeSources, source.id)" 
                                    />
                                    <UButton 
                                        variant="ghost" 
                                        color="error" 
                                        icon="i-lucide-trash-2" 
                                        size="xs"
                                        @click="onDeleteIncomeSource(source.id)"
                                    />
                                </div>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <!-- Empty state -->
            <div v-if="!data?.incomeSources || data?.incomeSources.length === 0" 
                class="text-center py-12 bg-default rounded-xl border-2 border-dashed border-default">
                <UIcon name="i-lucide-trending-up" class="w-12 h-12 text-dimmed mx-auto mb-3" />
                <p class="text-muted text-sm">Aucune source de revenus configurée</p>
                <UButton 
                    label="Créer la première source" 
                    size="sm" 
                    class="mt-3"
                    @click="open(refreshIncomeSources)"
                />
            </div>
        </div>
    </UiCard>
</template>