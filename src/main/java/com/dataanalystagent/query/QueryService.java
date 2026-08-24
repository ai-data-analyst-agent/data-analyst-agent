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
            Table Artist(ArtistId, Name)
            Table Album(AlbumId, Title, ArtistId)
            Table Track(TrackId, Name, AlbumId, GenreId, Milliseconds, UnitPrice)
            Table Genre(GenreId, Name)
            Table Customer(CustomerId, FirstName, LastName, Country, Email)
            Table Invoice(InvoiceId, CustomerId, InvoiceDate, Total)
            Table InvoiceLine(InvoiceLineId, InvoiceId, TrackId, UnitPrice, Quantity)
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
