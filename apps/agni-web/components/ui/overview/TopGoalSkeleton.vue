<template>
    <div class="flex flex-col gap-3" aria-hidden="true">
        <USkeleton class="h-7 w-24" />

        <div class="flex flex-col gap-4 bg-neutral-100 p-5 rounded-3xl">
            <div
                v-for="goal in 2"
                :key="goal"
                class="flex flex-col gap-2"
            >
                <div class="flex items-center justify-between">
                    <USkeleton class="h-5 w-32" />
                    <USkeleton class="h-5 w-16 rounded-full" />
                </div>
                <div class="flex items-center justify-between">
                    <USkeleton class="h-4 w-36" />
                    <USkeleton class="h-4 w-10" />
                </div>
                <USkeleton class="h-2 w-full rounded-full" />
            </div>
        </div>
    </div>
</template>
