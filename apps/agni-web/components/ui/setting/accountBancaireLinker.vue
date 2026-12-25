<script setup lang="ts">
import { UBadge, UButton, USelectMenu } from '#components';
import { h } from 'vue';
import { usePlaidLink } from '@jcss/vue-plaid-link';
import type { TableColumn } from '@nuxt/ui';
import { listAccountsToListAccount } from '~/mappers/account';
import { listBankRegistersResponseToListBankRegisters } from '~/mappers/bankRegister';
import { bankRegisterResponseToBankRegister } from '~/mappers/bankRegister';
import { ApiLinkBuilder } from '~/utils/ApiLinkBuilder';
import { API_ROUTES } from '~/shared/routes';
import type { ListResponse } from '~/types/api';
import type { GetAccountResponse } from '~/types/api/account';
import type { GetBankRegisterResponse, UpdateBankRegisterRequest } from '~/types/api/bank-register';
import { BankRegisterStatusType } from '~/shared/constants/bankRegister';

type BankAccountRow = {
    bankAccountId: string
    bankName: string
    accountId?: string
}

type BankRow = {
    id: string
    institutionId: string
    name: string
    status: BankRegisterStatusType
    numAccount: number
    accounts: BankAccountRow[]
}

const toast = useToast()
const { start, stop } = useLoading()
const expanded = ref<Record<string, boolean>>({})

const { data: appAccounts } = useAsyncData("banking+app+accounts", async () => {
    const res = await ApiLinkBuilder
        .route<ListResponse<GetAccountResponse>>(API_ROUTES.ACCOUNTS.GET_ACCOUNTS)
        .query({ offset: 0, limit: 1, queryAll: true })
        .mapper(listAccountsToListAccount)
        .execute()
    return res.items
})

const { data, refresh } = useAsyncData("banking+all+register", async () => {
    const res = await ApiLinkBuilder
        .route<ListResponse<GetBankRegisterResponse>>(API_ROUTES.BANK_REGISTERS.GET_BANK_REGISTERS)
        .query({ offset: 0, limit: 1, queryAll: true })
        .mapper(listBankRegistersResponseToListBankRegisters)
        .execute()

    return res.items.map(i => ({
        id: i.id,
        institutionId: i.institutionId,
        name: i.title,
        status: i.status,
        numAccount: i.accounts.filter(a => !!a.accountId).length,
        accounts: i.accounts.map(a => ({
            bankAccountId: a.bankAccountId,
            bankName: a.bankName,
            accountId: a.accountId ?? undefined
        }))
    } satisfies BankRow))
})

const accountOptions = computed(() => {
    return  [
        { label: 'Aucun', value: undefined },
        ...(appAccounts.value?.map(a => ({ label: a.title, value: a.id })) ?? [])
    ]
})

const { isReady, createLink, createUpdateAccessLink, config } = useBankLinker(refresh)
const { open } = usePlaidLink(config)

async function forceInitTransaction(id: string) {
    try {
        start()
        await ApiLinkBuilder.route(API_ROUTES.BANK_REGISTERS.SYNC_BANK_TRANSACTIONS_BY_BANK_REGISTER)
        .params({ id })
        .execute()
        toast.add({
            title: "Transaction initialiser",
            color: 'success'
        })
    } catch (err) {
        console.log(err)
        alert(err)
    } finally {
        stop()
    }
}

async function reconnectBank(row: BankRow) {
    try {
        start()
        const register = await ApiLinkBuilder
            .route<GetBankRegisterResponse>(API_ROUTES.BANK_REGISTERS.GET_BANK_REGISTER_ACCESS_CODE)
            .params({ id: row.institutionId })
            .mapper(bankRegisterResponseToBankRegister)
            .execute()

        await createUpdateAccessLink(register.accessCode ?? '')
        if (isReady.value) {
            open()
        } else {
            // token set by createUpdateAccessLink; watch via config
            setTimeout(() => open(), 0)
        }
    } catch (err: any) {
        toast.add({ title: err?.error ?? 'Erreur', description: err?.message, color: 'error' })
    } finally {
        stop()
    }
}

async function persistAccounts(bankRegisterId: string, accounts: BankAccountRow[]) {
    await ApiLinkBuilder
        .route(API_ROUTES.BANK_REGISTERS.UPDATE_BANK_REGISTER)
        .params({ id: bankRegisterId })
        .body({
            accounts: accounts.map(a => ({
                accountId: a.accountId ?? null,
                bankName: a.bankName,
                bankAccountId: a.bankAccountId
            }))
        } as UpdateBankRegisterRequest)
        .execute()
}

