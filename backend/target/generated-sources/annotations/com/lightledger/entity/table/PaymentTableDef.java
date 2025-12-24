package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class PaymentTableDef extends TableDef {

    public static final PaymentTableDef PAYMENT = new PaymentTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn AMOUNT = new QueryColumn(this, "amount");

    public final QueryColumn STATUS = new QueryColumn(this, "status");

    public final QueryColumn ACCOUNT_ID = new QueryColumn(this, "account_id");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn INVOICE_ID = new QueryColumn(this, "invoice_id");

    public final QueryColumn PAYMENT_DATE = new QueryColumn(this, "payment_date");

    public final QueryColumn PAYMENT_METHOD = new QueryColumn(this, "payment_method");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, AMOUNT, STATUS, ACCOUNT_ID, CREATED_AT, CREATED_BY, INVOICE_ID, PAYMENT_DATE, PAYMENT_METHOD};

    public PaymentTableDef() {
        super("", "payments");
    }

    private PaymentTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public PaymentTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new PaymentTableDef("", "payments", alias));
    }

}
