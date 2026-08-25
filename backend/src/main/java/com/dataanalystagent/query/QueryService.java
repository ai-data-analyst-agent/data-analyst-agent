package com.dataanalystagent.query;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.dataanalystagent.sql.SqlExecutor;

@Service
public class QueryService {

    // Placeholder schema context until SchemaService (data layer) is available.
    private static final String SCHEMA_CONTEXT = """
            Table artist(artist_id, name)
            Table album(album_id, title, artist_id)
            Table track(track_id, name, album_id, genre_id, media_type_id, milliseconds, unit_price)
            Table genre(genre_id, name)
            Table customer(customer_id, first_name, last_name, country, email)
            Table invoice(invoice_id, customer_id, invoice_date, total)
            Table invoice_line(invoice_line_id, invoice_id, track_id, unit_price, quantity)
            """;

    private static final String SYSTEM_PROMPT = """
            You are a PostgreSQL expert. Given a database schema and a question in natural language,
            write a single read-only SQL query (SELECT only) that answers the question.
            Reply with the SQL query only, no explanation, no markdown code fences.

            Schema:
            %s
            """.formatted(SCHEMA_CONTEXT);

    private final ChatClient chatClient;
    private final SqlExecutor sqlExecutor;

    public QueryService(ChatClient.Builder chatClientBuilder, SqlExecutor sqlExecutor) {
        this.chatClient = chatClientBuilder.build();
        this.sqlExecutor = sqlExecutor;
    }

    public QueryResult ask(String question) {
        String sql = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(question)
                .call()
                .content()
                .trim();

        List<Map<String, Object>> rows = sqlExecutor.execute(sql);
        return new QueryResult(sql, rows);
    }
}
