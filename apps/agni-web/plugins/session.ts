import type { User } from '~/types/ui/user'
import { registerUnauthorizedHandler } from '~/utils/authEvents'
import { toBoolean } from '~/utils/env'

/**
 * Centralized handling of expired/invalid sessions.
 *
 * Any API call that comes back with a 401 (except the `/users/me` check performed by
 * the auth middleware, which handles its own redirect) clears the local state and
 * sends the user back to the login page. This covers 401s that happen on interactions
 * that do not trigger a route navigation (modals, tabs, background refreshes, ...).
 */
export default defineNuxtPlugin({
    name: 'session',
    dependsOn: ['oidc'],
    setup() {
        const router = useRouter()
        const user = useState<User | null>('auth_user', () => null)
        const config = useRuntimeConfig().public
        const isLocalAuth = toBoolean(config.isLocalAuth)
        const { $oidc } = useNuxtApp()

        let handling = false

        registerUnauthorizedHandler(async () => {
            if (handling) return

            const path = router.currentRoute.value.path
            if (path === '/login' || path === '/auth/callback') return

            handling = true
            try {
                user.value = null

                if (!isLocalAuth) {
                    try {
                        await $oidc.removeUser()
                    } catch (error) {
                        console.error('Failed to clear the OIDC session', error)
                    }
                }

                await router.replace('/login')
            } finally {
                handling = false
            }
        })
    }
})
