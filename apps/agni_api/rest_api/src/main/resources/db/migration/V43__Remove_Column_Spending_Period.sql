ALTER TABLE spending_periods
DROP COLUMN IF EXISTS close_balance,
    DROP COLUMN IF EXISTS saving_rate_target,
    DROP COLUMN IF EXISTS state,
    DROP COLUMN IF EXISTS forcast_snapshot,
    DROP COLUMN IF EXISTS schedule_incomes_selected,
    DROP COLUMN IF EXISTS schedule_expenses_selected,
    DROP COLUMN IF EXISTS budgets_selected,
    DROP COLUMN IF EXISTS wishlist_item_selected;