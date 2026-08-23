package com.optimizer.util;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight regex/tokenizer based SQL parser.
 * Not a full grammar parser (no external dependency needed) but robust enough
 * to extract tables, WHERE-clause columns, JOIN columns and ORDER BY columns
 * for single/multi-table SELECT statements.
 */
public class SqlParser {

    private static final Pattern FROM_PATTERN =
            Pattern.compile("FROM\\s+([a-zA-Z0-9_\\.]+)(?:\\s+(?:AS\\s+)?([a-zA-Z0-9_]+))?", Pattern.CASE_INSENSITIVE);

    private static final Pattern JOIN_PATTERN =
            Pattern.compile("JOIN\\s+([a-zA-Z0-9_\\.]+)(?:\\s+(?:AS\\s+)?([a-zA-Z0-9_]+))?\\s+ON\\s+(.+?)(?=(JOIN|WHERE|GROUP BY|ORDER BY|LIMIT|$))",
                    Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private static final Pattern WHERE_PATTERN =
            Pattern.compile("WHERE\\s+(.+?)(?=(GROUP BY|ORDER BY|LIMIT|$))", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private static final Pattern ORDER_BY_PATTERN =
            Pattern.compile("ORDER BY\\s+(.+?)(?=(LIMIT|$))", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private static final Pattern COLUMN_COMPARISON_PATTERN =
            Pattern.compile("([a-zA-Z0-9_]+\\.)?([a-zA-Z0-9_]+)\\s*(=|>|<|>=|<=|<>|!=|LIKE|IN|BETWEEN)",
                    Pattern.CASE_INSENSITIVE);

    private static final Set<String> SQL_KEYWORDS = Set.of(
            "AND", "OR", "NOT", "NULL", "IS", "IN", "LIKE", "BETWEEN", "SELECT", "FROM",
            "WHERE", "GROUP", "ORDER", "BY", "LIMIT", "AS", "ON", "JOIN", "INNER", "LEFT",
            "RIGHT", "OUTER", "HAVING", "DISTINCT", "TRUE", "FALSE"
    );

    public static class ParsedQuery {
        public List<String> tables = new ArrayList<>();
        public List<String> whereColumns = new ArrayList<>();
        public List<String> joinColumns = new ArrayList<>();
        public List<String> orderByColumns = new ArrayList<>();
        public boolean selectStar = false;
        public boolean hasLimit = false;
        public boolean hasLeadingWildcardLike = false;
    }

    public static ParsedQuery parse(String sql) {
        ParsedQuery result = new ParsedQuery();
        String cleaned = sql.trim().replaceAll("\\s+", " ");

        if (Pattern.compile("SELECT\\s+\\*", Pattern.CASE_INSENSITIVE).matcher(cleaned).find()) {
            result.selectStar = true;
        }
        result.hasLimit = Pattern.compile("\\bLIMIT\\b", Pattern.CASE_INSENSITIVE).matcher(cleaned).find();

        // Tables from FROM
        Matcher fromMatcher = FROM_PATTERN.matcher(cleaned);
        if (fromMatcher.find()) {
            result.tables.add(fromMatcher.group(1).toLowerCase());
        }

        // Tables + join columns from JOIN
        Matcher joinMatcher = JOIN_PATTERN.matcher(cleaned);
        while (joinMatcher.find()) {
            result.tables.add(joinMatcher.group(1).toLowerCase());
            String onClause = joinMatcher.group(3);
            extractColumns(onClause, result.joinColumns);
        }

        // WHERE columns
        Matcher whereMatcher = WHERE_PATTERN.matcher(cleaned);
        if (whereMatcher.find()) {
            String whereClause = whereMatcher.group(1);
            extractColumns(whereClause, result.whereColumns);
            if (Pattern.compile("LIKE\\s+'%", Pattern.CASE_INSENSITIVE).matcher(whereClause).find()) {
                result.hasLeadingWildcardLike = true;
            }
        }

        // ORDER BY columns
        Matcher orderMatcher = ORDER_BY_PATTERN.matcher(cleaned);
        if (orderMatcher.find()) {
            String orderClause = orderMatcher.group(1);
            for (String part : orderClause.split(",")) {
                String col = part.trim().split("\\s+")[0];
                col = stripAlias(col);
                if (!col.isEmpty() && !SQL_KEYWORDS.contains(col.toUpperCase())) {
                    result.orderByColumns.add(col.toLowerCase());
                }
            }
        }

        // dedupe while preserving order
        result.tables = dedupe(result.tables);
        result.whereColumns = dedupe(result.whereColumns);
        result.joinColumns = dedupe(result.joinColumns);
        result.orderByColumns = dedupe(result.orderByColumns);

        return result;
    }

    private static void extractColumns(String clause, List<String> target) {
        Matcher m = COLUMN_COMPARISON_PATTERN.matcher(clause);
        while (m.find()) {
            String col = m.group(2);
            if (col != null && !SQL_KEYWORDS.contains(col.toUpperCase())) {
                target.add(col.toLowerCase());
            }
        }
    }

    private static String stripAlias(String col) {
        int dot = col.indexOf('.');
        return dot >= 0 ? col.substring(dot + 1) : col;
    }

    private static List<String> dedupe(List<String> list) {
        return new ArrayList<>(new LinkedHashSet<>(list));
    }
}
