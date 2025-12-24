package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class ArCustomerTableDef extends TableDef {

    public static final ArCustomerTableDef AR_CUSTOMER = new ArCustomerTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn CODE = new QueryColumn(this, "code");

    public final QueryColumn NAME = new QueryColumn(this, "name");

    public final QueryColumn STATUS = new QueryColumn(this, "status");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn UPDATED_AT = new QueryColumn(this, "updated_at");

    public final QueryColumn UPDATED_BY = new QueryColumn(this, "updated_by");

    public final QueryColumn CONTACT_EMAIL = new QueryColumn(this, "contact_email");

    public final QueryColumn CONTACT_PHONE = new QueryColumn(this, "contact_phone");

    public final QueryColumn PAYMENT_TERMS = new QueryColumn(this, "payment_terms");

    public final QueryColumn CONTACT_PERSON = new QueryColumn(this, "contact_person");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, CODE, NAME, STATUS, CREATED_AT, CREATED_BY, UPDATED_AT, UPDATED_BY, CONTACT_EMAIL, CONTACT_PHONE, PAYMENT_TERMS, CONTACT_PERSON};

    public ArCustomerTableDef() {
        super("", "customers");
    }

    private ArCustomerTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public ArCustomerTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new ArCustomerTableDef("", "customers", alias));
    }

}
