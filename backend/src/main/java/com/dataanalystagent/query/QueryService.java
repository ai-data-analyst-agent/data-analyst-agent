package com.dataanalystagent.query;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.dataanalystagent.sql.SqlQueryTool;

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
            You are a PostgreSQL expert analyzing a database on behalf of the user.
            Use the executeQuery tool to run a single read-only SQL SELECT query that answers the question.
            Call the tool exactly once with your best query.
            Always use single quotes for string literals (e.g. WHERE name = 'Rock'), never double quotes.

            Schema:
            %s
            """.formatted(SCHEMA_CONTEXT);

    private final ChatClient chatClient;
    private final SqlQueryTool sqlQueryTool;

    public QueryService(ChatClient.Builder chatClientBuilder, SqlQueryTool sqlQueryTool) {
        this.chatClient = chatClientBuilder.build();
        this.sqlQueryTool = sqlQueryTool;
    }

    public QueryResult ask(String question) {
        chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(question)
                .tools(sqlQueryTool)
                .call()
                .content();

        if (sqlQueryTool.getLastSql() == null) {
            String reason = sqlQueryTool.getLastRejectionReason();
            throw new IllegalStateException(reason != null
                    ? "The model could not produce a valid query: " + reason
                    : "The model did not run any SQL query for this question");
        }

        return new QueryResult(sqlQueryTool.getLastSql(), sqlQueryTool.getLastRows());
    }
}
