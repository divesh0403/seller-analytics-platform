package com.divesh.mcp.analytics.sql;

import com.divesh.mcp.exception.UnsafeSqlException;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Allow-list validator for dynamically supplied analytics SQL. A statement is
 * accepted only if it is a single read query (starts with SELECT or WITH) and
 * contains none of the forbidden keywords, comments, or statement separators.
 *
 * <p>Read-only clauses (GROUP BY / ORDER BY / HAVING / LIMIT) are implicitly
 * allowed because they only appear inside an accepted SELECT/WITH statement.
 */
@Component
public class SqlSafetyValidator {

    private static final Pattern STARTS_WITH_READ = Pattern.compile("^(SELECT|WITH)\\b");

    /** Destructive DDL/DML, procedural, injection and DoS keywords. */
    private static final Set<String> FORBIDDEN = Set.of(
            "INSERT", "UPDATE", "DELETE", "DROP", "ALTER", "TRUNCATE", "CREATE",
            "EXEC", "EXECUTE", "GRANT", "REVOKE", "MERGE", "CALL", "REPLACE",
            "RENAME", "LOCK", "UNLOCK", "USE", "INTO", "UNION", "SET",
            "SLEEP", "BENCHMARK", "LOAD_FILE", "OUTFILE", "DUMPFILE");

    /**
     * Validates the given SQL, throwing {@link UnsafeSqlException} with a
     * descriptive message if it is not a safe, single read-only statement.
     */
    public void validate(String sql) {
        if (sql == null || sql.isBlank()) {
            throw new UnsafeSqlException("SQL must not be empty");
        }

        String statement = stripTrailingSemicolon(sql.strip());

        if (statement.contains(";")) {
            throw new UnsafeSqlException("Multiple SQL statements are not allowed");
        }
        if (statement.contains("--") || statement.contains("/*") || statement.contains("#")) {
            throw new UnsafeSqlException("SQL comments are not allowed");
        }

        String upper = statement.toUpperCase(Locale.ROOT);

        if (!STARTS_WITH_READ.matcher(upper).find()) {
            throw new UnsafeSqlException("Only read-only SELECT or WITH queries are allowed");
        }

        for (String keyword : FORBIDDEN) {
            if (containsWord(upper, keyword)) {
                throw new UnsafeSqlException("Disallowed SQL keyword: " + keyword);
            }
        }
    }

    private static String stripTrailingSemicolon(String s) {
        return s.endsWith(";") ? s.substring(0, s.length() - 1).strip() : s;
    }

    private static boolean containsWord(String haystackUpper, String word) {
        return Pattern.compile("\\b" + word + "\\b").matcher(haystackUpper).find();
    }
}
