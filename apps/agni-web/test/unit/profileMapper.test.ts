import { describe, it, expect } from 'vitest'
import { profileResponseToProfile } from '~/mappers/profile'

describe('profileResponseToProfile', () => {
    it('maps the API cfoAiAgentId field to aiCfoAgentId', () => {
        const profile = profileResponseToProfile({
            id: 'profile-1',
            maxWishlistAmount: 100,
            fixSpendPercentage: 50,
            varialSpendPercentage: 30,
            savingPercentage: 20,
            balanceBuffer: 500,
            cfoAiAgentId: 'agent-123'
        })

        expect(profile.aiCfoAgentId).toBe('agent-123')
        expect(profile.id).toBe('profile-1')
    })

    it('keeps aiCfoAgentId undefined when the API returns null', () => {
        expect(profileResponseToProfile({
            id: 'profile-1',
            maxWishlistAmount: 100,
            fixSpendPercentage: 50,
            varialSpendPercentage: 30,
            savingPercentage: 20,
            balanceBuffer: 500,
            cfoAiAgentId: null
        }).aiCfoAgentId).toBeUndefined()
    })
})
