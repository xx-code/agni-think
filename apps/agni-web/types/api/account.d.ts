import type { QueryFilterRequest } from ".";

export type GetAccountResponse = {
    id: string
    title: string
    balance: number
    type: string   
    color: string
};

export type GetAccountWithDetailResponse = GetAccountResponse & {
    lockedBalance: number
    freezeBalance: number
    color: string
    detail: {
        detailForCreditCard?: GetCreditCardDetailResponse 
        detailForBroking?: GetBrokingDetailResponse
        detailForChecking?: GetCheckingDetailResponse
    }
};

export type GetCheckingDetailResponse = {
    buffer: number
}

export type GetBrokingDetailResponse = {
    managementType: string
    contributionType: string
}

export type GetCreditCardDetailResponse = {
    creditCardLimit: number
    creditUtilisation: number
    nextInvoicePayment: string
}

export type GetBufferInfoResponse = {
    baseBufferAmount: number
    currentBalanceBuffer: number
    projectedBuffer: number
    projectedBufferByBalance: number
}

export type GetTotalBalanceAmountResponse = {
    totalBalance: number
    totalAvailable: number
    totalFreeze: number
    totalLock: number
    totalCreditUtilization: number
    buffer: GetBufferInfoResponse 
}

export type CreateAccountRequest = {
    title: string 
    type: string
    color: string
    currencyId?: string
    detail: AccountDetailRequest
}

export type UpdateAccountRequest = {
    title?: string
    type?: string
    color?: string
    currencyId?: string
    detail?: AccountDetailRequest
}

export type AccountDetailRequest = {
    creditLimit?: number
    contributionType?: string
    managementAccount?: string
    buffer?: number
    secureAmount?: number
    invoiceDate?: string
}

export type AccountQueryFilter = QueryFilterRequest & {
    withDetail: boolean
    types: string[] 
}