<script setup lang="ts">
withDefaults(defineProps<{
    count?: number
}>(), {
    count: 2
})
</script>

<template>
    <div>
        <USkeleton class="mb-5 h-6 w-40" />
        <div class="bg-neutral-100 p-1 rounded-3xl">
            <div
                v-for="index in count"
                :key="index"
                class="px-4"
            >
                <div class="flex items-start justify-between py-4">
                    <div class="flex items-center gap-2">
                        <USkeleton class="size-10 rounded-full" />
                        <div class="flex flex-col gap-1.5">
                            <USkeleton class="h-4 w-32" />
                            <USkeleton class="h-3 w-20" />
                        </div>
                    </div>

                    <div class="flex items-center gap-2">
                        <USkeleton class="h-4 w-16" />
                        <USkeleton class="size-8 rounded-md" />
                    </div>
                </div>

                <div v-if="index !== count" class="h-px w-full bg-neutral-200" />
            </div>
        </div>
    </div>
</template>
