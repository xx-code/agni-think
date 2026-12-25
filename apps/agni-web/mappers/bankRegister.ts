import type { ListResponse } from "~/types/api";
import type { GetBankRegisterResponse } from "~/types/api/bank-register";
import type { BankRegisterType } from "~/types/ui/bank-register";
import { BankRegisterStatusType } from "~/shared/constants/bankRegister";

export function bankRegisterResponseToBankRegister(data: GetBankRegisterResponse): BankRegisterType {
    return {
        ...data,
        status: data.status as BankRegisterStatusType,
        accounts: data.accounts.map(i => ({
            accountId: i.accountId,
            accountName: i.accountName,
            bankAccountId: i.bankRegisterId,
            bankName: i.bankAccountName
        }))
    }
}

export function listBankRegistersResponseToListBankRegisters(data: ListResponse<GetBankRegisterResponse>): ListResponse<BankRegisterType> {
    return {
        items: data.items.map(i => bankRegisterResponseToBankRegister(i)),
        total: data.total
    }
}
