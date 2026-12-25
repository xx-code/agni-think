export enum FundType {
    Emergency = "Emergency",
    Amortization = "Amortization",
    SinkingFund = "SinkingFund",
    ProjectTarget = "ProjectTarget",
    Opportunity = "Opportunity",
    SavingsGeneral = "SavingsGeneral"
}


export const FUND_TYPE_CONFIG: Record<FundType, string> = { 
    [FundType.Emergency]: 'Emergency', 
    [FundType.Amortization]: 'Amortization', 
    [FundType.SinkingFund]: 'SinkingFund', 
    [FundType.ProjectTarget]: 'ProjectTarget', 
    [FundType.Opportunity]: 'Opportunity', 
    [FundType.SavingsGeneral]: 'SavingsGeneral'
}

export const FUND_TYPE_LABEL: Record<FundType, string> = { 
    [FundType.Emergency]: "Fonds d'urgence", 
    [FundType.Amortization]: 'Amortissement', 
    [FundType.SinkingFund]: "Fonds d'amortissement", 
    [FundType.ProjectTarget]: 'Objectif de projet', 
    [FundType.Opportunity]: 'Opportunité', 
    [FundType.SavingsGeneral]: 'Épargne générale'
}

export const FUND_TYPE_CLASS: Record<FundType, string> = { 
    [FundType.Emergency]: 'text-error bg-error/10', 
    [FundType.Amortization]: 'text-warning bg-warning/10', 
    [FundType.SinkingFund]: 'text-warning bg-warning/10', 
    [FundType.ProjectTarget]: 'text-info bg-info/10', 
    [FundType.Opportunity]: 'text-success bg-success/10', 
    [FundType.SavingsGeneral]: 'text-primary bg-primary/10'
}

export const FUND_TYPE_ICON: Record<FundType, string> = { 
    [FundType.Emergency]: 'i-lucide-shield-alert', 
    [FundType.Amortization]: 'i-lucide-hammer', 
    [FundType.SinkingFund]: 'i-lucide-piggy-bank', 
    [FundType.ProjectTarget]: 'i-lucide-target', 
    [FundType.Opportunity]: 'i-lucide-trending-up', 
    [FundType.SavingsGeneral]: 'i-lucide-wallet'
}

export const FUND_TYPE_LIST: FundType[] = Object.values(FundType)

export const getLabelFundType = (type?: string): string => {
    if (!type) return 'Non spécifié'
    return FUND_TYPE_LABEL[type as FundType] ?? FUND_TYPE_CONFIG[type as FundType] ?? 'Non spécifié'
}

export const getClassFundType = (type?: string): string => {
    if (!type) return 'text-muted bg-elevated'
    return FUND_TYPE_CLASS[type as FundType] ?? 'text-muted bg-elevated'
}

export const getIconFundType = (type?: string): string => {
    if (!type) return 'i-lucide-circle-help'
    return FUND_TYPE_ICON[type as FundType] ?? 'i-lucide-circle-help'
}