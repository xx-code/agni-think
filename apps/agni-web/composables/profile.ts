import { computed, toValue, type MaybeRefOrGetter } from 'vue'
import { profileResponseToProfile } from '~/mappers/profile'
import { spendingPeriodTemplateResponseToSpendingPeriodTemplate } from '~/mappers/spending-period-template'
import { API_ROUTES } from '~/shared/routes'
import type { GetProfileResponse } from '~/types/api/profile'
import type { GetSpendingPeriodTemplateResponse } from '~/types/api/spending-period-template'
import type { Profile } from '~/types/ui/profile'

export type UserProfile = Profile & {
    budgetIds: string[]
}

export function useUserProfile(spendingPeriodTemplateId?: MaybeRefOrGetter<string | undefined>) {
    const templateId = computed(() => toValue(spendingPeriodTemplateId))

    return useAsyncData<UserProfile>('forecast-user-profile', async () => {
        const profileRequest = ApiLinkBuilder
            .route<GetProfileResponse>(API_ROUTES.PROFILE.GET_PROFILE)
            .mapper(profileResponseToProfile)
            .execute()

        const templateRequest = templateId.value
            ? ApiLinkBuilder
                .route<GetSpendingPeriodTemplateResponse>(API_ROUTES.SPENDING_PERIOD_TEMPLATES.GET_SPENDING_PERIOD_TEMPLATE)
                .params({ id: templateId.value })
                .mapper(spendingPeriodTemplateResponseToSpendingPeriodTemplate)
                .execute()
            : Promise.resolve(undefined)

        const [profile, template] = await Promise.all([profileRequest, templateRequest])

        return {
            ...profile,
            budgetIds: template?.budgets.map(budget => budget.id) ?? []
        }
    }, {
        watch: [templateId]
    })
}
