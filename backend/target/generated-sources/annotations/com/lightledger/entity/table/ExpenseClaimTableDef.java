package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class ExpenseClaimTableDef extends TableDef {

    public static final ExpenseClaimTableDef EXPENSE_CLAIM = new ExpenseClaimTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn DATE = new QueryColumn(this, "date");

    public final QueryColumn TITLE = new QueryColumn(this, "title");

    public final QueryColumn AMOUNT = new QueryColumn(this, "amount");

    public final QueryColumn STATUS = new QueryColumn(this, "status");

    public final QueryColumn CLAIM_NO = new QueryColumn(this, "claim_no");

    public final QueryColumn APPROVER = new QueryColumn(this, "approver");

    public final QueryColumn EMPLOYEE = new QueryColumn(this, "employee");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn UPDATED_AT = new QueryColumn(this, "updated_at");

    public final QueryColumn UPDATED_BY = new QueryColumn(this, "updated_by");

    public final QueryColumn DEPARTMENT = new QueryColumn(this, "department");

    public final QueryColumn APPROVAL_DATE = new QueryColumn(this, "approval_date");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, DATE, TITLE, AMOUNT, STATUS, CLAIM_NO, APPROVER, EMPLOYEE, CREATED_AT, CREATED_BY, UPDATED_AT, UPDATED_BY, DEPARTMENT, APPROVAL_DATE};

    public ExpenseClaimTableDef() {
        super("", "expense_claims");
    }

    private ExpenseClaimTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public ExpenseClaimTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new ExpenseClaimTableDef("", "expense_claims", alias));
    }

}
