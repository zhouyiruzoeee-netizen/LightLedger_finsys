package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class TransactionTableDef extends TableDef {

    public static final TransactionTableDef TRANSACTION = new TransactionTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn DATE = new QueryColumn(this, "date");

    public final QueryColumn STATUS = new QueryColumn(this, "status");

    public final QueryColumn CURRENCY = new QueryColumn(this, "currency");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn REFERENCE = new QueryColumn(this, "reference");

    public final QueryColumn UPDATED_AT = new QueryColumn(this, "updated_at");

    public final QueryColumn UPDATED_BY = new QueryColumn(this, "updated_by");

    public final QueryColumn DESCRIPTION = new QueryColumn(this, "description");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, DATE, STATUS, CURRENCY, CREATED_AT, CREATED_BY, REFERENCE, UPDATED_AT, UPDATED_BY, DESCRIPTION};

    public TransactionTableDef() {
        super("", "transactions");
    }

    private TransactionTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public TransactionTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new TransactionTableDef("", "transactions", alias));
    }

}
