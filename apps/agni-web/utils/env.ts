/**
 * Runtime config values can be booleans or strings depending on how they are provided
 * (nuxt.config default vs NUXT_PUBLIC_* environment override). `Boolean('false')` is
 * `true`, so parse the value explicitly instead.
 */
export function toBoolean(value: unknown, fallback = false): boolean {
    if (value === undefined || value === null) return fallback
    if (typeof value === 'boolean') return value
    if (typeof value === 'number') return value !== 0
    return ['true', '1', 'yes', 'on'].includes(String(value).toLowerCase())
}

export function getApiBase(): string {
    const runtimeConfig = useRuntimeConfig()
    return runtimeConfig.public.apiBase
}

export function getApiAgent(): string {
    const runtimeConfig = useRuntimeConfig()
    return runtimeConfig.public.apiAgent
}

export function getEnviromnent(): 'PRODUCTION' | 'DEMO' | 'DEVELOPMENT' {
    const cf = useRuntimeConfig().public

    if (cf.env === 'development')
        return 'DEVELOPMENT'

    if (toBoolean(cf.isLocalAuth) && cf.env === 'production')
        return 'DEMO'

    return 'PRODUCTION'
}