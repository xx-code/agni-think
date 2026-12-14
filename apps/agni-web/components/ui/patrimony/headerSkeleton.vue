<template>
    <div class="grid grid-cols-1 gap-4 md:grid-cols-3" aria-hidden="true">
        <UiCard>
            <USkeleton class="mb-2 h-5 w-36" />
            <USkeleton class="h-8 w-40" />
        </UiCard>

        <UiCard>
            <USkeleton class="mb-2 h-5 w-36" />
            <USkeleton class="h-8 w-28" />
        </UiCard>

        <UiCard>
            <USkeleton class="mb-3 h-5 w-36" />
            <div class="mb-2 flex items-center justify-between">
                <USkeleton class="h-7 w-16" />
                <USkeleton class="h-7 w-16" />
            </div>
            <div class="flex gap-1">
                <USkeleton class="h-2 flex-1 rounded-l-full" />
                <USkeleton class="h-2 flex-1 rounded-r-full" />
            </div>
        </UiCard>
    </div>
</template>