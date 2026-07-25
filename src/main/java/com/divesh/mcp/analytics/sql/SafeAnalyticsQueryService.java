package com.divesh.mcp.analytics.sql;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.TupleElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Executes dynamically supplied analytics SQL after it passes
 * {@link SqlSafetyValidator}. Runs in a read-only transaction and caps the
 * result set, so even a validated query cannot mutate data or exhaust memory.
 */
@Service
public class SafeAnalyticsQueryService {

    private static final Logger log = LoggerFactory.getLogger(SafeAnalyticsQueryService.class);
    private static final int MAX_ROWS = 1_000;

    private final SqlSafetyValidator validator;
    private final EntityManager entityManager;

    public SafeAnalyticsQueryService(SqlSafetyValidator validator, EntityManager entityManager) {
        this.validator = validator;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> execute(String sql) {
        validator.validate(sql);
        log.debug("Executing validated analytics query (capped at {} rows)", MAX_ROWS);

        List<Tuple> rows = entityManager.createNativeQuery(sql, Tuple.class)
                .setMaxResults(MAX_ROWS)
                .getResultList();

        return rows.stream().map(SafeAnalyticsQueryService::toRow).toList();
    }

    private static Map<String, Object> toRow(Tuple tuple) {
        Map<String, Object> row = new LinkedHashMap<>();
        for (TupleElement<?> element : tuple.getElements()) {
            String alias = element.getAlias();
            row.put(alias, tuple.get(alias));
        }
        return row;
    }
}
