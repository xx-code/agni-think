<script setup lang="ts">
defineProps<{
    loading: boolean
    empty: boolean
    error?: boolean
}>()
</script>

<template>
    <div>
        <Transition name="async-view" mode="out-in" appear>
            <div v-if="loading" key="loading">
                <slot name="loading" />
            </div>

            <div v-else-if="error" key="error">
                <slot name="error" />
            </div>

            <div v-else-if="empty" key="empty">
                <slot name="empty-state" />
            </div>

            <div v-else key="content">
                <slot />
            </div>
        </Transition>
    </div>
</template>

<style scoped>
.async-view-enter-active,
.async-view-leave-active {
    transition:
        opacity 300ms cubic-bezier(0.4, 0, 0.2, 1),
        transform 300ms cubic-bezier(0.4, 0, 0.2, 1);
}

.async-view-enter-from,
.async-view-leave-to {
    opacity: 0;
    transform: translateY(4px) scale(0.99);
}

@media (prefers-reduced-motion: reduce) {
    .async-view-enter-active,
    .async-view-leave-active {
        transition-duration: 0.01ms;
    }
}
</style>