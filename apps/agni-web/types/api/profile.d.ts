export type UpdateProfileRequest = {
    maxWishlistAmount?: number
    fixSpendPercentage?: number
    varialSpendPercentage?: number
    savingPercentage?: number
    balanceBuffer?: number
    aiCfoAgentId?: string
}

export type GetProfileResponse = {
    id: string
    maxWishlistAmount: number
    fixSpendPercentage: number
    varialSpendPercentage: number
    savingPercentage: number
    balanceBuffer: number
    // The API exposes this field as `cfoAiAgentId`; the UI uses `aiCfoAgentId`.
    cfoAiAgentId?: string | null
    aiCfoAgentId?: string | null
}

