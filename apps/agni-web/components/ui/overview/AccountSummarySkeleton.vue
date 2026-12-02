<template>
    <div class="flex flex-col gap-3" aria-hidden="true">
        <div>
            <div class="flex items-center gap-1.5">
                <USkeleton class="h-4 w-20" />
                <USkeleton class="size-4 rounded-full" />
            </div>
            <USkeleton class="mt-1 h-9 w-40" />
        </div>

        <div class="flex flex-wrap gap-2 text-xs">
            <div
                v-for="metric in 4"
                :key="metric"
                class="flex items-center gap-1"
            >
                <USkeleton class="size-4 shrink-0 rounded-full" />
                <USkeleton
                    class="h-3"
                    :class="metric === 1 ? 'w-16' : metric === 2 ? 'w-10' : metric === 3 ? 'w-20' : 'w-24'"
                />
                <USkeleton
                    class="h-3"
                    :class="metric === 1 ? 'w-20' : metric === 4 ? 'w-8' : 'w-16'"
                />
            </div>
        </div>
    </div>
</template>