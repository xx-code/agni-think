<template>
    <UiCard class="flex flex-col gap-4" aria-hidden="true">
        <div class="flex items-start justify-between gap-2">
            <div class="flex min-w-0 items-center gap-3">
                <USkeleton class="size-10 shrink-0 rounded-xl" />
                <div class="min-w-0 flex-1">
                    <USkeleton class="h-5 w-32 max-w-full" />
                    <USkeleton class="mt-1 h-3 w-24" />
                </div>
            </div>
            <USkeleton class="h-5 w-12 shrink-0 rounded-full" />
        </div>

        <div class="space-y-1.5">
            <div class="flex items-center justify-between gap-2">
                <USkeleton class="h-3 w-24" />
                <USkeleton class="h-3 w-28 max-w-full" />
            </div>
            <USkeleton class="h-2 w-full rounded-full" />
        </div>

        <div class="grid grid-cols-3 gap-2 border-t border-gray-50 pt-2">
            <div class="flex flex-col items-center gap-1">
                <USkeleton class="h-3 w-16 max-w-full" />
                <USkeleton class="h-4 w-20 max-w-full" />
            </div>
            <div class="flex flex-col items-center gap-1 border-x border-gray-100">
                <USkeleton class="h-3 w-16 max-w-full" />
                <USkeleton class="h-4 w-20 max-w-full" />
            </div>
            <div class="flex flex-col items-center gap-1">
                <USkeleton class="h-3 w-16 max-w-full" />
                <USkeleton class="h-4 w-20 max-w-full" />
            </div>
        </div>

        <div class="flex items-center justify-between">
            <USkeleton class="h-3 w-20" />
            <div class="flex items-center gap-1">
                <USkeleton class="size-7 rounded-md" />
                <USkeleton class="size-7 rounded-md" />
            </div>
        </div>
    </UiCard>
</template>