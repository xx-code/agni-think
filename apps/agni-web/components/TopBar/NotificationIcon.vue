<script setup lang="ts">
import { SlideOverNotification } from '#components'
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder'
import { API_ROUTES } from '~/shared/routes'
import { listNotificationsResponseToListNotifications } from '~/mappers/notification'
import type { NuxtError } from '#app'
import type { Result } from '~/types'
import type { ErrorResponse, ListResponse } from '~/types/api'
import type { GetAllNotification, NotificationQueryFilterRequest } from '~/types/api/notification'

const overlay = useOverlay()
const slideOverNotification = overlay.create(SlideOverNotification)
const isNotif = ref(false)
const isLoading = ref(false)

async function openNotificationHub() {
  try {
    const instance = slideOverNotification.open({
      onClose: refreshNotification
    })
    await instance.result
    await refreshNotification()
  } catch (error) {
    console.error('Failed to open notifications:', error)
  }
}

async function refreshNotification() {
  try {
    isLoading.value = true
    let res: Result<boolean>
    try {
        const query: NotificationQueryFilterRequest = {
            offset: 0,
            limit: 0,
            queryAll: true,
            isRead: false
        }
        const notifRes = await ApiLinkBuilder.route(API_ROUTES.NOTIFICATIONS.GET_NOTIFICATIONS).query(query).mapper(listNotificationsResponseToListNotifications).execute() as ListResponse<GetAllNotification>
        res = { success: true, data: notifRes.items.length > 0 }
    } catch(error: any) {
        const nuxtError = error as NuxtError
        res = { success: false, error: nuxtError.data as ErrorResponse }
    }
    isNotif.value = res.success && !!res.data
  } catch (error) {
    console.error('Failed to check notifications:', error)
  } finally {
    isLoading.value = false
  }
}

onMounted(async () => {
  await refreshNotification()
  
  // Optional: Auto-refresh notifications every 5 minutes
  const interval = setInterval(refreshNotification, 300000)
  onUnmounted(() => clearInterval(interval))
})
</script>

<template>
  <button 
    class="notification-button"
    @click="openNotificationHub"
    :disabled="isLoading"
    :aria-label="isNotif ? 'You have new notifications' : 'No new notifications'"
  >
    <UChip :show="isNotif" color="error" size="sm">
      <UIcon 
        name="i-lucide-bell" 
        size="xl"
        :class="{ 'bell-shake': isNotif }"
      />
    </UChip>
  </button>
</template>

<style scoped lang="scss">
.notification-button {
  background: color-mix(in srgb, var(--ui-primary) 8%, transparent);
  border: none;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 48px;
  width: 48px;
  cursor: pointer;
  transition: all 250ms cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;

  &:hover {
    background: color-mix(in srgb, var(--ui-primary) 15%, transparent);
    transform: translateY(-2px);
    box-shadow: 0 4px 12px color-mix(in srgb, var(--ui-primary) 20%, transparent);
  }

  &:active {
    transform: translateY(0);
  }

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }

  &:focus-visible {
    outline: 2px solid var(--ui-primary);
    outline-offset: 2px;
  }
}

.bell-shake {
  animation: bellRing 1s ease-in-out infinite;
}

@keyframes bellRing {
  0%, 100% {
    transform: rotate(0deg);
  }
  10%, 30% {
    transform: rotate(-10deg);
  }
  20%, 40% {
    transform: rotate(10deg);
  }
  50% {
    transform: rotate(0deg);
  }
}
</style>