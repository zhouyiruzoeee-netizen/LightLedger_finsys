package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class ReconciliationTransactionTableDef extends TableDef {

    public static final ReconciliationTransactionTableDef RECONCILIATION_TRANSACTION = new ReconciliationTransactionTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn SPLIT_ID = new QueryColumn(this, "split_id");

    public final QueryColumn SELECTED = new QueryColumn(this, "selected");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn TRANSACTION_ID = new QueryColumn(this, "transaction_id");

    public final QueryColumn RECONCILIATION_ID = new QueryColumn(this, "reconciliation_id");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, SPLIT_ID, SELECTED, CREATED_AT, TRANSACTION_ID, RECONCILIATION_ID};

    public ReconciliationTransactionTableDef() {
        super("", "reconciliation_transactions");
    }

    private ReconciliationTransactionTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public ReconciliationTransactionTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new ReconciliationTransactionTableDef("", "reconciliation_transactions", alias));
    }

}
