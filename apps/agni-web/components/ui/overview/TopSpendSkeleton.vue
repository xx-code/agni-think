<template>
    <div class="flex flex-col gap-2" aria-hidden="true">
        <USkeleton class="h-7 w-48" />

        <div class="flex flex-col gap-3 bg-neutral-100 rounded-3xl p-5">
            <div
                v-for="row in 4"
                :key="row"
                class="flex items-center gap-2"
            >
                <USkeleton class="size-4 shrink-0 rounded-full" />
                <USkeleton class="h-4 flex-1" />
                <USkeleton class="h-4 w-20" />
            </div>
        </div>
    </div>
</template>
