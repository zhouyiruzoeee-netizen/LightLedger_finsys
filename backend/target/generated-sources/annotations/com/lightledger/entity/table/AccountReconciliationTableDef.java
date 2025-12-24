package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class AccountReconciliationTableDef extends TableDef {

    public static final AccountReconciliationTableDef ACCOUNT_RECONCILIATION = new AccountReconciliationTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn STATUS = new QueryColumn(this, "status");

    public final QueryColumn ACCOUNT_ID = new QueryColumn(this, "account_id");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn UPDATED_AT = new QueryColumn(this, "updated_at");

    public final QueryColumn UPDATED_BY = new QueryColumn(this, "updated_by");

    public final QueryColumn DIFFERENCE = new QueryColumn(this, "difference");

    public final QueryColumn ENDING_BALANCE = new QueryColumn(this, "ending_balance");

    public final QueryColumn RECONCILE_DATE = new QueryColumn(this, "reconcile_date");

    public final QueryColumn BEGINNING_BALANCE = new QueryColumn(this, "beginning_balance");

    public final QueryColumn CALCULATED_BALANCE = new QueryColumn(this, "calculated_balance");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, STATUS, ACCOUNT_ID, CREATED_AT, CREATED_BY, UPDATED_AT, UPDATED_BY, DIFFERENCE, ENDING_BALANCE, RECONCILE_DATE, BEGINNING_BALANCE, CALCULATED_BALANCE};

    public AccountReconciliationTableDef() {
        super("", "account_reconciliations");
    }

    private AccountReconciliationTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public AccountReconciliationTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new AccountReconciliationTableDef("", "account_reconciliations", alias));
    }

}
