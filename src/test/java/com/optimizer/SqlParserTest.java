package com.optimizer;

import com.optimizer.util.SqlParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SqlParserTest {

    @Test
    void parsesSimpleWhereClause() {
        String sql = "SELECT * FROM orders WHERE customer_id = 102 AND order_date > '2026-01-01';";
        SqlParser.ParsedQuery parsed = SqlParser.parse(sql);

        assertTrue(parsed.tables.contains("orders"));
        assertTrue(parsed.whereColumns.contains("customer_id"));
        assertTrue(parsed.whereColumns.contains("order_date"));
        assertTrue(parsed.selectStar);
        assertFalse(parsed.hasLimit);
    }

    @Test
    void parsesJoinColumns() {
        String sql = "SELECT o.id, c.name FROM orders o " +
                "JOIN customers c ON o.customer_id = c.id " +
                "WHERE c.country = 'US' LIMIT 50;";
        SqlParser.ParsedQuery parsed = SqlParser.parse(sql);

        assertTrue(parsed.tables.contains("orders"));
        assertTrue(parsed.tables.contains("customers"));
        assertTrue(parsed.joinColumns.contains("customer_id") || parsed.joinColumns.contains("id"));
        assertTrue(parsed.whereColumns.contains("country"));
        assertTrue(parsed.hasLimit);
        assertFalse(parsed.selectStar);
    }

    @Test
    void detectsLeadingWildcardLike() {
        String sql = "SELECT * FROM customers WHERE name LIKE '%smith%';";
        SqlParser.ParsedQuery parsed = SqlParser.parse(sql);
        assertTrue(parsed.hasLeadingWildcardLike);
    }

    @Test
    void parsesOrderByColumns() {
        String sql = "SELECT * FROM orders ORDER BY order_date DESC LIMIT 10;";
        SqlParser.ParsedQuery parsed = SqlParser.parse(sql);
        assertTrue(parsed.orderByColumns.contains("order_date"));
    }
}
