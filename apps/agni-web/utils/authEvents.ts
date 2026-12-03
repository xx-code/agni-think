type UnauthorizedHandler = () => void | Promise<void>

let unauthorizedHandler: UnauthorizedHandler | null = null

/**
 * Registers the handler called when an API request fails with a 401.
 * The handler is registered from a Nuxt plugin so it has access to the app context.
 */
export function registerUnauthorizedHandler(handler: UnauthorizedHandler): void {
    unauthorizedHandler = handler
}

/**
 * Notifies the app that the session is no longer valid.
 * The handler must never throw: the original API error is still propagated to the caller.
 */
export async function notifyUnauthorized(): Promise<void> {
    if (!unauthorizedHandler) return

    try {
        await unauthorizedHandler()
    } catch (error) {
        console.error('Unauthorized handler failed', error)
    }
}
