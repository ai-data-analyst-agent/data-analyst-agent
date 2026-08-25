package com.dataanalystagent.sql;

import java.util.List;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.Statements;
import net.sf.jsqlparser.statement.select.Select;

@Component
@RequestScope
public class SqlQueryTool {

    private static final int QUERY_TIMEOUT_SECONDS = 5;
    private static final int MAX_ROWS = 500;

    private final JdbcTemplate readOnlyJdbcTemplate;

    private String lastSql;
    private List<Map<String, Object>> lastRows;
    private String lastRejectionReason;

    public SqlQueryTool(JdbcTemplate readOnlyJdbcTemplate) {
        this.readOnlyJdbcTemplate = readOnlyJdbcTemplate;
    }

    @Tool(description = "Execute a single read-only SQL SELECT query against the analytics database and return the resulting rows.")
    public List<Map<String, Object>> executeQuery(
            @ToolParam(description = "A single valid PostgreSQL SELECT statement") String sql) {
        try {
            validate(sql);
        } catch (IllegalArgumentException e) {
            this.lastRejectionReason = e.getMessage();
            throw e;
        }

        readOnlyJdbcTemplate.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
        readOnlyJdbcTemplate.setMaxRows(MAX_ROWS);
        List<Map<String, Object>> rows = readOnlyJdbcTemplate.queryForList(sql);

        this.lastSql = sql;
        this.lastRows = rows;
        return rows;
    }

    private void validate(String sql) {
        Statements statements;
        try {
            statements = CCJSqlParserUtil.parseStatements(sql);
        } catch (JSQLParserException e) {
            throw new IllegalArgumentException("Invalid SQL: " + e.getMessage());
        }

        if (statements.size() != 1) {
            throw new IllegalArgumentException("Only a single SQL statement is allowed");
        }

        Statement statement = statements.get(0);
        if (!(statement instanceof Select)) {
            throw new IllegalArgumentException("Only SELECT statements are allowed");
        }
    }

    public String getLastSql() {
        return lastSql;
    }

    public List<Map<String, Object>> getLastRows() {
        return lastRows;
    }

    public String getLastRejectionReason() {
        return lastRejectionReason;
    }
}
