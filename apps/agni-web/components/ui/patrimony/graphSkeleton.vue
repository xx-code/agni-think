<template>
    <div class="flex flex-col gap-5" aria-hidden="true">
        <UiCard>
            <USkeleton class="h-4 w-48" />
            <USkeleton class="mt-5 h-40 w-full" />
        </UiCard>

        <div class="grid grid-cols-1 gap-5 md:grid-cols-2">
            <UiCard v-for="chart in 2" :key="chart">
                <USkeleton class="mb-2 h-6 w-24" />
                <USkeleton class="h-4 w-20" />
                <USkeleton class="mx-auto my-4 size-40 rounded-full" />
                <div class="mt-4 flex flex-col gap-2">
                    <div v-for="item in 3" :key="item" class="flex items-center gap-2">
                        <USkeleton class="size-2 shrink-0 rounded-full" />
                        <USkeleton class="h-4 flex-1" />
                    </div>
                </div>
            </UiCard>
        </div>
    </div>
</template>