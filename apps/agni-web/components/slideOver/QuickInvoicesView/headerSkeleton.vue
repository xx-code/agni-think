<template>
    <div class="space-y-2" aria-hidden="true">
        <div class="flex items-center justify-between">
            <USkeleton class="h-5 w-48" />
            <USkeleton class="h-5 w-10" />
        </div>

        <USkeleton class="h-10 w-40" />

        <div class="flex gap-3 p-1">
            <div class="flex-1 bg-neutral-50 p-2 rounded-lg">
                <USkeleton class="h-5 w-16" />
                <USkeleton class="mt-1 h-5 w-24" />
            </div>
            <div class="flex-1 bg-neutral-50 p-2 rounded-lg">
                <USkeleton class="h-5 w-16" />
                <USkeleton class="mt-1 h-5 w-24" />
            </div>
        </div>

        <div class="flex flex-wrap gap-2 p-1">
            <div v-for="detail in 3" :key="detail" class="flex items-center gap-1">
                <USkeleton class="size-4 rounded-full" />
                <USkeleton class="h-3 w-16" />
                <USkeleton class="h-3 w-14" />
            </div>
        </div>

        <div class="flex gap-2 items-center p-1">
            <USkeleton v-for="action in 3" :key="action" class="h-9 flex-1 rounded-md" />
        </div>
    </div>
</template>