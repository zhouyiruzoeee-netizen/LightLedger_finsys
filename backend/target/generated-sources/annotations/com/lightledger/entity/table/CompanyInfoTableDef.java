package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class CompanyInfoTableDef extends TableDef {

    public static final CompanyInfoTableDef COMPANY_INFO = new CompanyInfoTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn NAME = new QueryColumn(this, "name");

    public final QueryColumn SCALE = new QueryColumn(this, "scale");

    public final QueryColumn TAX_ID = new QueryColumn(this, "tax_id");

    public final QueryColumn ADDRESS = new QueryColumn(this, "address");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn UPDATED_AT = new QueryColumn(this, "updated_at");

    public final QueryColumn LEGAL_PERSON = new QueryColumn(this, "legal_person");

    public final QueryColumn CONTACT_PHONE = new QueryColumn(this, "contact_phone");

    public final QueryColumn REGISTERED_CAPITAL = new QueryColumn(this, "registered_capital");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, NAME, SCALE, TAX_ID, ADDRESS, CREATED_AT, UPDATED_AT, LEGAL_PERSON, CONTACT_PHONE, REGISTERED_CAPITAL};

    public CompanyInfoTableDef() {
        super("", "company_info");
    }

    private CompanyInfoTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public CompanyInfoTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new CompanyInfoTableDef("", "company_info", alias));
    }

}
