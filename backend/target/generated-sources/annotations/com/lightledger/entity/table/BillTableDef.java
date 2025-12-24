package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class BillTableDef extends TableDef {

    public static final BillTableDef BILL = new BillTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn BILL_NO = new QueryColumn(this, "bill_no");

    public final QueryColumn STATUS = new QueryColumn(this, "status");

    public final QueryColumn DUE_DATE = new QueryColumn(this, "due_date");

    public final QueryColumn VENDOR_ID = new QueryColumn(this, "vendor_id");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn UPDATED_AT = new QueryColumn(this, "updated_at");

    public final QueryColumn UPDATED_BY = new QueryColumn(this, "updated_by");

    public final QueryColumn PAID_AMOUNT = new QueryColumn(this, "paid_amount");

    public final QueryColumn TOTAL_AMOUNT = new QueryColumn(this, "total_amount");

    public final QueryColumn UNPAID_AMOUNT = new QueryColumn(this, "unpaid_amount");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, BILL_NO, STATUS, DUE_DATE, VENDOR_ID, CREATED_AT, CREATED_BY, UPDATED_AT, UPDATED_BY, PAID_AMOUNT, TOTAL_AMOUNT, UNPAID_AMOUNT};

    public BillTableDef() {
        super("", "bills");
    }

    private BillTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public BillTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new BillTableDef("", "bills", alias));
    }

}
