package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class InvoiceLineItemTableDef extends TableDef {

    public static final InvoiceLineItemTableDef INVOICE_LINE_ITEM = new InvoiceLineItemTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn AMOUNT = new QueryColumn(this, "amount");

    public final QueryColumn QUANTITY = new QueryColumn(this, "quantity");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn INVOICE_ID = new QueryColumn(this, "invoice_id");

    public final QueryColumn UNIT_PRICE = new QueryColumn(this, "unit_price");

    public final QueryColumn ACCOUNT_CODE = new QueryColumn(this, "account_code");

    public final QueryColumn DESCRIPTION = new QueryColumn(this, "description");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, AMOUNT, QUANTITY, CREATED_AT, INVOICE_ID, UNIT_PRICE, ACCOUNT_CODE, DESCRIPTION};

    public InvoiceLineItemTableDef() {
        super("", "invoice_line_items");
    }

    private InvoiceLineItemTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public InvoiceLineItemTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new InvoiceLineItemTableDef("", "invoice_line_items", alias));
    }

}
