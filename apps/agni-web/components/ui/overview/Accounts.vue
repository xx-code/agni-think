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
    <AsyncView
        :loading="isLoading && isFirstLoading"
        :empty="accounts.length == 0"
    >
        <div>
            <h1 class="text-lg font-bold mb-2 text-primary">{{ title }}</h1>
            <TransitionGroup
                tag="div"
                name="account-list"
                class="bg-neutral-100 p-1 rounded-3xl"
            >
                <UiOverviewCardAccount 
                    v-for="(account, index) in accounts"
                    :key="account.id"
                    :account="toAccountCard(account)"
                    @click="emit('open', account.id)"
                    @update="emit('update', account.id)"
                    @delete="emit('delete', account.id)"
                    :displaydiveder="(accounts.length - 1) != index"
                />
            </TransitionGroup>
            <div class="flex justify-center p-1" v-if="hasMore">
                <LoadingIndicator v-if="isLoading" />
                <UButton v-else variant="ghost" @click="emit('loadMore')"> Afficher plus </UButton>
            </div>
        </div>

        <template #loading>
            <UiOverviewAccountSkeleton />
        </template>

        <template #empty-state>
            <div></div>
        </template>
    </AsyncView>
</template>

<style scoped>
.account-list-enter-active,
.account-list-leave-active,
.account-list-move {
    transition: opacity 200ms ease, transform 200ms ease;
}

.account-list-enter-from,
.account-list-leave-to {
    opacity: 0;
    transform: translateY(8px);
}

@media (prefers-reduced-motion: reduce) {
    .account-list-enter-active,
    .account-list-leave-active,
    .account-list-move {
        transition-duration: 0.01ms;
    }
}
</style>