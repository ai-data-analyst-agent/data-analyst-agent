package com.dataanalystagent.sql;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SqlExecutor {

    private static final Pattern SELECT_ONLY = Pattern.compile("^\\s*SELECT\\b", Pattern.CASE_INSENSITIVE);
    private static final int QUERY_TIMEOUT_SECONDS = 5;
    private static final int MAX_ROWS = 500;

    private final JdbcTemplate readOnlyJdbcTemplate;

    public SqlExecutor(JdbcTemplate readOnlyJdbcTemplate) {
        this.readOnlyJdbcTemplate = readOnlyJdbcTemplate;
    }

    public List<Map<String, Object>> execute(String sql) {
        if (!SELECT_ONLY.matcher(sql).find()) {
            throw new IllegalArgumentException("Only SELECT statements are allowed");
        }

        readOnlyJdbcTemplate.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
        readOnlyJdbcTemplate.setMaxRows(MAX_ROWS);
        return readOnlyJdbcTemplate.queryForList(sql);
    }
}
