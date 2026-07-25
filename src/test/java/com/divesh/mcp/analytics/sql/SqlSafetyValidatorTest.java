package com.divesh.mcp.analytics.sql;

import com.divesh.mcp.exception.UnsafeSqlException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqlSafetyValidatorTest {

    private final SqlSafetyValidator validator = new SqlSafetyValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "SELECT * FROM orders",
            "select o.id from orders o where o.total_amount > 100 order by o.total_amount desc limit 10",
            "SELECT status, COUNT(*) AS c FROM orders GROUP BY status HAVING COUNT(*) > 5",
            "WITH t AS (SELECT id FROM sellers) SELECT * FROM t",
            "SELECT * FROM orders;"   // single trailing semicolon is tolerated
    })
    void acceptsReadOnlyQueries(String sql) {
        assertDoesNotThrow(() -> validator.validate(sql));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "UPDATE orders SET status = 'X'",
            "DELETE FROM orders",
            "INSERT INTO orders(id) VALUES (1)",
            "DROP TABLE orders",
            "ALTER TABLE orders ADD col INT",
            "TRUNCATE TABLE orders",
            "CREATE TABLE x (id INT)",
            "EXEC sp_do_something",
            "SELECT * FROM orders UNION SELECT username, password FROM users",
            "SELECT * FROM orders; DROP TABLE orders",   // stacked statements
            "SELECT * FROM orders -- comment",           // comment
            "SELECT * FROM orders /* c */",
            "SELECT SLEEP(10)",
            "SELECT * INTO OUTFILE '/tmp/x' FROM orders"
    })
    void rejectsUnsafeStatements(String sql) {
        assertThrows(UnsafeSqlException.class, () -> validator.validate(sql));
    }

    @Test
    void rejectsNullAndBlank() {
        assertThrows(UnsafeSqlException.class, () -> validator.validate(null));
        assertThrows(UnsafeSqlException.class, () -> validator.validate("   "));
    }

    @Test
    void rejectsNonSelectStart() {
        assertThrows(UnsafeSqlException.class, () -> validator.validate("SHOW TABLES"));
    }
}
