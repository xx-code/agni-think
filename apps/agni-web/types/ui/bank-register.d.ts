import type { GetBankRegisterResponse, PlaidAccessCodeResponse } from "../api/bank-register"
import type { BankRegisterStatusType } from "~/shared/constants/bankRegister"

export type EditBankLinker = {
    title: string
    accessCode: string
    bankAccounts: {id: string, name: string }[]
}

export type EditAddBankRegister = {
    bankRegisterId: string
    accountId: string
    bankRegisterAccountId: string
}

type BankRegisterAccount = {
    accountId?: string
    bankAccountId: string
    accountName: string
    bankName: string
}

export type BankRegisterType = Omit<GetBankRegisterResponse, 'status' | 'accounts'> & {
    id: string
    accessCode?: string
    status: BankRegisterStatusType
    accounts: BankRegisterAccount[]
}

export interface PlaidAccessCode extends PlaidAccessCodeResponse {}

