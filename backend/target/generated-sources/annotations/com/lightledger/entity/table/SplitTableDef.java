package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class SplitTableDef extends TableDef {

    public static final SplitTableDef SPLIT = new SplitTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn DEBIT = new QueryColumn(this, "debit");

    public final QueryColumn AMOUNT = new QueryColumn(this, "amount");

    public final QueryColumn CREDIT = new QueryColumn(this, "credit");

    public final QueryColumn TAX_RATE = new QueryColumn(this, "tax_rate");

    public final QueryColumn ACCOUNT_ID = new QueryColumn(this, "account_id");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn DEPARTMENT = new QueryColumn(this, "department");

    public final QueryColumn DESCRIPTION = new QueryColumn(this, "description");

    public final QueryColumn TRANSACTION_ID = new QueryColumn(this, "transaction_id");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, DEBIT, AMOUNT, CREDIT, TAX_RATE, ACCOUNT_ID, CREATED_AT, CREATED_BY, DEPARTMENT, DESCRIPTION, TRANSACTION_ID};

    public SplitTableDef() {
        super("", "splits");
    }

    private SplitTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public SplitTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new SplitTableDef("", "splits", alias));
    }

}
