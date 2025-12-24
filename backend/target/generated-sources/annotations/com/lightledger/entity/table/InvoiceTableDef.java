package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class InvoiceTableDef extends TableDef {

    public static final InvoiceTableDef INVOICE = new InvoiceTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn STATUS = new QueryColumn(this, "status");

    public final QueryColumn DUE_DATE = new QueryColumn(this, "due_date");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn INVOICE_NO = new QueryColumn(this, "invoice_no");

    public final QueryColumn UPDATED_AT = new QueryColumn(this, "updated_at");

    public final QueryColumn UPDATED_BY = new QueryColumn(this, "updated_by");

    public final QueryColumn CUSTOMER_ID = new QueryColumn(this, "customer_id");

    public final QueryColumn PAID_AMOUNT = new QueryColumn(this, "paid_amount");

    public final QueryColumn INVOICE_DATE = new QueryColumn(this, "invoice_date");

    public final QueryColumn TOTAL_AMOUNT = new QueryColumn(this, "total_amount");

    public final QueryColumn UNPAID_AMOUNT = new QueryColumn(this, "unpaid_amount");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, STATUS, DUE_DATE, CREATED_AT, CREATED_BY, INVOICE_NO, UPDATED_AT, UPDATED_BY, CUSTOMER_ID, PAID_AMOUNT, INVOICE_DATE, TOTAL_AMOUNT, UNPAID_AMOUNT};

    public InvoiceTableDef() {
        super("", "invoices");
    }

    private InvoiceTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public InvoiceTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new InvoiceTableDef("", "invoices", alias));
    }

}
