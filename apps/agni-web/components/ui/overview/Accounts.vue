<script setup lang="ts">
import { toAccountCard } from '~/mappers/account';
import type { AccountWithDetailType } from '~/types/ui/account';

const { accounts, isLoading } = defineProps<{
    title: string
    accounts: AccountWithDetailType[]
    isLoading: boolean
    hasMore: boolean
}>()

const isFirstLoading = ref(true)

const emit = defineEmits<{
    (e: 'open', id: string): void    
    (e: 'update', id: string): void
    (e: 'delete', id: string): void
    (e: 'loadMore'): void
}>();

watch(() => isLoading, (loading) => {
    if (!loading) {
        isFirstLoading.value = false
    }
})

</script>

<template>
    <div v-if="accounts.length > 0">
        <h1 class="text-lg font-bold mb-5">{{ title }}</h1>
        <div class="bg-neutral-100 p-1 rounded-3xl">
            <UiOverviewCardAccount 
                v-for="(account, index) in accounts"
                :key="account.id"
                :account="toAccountCard(account)"
                @click="emit('open', account.id)"
                @update="emit('update', account.id)"
                @delete="emit('delete', account.id)"
                :displaydiveder="(accounts.length - 1) != index"
            />
        </div> 
        <div class="flex justify-center p-1" v-if="hasMore">
            <LoadingIndicator v-if="isLoading" />
            <UButton v-else variant="ghost" @click="emit('loadMore')"> Afficher plus </UButton>
        </div>
    </div>
    <UiOverviewAccountSkeleton v-else-if="isLoading && isFirstLoading" />
    <div v-else></div>
</template>