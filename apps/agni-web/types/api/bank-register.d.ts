export type CreateBankRegisterRequest = {
    title: string
    institutionId: string
    accessCode: string
    accounts: {
        accountId?: string
        bankAccountId: string
        bankName: string
    }[]
}

export type UpdateBankRegisterRequest = {
    title?: string
    accessCode?: string
    accounts?: {
        accountId?: string
        bankAccountId: string
        bankName: string
    }[]
}

export type GetBankRegisterResponse = {
    id: string
    institutionId: string
    title: string
    status: string
    accessCode?: string
    accounts: {
        accountId?: string
        bankRegisterId: string
        accountName: string
        bankAccountName: string
    }[]
}

export type ExchangePublicTokenResponse ={
    publicToken: string
}

export type PlaidAccessCodeRequest = {
    publicToken: string
}

export type PlaidUpdateBankLinkerRequest = {
    accessCode: string
}

export type PlaidAccessCodeResponse = {
    accessCode: string
}

