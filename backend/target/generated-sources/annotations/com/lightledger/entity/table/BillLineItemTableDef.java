package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class BillLineItemTableDef extends TableDef {

    public static final BillLineItemTableDef BILL_LINE_ITEM = new BillLineItemTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn AMOUNT = new QueryColumn(this, "amount");

    public final QueryColumn BILL_ID = new QueryColumn(this, "bill_id");

    public final QueryColumn QUANTITY = new QueryColumn(this, "quantity");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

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
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, AMOUNT, BILL_ID, QUANTITY, CREATED_AT, UNIT_PRICE, ACCOUNT_CODE, DESCRIPTION};

    public BillLineItemTableDef() {
        super("", "bill_line_items");
    }

    private BillLineItemTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public BillLineItemTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new BillLineItemTableDef("", "bill_line_items", alias));
    }

}