function findAccount(registerId: string, bankAccountId: string) {
    const register = data.value?.find(r => r.id === registerId)
    if (!register) return null
    const index = register.accounts.findIndex(a => a.bankAccountId === bankAccountId)
    if (index < 0) return null
    return { register, index }
}

async function onChangeLinkedAccount(registerId: string, bankAccountId: string, newAccountId?: string) {
    const found = findAccount(registerId, bankAccountId)
    if (!found) return
    const { register, index } = found
    const previous = register.accounts[index]!.accountId
    register.accounts[index]!.accountId = newAccountId

    try {
        start()
        await persistAccounts(registerId, register.accounts)
        await ApiLinkBuilder.route(API_ROUTES.BANK_REGISTERS.SYNC_BANK_TRANSACTIONS).execute()
        await refresh()
    } catch (err: any) {
        register.accounts[index]!.accountId = previous
        toast.add({ title: err?.error, description: err?.message, color: 'error' })
    } finally {
        stop()
    }
}

function statusColor(status: BankRegisterStatusType): 'success' | 'warning' | 'error' {
    switch (status) {
        case BankRegisterStatusType.Active:
            return 'success'
        case BankRegisterStatusType.NeedAuth:
            return 'warning'
        case BankRegisterStatusType.UnActive:
            return 'error'
        default:
            return 'warning'
    }
}

function statusLabel(status: BankRegisterStatusType): string {
    switch (status) {
        case BankRegisterStatusType.Active:
            return 'Actif'
        case BankRegisterStatusType.NeedAuth:
            return 'Connexion requise'
        case BankRegisterStatusType.UnActive:
            return 'Inactif'
        default:
            return status
    }
}

const columns: TableColumn<BankRow>[] = [
    {
        id: 'expand',
        cell: ({ row }) =>
            h(UButton, {
                color: 'neutral',
                variant: 'ghost',
                icon: 'i-lucide-chevron-down',
                square: true,
                'aria-label': 'Expand',
                ui: { leadingIcon: [row.getIsExpanded() ? 'rotate-180' : '', 'transition-transform'].join(' ') },
                onClick: () => row.toggleExpanded()
            })
    },
    {
        accessorKey: 'name',
        header: 'Name',
    },
    {
        accessorKey: 'status',
        header: 'Statut',
        cell: ({ row }) => h(UBadge, { color: statusColor(row.original.status), variant: 'subtle' }, () => statusLabel(row.original.status))
    },
    {
        accessorKey: 'numAccount',
        header: 'Nombre de compte lié'
    },
    {
        accessorKey: 'id',
        header: '',
        cell: ({ row }) => h('div', { class: 'flex items-center gap-2' }, [
            row.original.status === BankRegisterStatusType.NeedAuth
                ? h(UButton, { size: 'xs', color: 'warning', onClick: () => { reconnectBank(row.original) } }, () => 'Reconnecter')
                : null,
            h(UButton, { size: 'xs', onClick: () => { forceInitTransaction(row.original.id) }  }, () => "Force Initializaiton transactions")
        ])
    },
]

onMounted(() => {
    createLink()
})
</script>

<template>
    <UiCard>
        <div class="space-y-6">
            <div class="flex items-end justify-between">
                <div>
                    <h2 class="text-2xl font-bold tracking-tight text-default">Compte bancaire linker</h2>
                    <p class="text-sm text-muted">Gestion des compte bancaire</p>
                </div>

                <div class="flex items-center space-x-2">
                    <UButton
                        v-if="isReady"
                        label="Connect Bank"
                        icon="i-lucide-plus"
                        size="md"
                        color="primary"
                        @click="open"
                    />
                </div>
            </div>

            <UTable
                :columns="columns"
                :data="data"
                v-model:expanded="expanded"
            >
                <template #expanded="{ row }">
                    <div class="space-y-2 py-2 pl-10">
                        <div
                            v-for="account in row.original.accounts"
                            :key="account.bankAccountId"
                            class="flex items-center gap-4 border-b border-muted py-2 last:border-none"
                        >
                            <span class="w-48 truncate text-sm font-medium">{{ account.bankName }}</span>

                            <USelectMenu
                                class="w-56"
                                :items="accountOptions"
                                value-key="value"
                                :model-value="account.accountId"
                                @update:model-value="(v: string | undefined) => onChangeLinkedAccount(row.original.id, account.bankAccountId, v)"
                            />
                        </div>

                        <p v-if="!row.original.accounts.length" class="text-sm text-dimmed">
                            Aucun compte bancaire pour cette institution.
                        </p>
                    </div>
                </template>
            </UTable>
        </div>
    </UiCard>
</template>


