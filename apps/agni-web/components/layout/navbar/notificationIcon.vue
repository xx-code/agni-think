<script setup lang="ts">
    const { 
        disabled,  
        hasNotifications
    } = defineProps<{
        disabled: boolean
        hasNotifications: boolean
    }>()

    const emit = defineEmits(['onOpen'])
</script>

<template>
    <button 
        class="notification-button"
        @click="emit('onOpen')"
        :disabled="disabled"
        :aria-label="hasNotifications ? 'Vous avez notifications' : 'Aucunes notifications'"
        >
        <UChip :show="hasNotifications" color="error" size="sm">
            <UIcon 
                name="i-lucide-bell" 
                :class="{ 'bell-shake text-lg': hasNotifications }"
            />
        </UChip>
    </button>
</template>

<style scoped lang="scss">
.notification-button {
    background-color: var(--ui-bg);
    border: none;
    border-radius: 12px;
    display: flex;
    justify-content: center;
    align-items: center;
    height: 25px;
    width: 25px;
    cursor: pointer;
    transition: all 250ms cubic-bezier(0.4, 0, 0.2, 1);
    position: relative;

    &:hover {
        background: var(--ui-bg-elevated);
        transform: translateY(-2px);
        box-shadow: 0 4px 12px var(--ui-border);
    }

    &:active {
        transform: translateY(0);
    }

    &:disabled {
        opacity: 0.6;
        cursor: not-allowed;
    }
  
    &:focus-visible {
        outline: 2px solid var(--ui-primary);
        outline-offset: 2px;
    }
}

.bell-shake {
    animation: bellRing 1s ease-in-out infinite;
}

@keyframes bellRing {
    0%, 100% {
        transform: rotate(0deg);
    }
    10%, 30% {
        transform: rotate(-10deg);
    }
    20%, 40% {
        transform: rotate(10deg);
    }
    50% {
        transform: rotate(0deg);
    }
}
</style>