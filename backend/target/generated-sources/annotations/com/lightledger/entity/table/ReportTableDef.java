package com.lightledger.entity.table;

import com.mybatisflex.core.query.QueryColumn;
import com.mybatisflex.core.table.TableDef;

// Auto generate by mybatis-flex, do not modify it.
public class ReportTableDef extends TableDef {

    public static final ReportTableDef REPORT = new ReportTableDef();

    public final QueryColumn ID = new QueryColumn(this, "id");

    public final QueryColumn NAME = new QueryColumn(this, "name");

    public final QueryColumn TYPE = new QueryColumn(this, "type");

    public final QueryColumn FORMAT = new QueryColumn(this, "format");

    public final QueryColumn CREATOR = new QueryColumn(this, "creator");

    public final QueryColumn FILE_PATH = new QueryColumn(this, "file_path");

    public final QueryColumn CREATED_AT = new QueryColumn(this, "created_at");

    public final QueryColumn CREATED_BY = new QueryColumn(this, "created_by");

    public final QueryColumn CREATE_TIME = new QueryColumn(this, "create_time");

    /**
     * 所有字段。
     */
    public final QueryColumn ALL_COLUMNS = new QueryColumn(this, "*");

    /**
     * 默认字段，不包含逻辑删除或者 large 等字段。
     */
    public final QueryColumn[] DEFAULT_COLUMNS = new QueryColumn[]{ID, NAME, TYPE, FORMAT, CREATOR, FILE_PATH, CREATED_AT, CREATED_BY, CREATE_TIME};

    public ReportTableDef() {
        super("", "reports");
    }

    private ReportTableDef(String schema, String name, String alisa) {
        super(schema, name, alisa);
    }

    public ReportTableDef as(String alias) {
        String key = getNameWithSchema() + "." + alias;
        return getCache(key, k -> new ReportTableDef("", "reports", alias));
    }

}
