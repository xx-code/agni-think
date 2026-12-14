<template>
    <UiCard aria-hidden="true">
        <div class="mb-4 flex items-start gap-2">
            <div class="min-w-0 flex-1">
                <USkeleton class="h-6 w-3/4" />
                <USkeleton class="mt-1 h-4 w-full" />
                <USkeleton class="mt-2 h-5 w-20 rounded-full" />
            </div>
            <USkeleton class="h-6 w-12 shrink-0 rounded-full" />
            <USkeleton class="size-8 shrink-0 rounded-md" />
        </div>

        <div class="mb-2 flex items-center justify-between">
            <USkeleton class="h-7 w-32" />
            <USkeleton class="h-4 w-24" />
        </div>
        <USkeleton class="h-2 w-full rounded-full" />

        <USeparator class="mt-4 mb-2" />

        <div class="flex items-center justify-between gap-2">
            <USkeleton class="h-4 w-40 max-w-full" />
            <USkeleton class="h-4 w-24 shrink-0" />
        </div>
    </UiCard>
</template>