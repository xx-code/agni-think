<template>
    <UiCard aria-hidden="true">
        <div class="mb-4 flex items-start gap-2">
            <USkeleton class="h-6 flex-1" />
            <USkeleton class="h-6 w-16 shrink-0 rounded-full" />
            <USkeleton class="size-8 shrink-0 rounded-md" />
        </div>

        <div>
            <USkeleton class="mb-2 h-3 w-14" />
            <div class="mb-2 flex items-center justify-between">
                <USkeleton class="h-7 w-32" />
                <USkeleton class="h-4 w-24" />
            </div>
            <USkeleton class="h-2 w-full rounded-full" />

            <div class="mt-3 flex items-center justify-between">
                <USkeleton class="h-4 w-20" />
                <USkeleton class="h-4 w-24" />
            </div>
        </div>

        <USeparator class="my-4" />

        <div class="flex items-center justify-between gap-2">
            <USkeleton class="h-4 w-48 max-w-full" />
            <USkeleton class="h-6 w-16 shrink-0 rounded-md" />
        </div>
    </UiCard>
</template>