<script setup lang="ts" generic="T extends Record<string, any>">
import type { TableColumn } from '@nuxt/ui'

const props = withDefaults(defineProps<{
    data: T[]
    columns: TableColumn<T>[]
    total: number
    loading?: boolean
    pageSizes?: number[]
    emptyTitle?: string
    emptyDescription?: string
}>(), {
    loading: false,
    pageSizes: () => [10, 25, 50],
    emptyTitle: 'Aucun résultat',
    emptyDescription: ''
})

const page = defineModel<number>('page', { default: 1 })
const pageSize = defineModel<number>('pageSize', { default: 10 })

const from = computed(() => (props.total === 0 ? 0 : (page.value - 1) * pageSize.value + 1))
const to = computed(() => Math.min(page.value * pageSize.value, props.total))

// retour page 1 quand la taille de page change
watch(pageSize, () => { page.value = 1 })

const ui = {
    root: 'w-full',
    base: 'w-full',
    thead: 'bg-neutral-100',
    th: 'py-2.5 text-xs font-medium uppercase tracking-wide text-neutral-500',
    tbody: 'divide-y divide-neutral-200',
    tr: 'hover:bg-neutral-100/60 transition-colors',
    td: 'py-3 text-sm text-neutral-900',
    empty: 'py-16'
}
</script>

<template>
    <div class="border border-neutral-200 rounded-md bg-neutral-50 overflow-hidden">
        <!-- Toolbar -->
        <div
            v-if="$slots.toolbar"
            class="flex flex-col gap-3 px-4 py-3 border-b border-neutral-200 sm:flex-row sm:items-center sm:justify-between"
        >
            <slot name="toolbar" />
        </div>

        <!-- Table -->
        <UTable
            :data="data"
            :columns="columns"
            :loading="loading"
            loading-color="neutral"
            loading-animation="carousel"
            :ui="ui"
        >
            <template #empty>
                <div class="flex flex-col items-center gap-1 text-center">
                    <p class="text-sm font-medium text-neutral-900">{{ emptyTitle }}</p>
                    <p v-if="emptyDescription" class="text-xs text-neutral-500">{{ emptyDescription }}</p>
                    <div class="mt-3"><slot name="empty-actions" /></div>
                </div>
            </template>

            <!-- let cellules slots  : #action-cell, #status-cell, etc. -->
            <template v-for="(_, name) in $slots" :key="name" #[name]="slotData">
                <slot v-if="name !== 'toolbar' && name !== 'empty' && name !== 'empty-actions'" :name="name" v-bind="slotData || {}" />
            </template>
        </UTable>

        <!-- Footer -->
        <div
            v-if="total > 0"
            class="flex flex-col gap-3 px-4 py-3 border-t border-neutral-200 bg-neutral-100/50 sm:flex-row sm:items-center sm:justify-between"
        >
            <div class="flex items-center gap-3 text-xs text-neutral-500">
                <span>{{ from }}–{{ to }} sur {{ total }}</span>
                <USelect
                    v-model="pageSize"
                    :items="pageSizes"
                    size="xs"
                    color="neutral"
                    variant="outline"
                    class="w-20"
                />
            </div>

            <UPagination
                v-model:page="page"
                :items-per-page="pageSize"
                :total="total"
                :sibling-count="1"
                variant="ghost"
                color="neutral"
                active-color="primary"
                active-variant="solid"
                size="sm"
            />
        </div>
    </div>
</template>