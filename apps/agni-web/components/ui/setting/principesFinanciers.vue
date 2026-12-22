<script setup lang="ts">
import { useFinancePrincipeModal } from '~/composables/modal/principesFinancier';
import { listFinancePrinciplesResponseToListFinancePrinciples, financePrincipleResponseToFinancePrinciple } from '~/mappers/financePrinciple';
import { API_ROUTES } from '~/shared/routes';
import type { ListResponse } from '~/types/api';
import type { GetFinancePrincipleResponse } from '~/types/api/financePrinciple';
import type { GetInternalTypeResponse } from '~/types/api/internal';

const toast = useToast()
const overlay = useOverlay()
const { open } = useFinancePrincipeModal(overlay)

const { data, refresh: refreshPrinciples } = useAsyncData('finance-principles+all+setting', async () => {

    const [ principleTypes, financePrinciples ] = await Promise.all([
        ApiLinkBuilder.route<GetInternalTypeResponse[]>(API_ROUTES.INTERNALS.PRINCIPLE_TYPE).execute(),
        ApiLinkBuilder.route<ListResponse<GetFinancePrincipleResponse>>(API_ROUTES.FINANCE_PRINCIPLES.GET_FINANCE_PRINCIPLES)
            .query({ queryAll: true, limit: 0, offset: 0})
            .mapper(listFinancePrinciplesResponseToListFinancePrinciples).execute()
    ])

    return {
        principleTypes,
        financePrinciples: financePrinciples.items
    }
})

const onDeletePrinciple = async (id: string) => {
    try {
        await ApiLinkBuilder.route(API_ROUTES.FINANCE_PRINCIPLES.DELETE_FINANCE_PRINCIPLE).params({id}).execute()
        refreshPrinciples()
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
                    <h2 class="text-2xl font-bold tracking-tight text-default">Principes Financiers</h2>
                    <p class="text-sm text-muted">Règles et contraintes budgétaires automatiques</p>
                </div>
                <UButton 
                    label="Nouveau principe" 
                    icon="i-lucide-plus" 
                    size="md"
                    color="primary"
                    @click="open(refreshPrinciples)"
                />
            </div>

            <!-- Table view for principles -->
            <div class="overflow-hidden border border-default rounded-xl">
                <table class="min-w-full divide-y divide-default">
                    <thead class="bg-default">
                        <tr>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Nom
                            </th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Description
                            </th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Type
                            </th>
                            <th class="px-6 py-3 text-left text-xs font-medium text-muted uppercase tracking-wider">
                                Rigueur
                            </th>
                            <th class="px-6 py-3 text-right text-xs font-medium text-muted uppercase tracking-wider">
                                Actions
                            </th>
                        </tr>
                    </thead>
                    <tbody class="bg-default divide-y divide-default">
                        <tr v-for="principle of data?.financePrinciples" 
                            :key="principle.id"
                            class="hover:bg-default transition-colors">
                            <td class="px-6 py-4 whitespace-nowrap">
                                <div class="flex items-center gap-3">
                                    <div class="flex items-center justify-center w-8 h-8 rounded-lg bg-info/10">
                                        <UIcon 
                                            name="i-lucide-shield-check" 
                                            class="w-4 h-4 text-info"
                                        />
                                    </div>
                                    <span class="text-sm font-medium text-default">
                                        {{ principle.name }}
                                    </span>
                                </div>
                            </td>

                            <td class="px-6 py-4">
                                <span class="text-sm text-toned line-clamp-2">
                                    {{ principle.description || 'Aucune description' }}
                                </span>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap">
                                <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-info/10 text-info">
                                    {{ data?.principleTypes?.find(t => t.id === principle.targetType)?.value || principle.targetType }}
                                </span>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap">
                                <div class="flex items-center gap-2">
                                    <div class="flex-1 h-2 bg-accented rounded-full overflow-hidden max-w-[80px]">
                                        <div 
                                            class="h-full rounded-full transition-all"
                                            :class="{
                                                'bg-success': principle.strictness <= 3,
                                                'bg-warning': principle.strictness > 3 && principle.strictness <= 7,
                                                'bg-error': principle.strictness > 7
                                            }"
                                            :style="{ width: (principle.strictness * 10) + '%' }">
                                        </div>
                                    </div>
                                    <span class="text-xs font-medium text-toned">
                                        {{ principle.strictness }}/10
                                    </span>
                                </div>
                            </td>

                            <td class="px-6 py-4 whitespace-nowrap text-right">
                                <div class="flex items-center justify-end gap-2">
                                    <UButton 
                                        variant="ghost" 
                                        color="neutral" 
                                        icon="i-lucide-pencil" 
                                        size="xs"
                                        @click="open(refreshPrinciples, principle.id)" 
                                    />
                                    <UButton 
                                        variant="ghost" 
                                        color="error" 
                                        icon="i-lucide-trash-2" 
                                        size="xs"
                                        @click="onDeletePrinciple(principle.id)"
                                    />
                                </div>
                            </td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <!-- Empty state -->
            <div v-if="!data?.financePrinciples || data.financePrinciples.length === 0" 
                class="text-center py-12 bg-default rounded-xl border-2 border-dashed border-default">
                <UIcon name="i-lucide-shield-check" class="w-12 h-12 text-dimmed mx-auto mb-3" />
                <p class="text-muted text-sm">Aucun principe financier configuré</p>
                <UButton 
                    label="Créer le premier principe" 
                    size="sm" 
                    class="mt-3"
                    @click="open(refreshPrinciples)"
                />
            </div>
        </div>
    </UiCard>
</template>