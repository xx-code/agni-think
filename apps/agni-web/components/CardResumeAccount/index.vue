<script setup lang="ts">
const {
    id,
    title,
    balance,
    freezedBalance,
    lockedBalance,
    allowDelete,
    allowEdit
} = defineProps<{
    id: string,
    title: string,
    balance: number,
    freezedBalance: number,
    lockedBalance: number,
    allowEdit: boolean,
    allowDelete: boolean
}>()

const emit = defineEmits<{
    (e: 'edit', id?: string): void    
    (e: 'add', id?: string): void
    (e: 'delete', id?: string): void
    (e: 'open', id: string): void
}>(); 

</script>

<template>
    <div className="bg-default rounded-md p-2 border border-default">
        <div class="flex items-start justify-between">
            <div>
                <div className="text-xs text-muted">{{ title }}</div>
                <AmountTitle 
                    class="text-xl"
                    :amount="balance ?? 0"
                    :sign="'$'"
                    :showDecimals="true"
                />
                <div className="text-[11px] text-dimmed mt-1">Freezed: ${{ freezedBalance?.toFixed(2) }} · Locked: ${{lockedBalance?.toFixed(2)}}</div>
            </div>
            <div className="text-right">
                <div className="mt-3 flex gap-2" />
                <!-- <UButton variant="outline" color="neutral" v-if="allowOpen" icon="i-lucide-external-link" @click="$emit('open', id)"/>           -->
                <UButton variant="outline" color="neutral" v-if="allowEdit" icon="i-lucide-pencil" @click="emit('edit', id)"/>          
                <UButton variant="outline" color="neutral" v-if="allowDelete" icon="i-lucide-trash-2" @click="$emit('delete', id)"/> 
            </div>
        </div> 

        <div>
            <slot/>
        </div>

        <div class="flex justify-center gap-3">
            <UButton 
                size="xs"
                label="open"
                icon="i-lucide-plus"
                variant="outline" 
                color="secondary"
                @click="$emit('open', id)"/>      
            <UButton 
                size="xs"
                label="Ajoute"
                icon="i-lucide-banknote"
                variant="outline" 
                @click="$emit('add', id)"/>          
        </div>
    </div>
</template>

<style scoped lang="scss">
.card { 
    border: solid 1px var(--ui-border);
    padding: 0.5rem;
    // margin: 2px;
    // width: 235px;

    .card-title{
        .content {
            font-weight: bold;
            display: flex;
            justify-content: space-between;
            align-items: center;
            h2 {
                font-size: 1.15rem;
                color: var(--ui-text-highlighted);
            }
        }
    }
    .card-content {
        .content {
            margin-top: 0.5rem;
            p {
                font-weight: bold;
                font-size: x-large;
                color: var(--ui-text-highlighted);
            }
        }
    }
    .card-bottom {
        .content {
            margin-top: 0.5rem;
            display: flex;
            align-items: center;
            p {
                font-size: small;
                margin-left: 2.5px;
                color: var(--ui-text-muted);
            }
        }
    }
}

</style>