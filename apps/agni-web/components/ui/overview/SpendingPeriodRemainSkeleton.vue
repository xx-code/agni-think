<template>
    <div class="space-y-1" aria-hidden="true">
        <div class="flex items-center justify-between">
            <USkeleton class="h-7 w-48" />
            <div class="flex items-center gap-2">
                <USkeleton class="h-4 w-36" />
                <USkeleton class="h-5 w-20 rounded-full" />
            </div>
        </div>

        <div class="grid grid-cols-2 gap-4">
            <div class="bg-neutral-100 rounded-3xl p-4">
                <USkeleton class="h-5 w-20" />
                <USkeleton class="mt-2 h-7 w-28" />
            </div>

            <div class="bg-neutral-100 rounded-3xl p-4">
                <USkeleton class="h-5 w-24" />
                <USkeleton class="mt-2 h-7 w-28" />
            </div>
        </div>

        <div class="flex justify-end px-2">
            <USkeleton class="mt-1 h-4 w-24" />
        </div>
    </div>
</template>