<script lang="ts" setup>
import type { ListResponse } from '~/types/api'
import type { NotificationQueryFilterRequest } from '~/types/api/notification'
import { listNotificationsResponseToListNotifications } from '~/mappers/notification'
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder'
import { API_ROUTES } from '~/shared/routes'


const toast = useToast()
const emit = defineEmits<{ close: [boolean] }>()

// récupère toutes les notifications
const { data: notifications, refresh } = useAsyncData('notifications', async () => {
  const res = await ApiLinkBuilder
    .route(API_ROUTES.NOTIFICATIONS.GET_NOTIFICATIONS)
    .query({ limit: 0, offset: 0, queryAll: true })
    .mapper(listNotificationsResponseToListNotifications)
    .execute()
  return res
})

async function toggleReadState(notification: any) {
  const oldState = notification.isRead
  notification.isRead = !oldState
  try {
    await ApiLinkBuilder
      .route(API_ROUTES.NOTIFICATIONS.TOGGLE_READ)
      .params({ id: notification.id })
      .execute()
  } catch (err) {
    notification.isRead = oldState
    toast.add({
      title: 'Erreur',
      description: "Impossible de mettre à jour la notification : " + err,
      color: 'error'
    })
  }
}


async function deleteNotification(id: string) {
  try {
    await ApiLinkBuilder
      .route(API_ROUTES.NOTIFICATIONS.DELETE_NOTIFICATION)
      .params({ id: id })
      .execute()
    await refresh()
  } catch (err) {
    toast.add({
      title: 'Erreur',
      description: 'Impossible de supprimer : ' + err,
      color: 'error'
    })
  }
}

</script>

<template>
    <USlideover :close="{ onClick: () => emit('close', false) }">
        <template #body>
            <div class="divide-y divide-default">
                <div
                    v-for="notification in notifications?.items"
                    :key="notification.id"
                    class="flex items-start justify-between px-4 py-3 hover:bg-default cursor-pointer"
                    @click="toggleReadState(notification)"
                >
                    <!-- Zone gauche : indicateur + contenu -->
                    <div class="flex gap-3">
                    <!-- Point indicateur de lecture -->
                    <span
                        class="mt-2 h-2 w-2 rounded-full"
                        :class="notification.isRead ? 'bg-transparent' : 'bg-info'"
                    ></span>

                    <div>
                        <h4
                        class="text-sm font-medium"
                        :class="notification.isRead ? 'text-muted' : 'text-default'">
                        {{ notification.title }}
                        </h4>
                        <p
                        class="text-sm"
                        :class="notification.isRead ? 'text-dimmed' : 'text-default'">
                        {{ notification.content }}
                        </p>
                        <p class="text-xs text-dimmed mt-1">
                        {{
                            new Date(notification.dateTime).toLocaleDateString('fr-FR', {
                            day: 'numeric',
                            month: 'long',
                            year: 'numeric',
                            hour: '2-digit',
                            minute: '2-digit'
                            })
                        }}
                        </p>
                    </div>
                    </div>

                    <!-- Bouton supprimer -->
                    <button
                        class="text-dimmed hover:text-error transition"
                        @click.stop="deleteNotification(notification.id)"
                        title="Supprimer">
                    ✕
                    </button>
                </div>
            </div>
        </template>
    </USlideover>
</template>