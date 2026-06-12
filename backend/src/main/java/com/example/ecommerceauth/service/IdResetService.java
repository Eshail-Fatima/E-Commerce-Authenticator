package com.example.ecommerceauth.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

@Service
public class IdResetService {

    private static final Set<String> ALLOWED_TABLES = Set.of(
            "users",
            "cart",
            "wishlist",
            "orders",
            "order_items",
            "orders_items",
            "products",
            "shop",
            "review"
    );

    private static final Set<String> ALLOWED_COLUMNS = Set.of("id");

    private static final Map<String, Set<String>> ALLOWED_FK_COLUMNS = Map.of(
            "shop", Set.of("owner_id"),
            "cart", Set.of("user_id", "product_id"),
            "wishlist", Set.of("product_id"),
            "orders", Set.of("users_id"),
            "order_items", Set.of("product_id"),
            "products", Set.of("shop_id"),
            "review", Set.of("product_id")
    );

    private final JdbcTemplate jdbcTemplate;

    public IdResetService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public static class ForeignKeyRef {
        private final String tableName;
        private final String columnName;

        public ForeignKeyRef(String tableName, String columnName) {
            this.tableName = tableName;
            this.columnName = columnName;
        }

        public String getTableName() { return tableName; }
        public String getColumnName() { return columnName; }
    }

    public void resetAutoIncrement(String tableName) {
        validateTable(tableName);

        Long maxId = jdbcTemplate.queryForObject(
                "SELECT COALESCE(MAX(id), 0) FROM " + tableName,
                Long.class
        );

        long nextValue = maxId == null || maxId == 0 ? 1 : maxId + 1;
        jdbcTemplate.execute("ALTER TABLE " + tableName + " AUTO_INCREMENT = " + nextValue);
    }

    @org.springframework.transaction.annotation.Transactional
    public void resequenceTable(String tableName, String idColumnName, java.util.List<ForeignKeyRef> fkRefs) {
        validateTable(tableName);
        validateIdColumn(idColumnName);

        if (fkRefs != null) {
            fkRefs.forEach(this::validateFkRef);
        }

        java.util.List<Long> ids = jdbcTemplate.queryForList(
                "SELECT " + idColumnName + " FROM " + tableName + " ORDER BY " + idColumnName + " ASC",
                Long.class
        );

        jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 0");

        try {
            long newId = 1;
            for (Long oldId : ids) {
                if (oldId != newId) {
                    if (fkRefs != null) {
                        for (ForeignKeyRef fk : fkRefs) {
                            jdbcTemplate.update(
                                    "UPDATE " + fk.getTableName() + " SET " + fk.getColumnName() + " = ? WHERE " + fk.getColumnName() + " = ?",
                                    newId, oldId
                            );
                        }
                    }

                    jdbcTemplate.update(
                            "UPDATE " + tableName + " SET " + idColumnName + " = ? WHERE " + idColumnName + " = ?",
                            newId, oldId
                    );
                }
                newId++;
            }

            jdbcTemplate.execute("ALTER TABLE " + tableName + " AUTO_INCREMENT = " + newId);
        } finally {
            jdbcTemplate.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    private void validateTable(String tableName) {
        if (!ALLOWED_TABLES.contains(tableName)) {
            throw new IllegalArgumentException("Unsupported table: " + tableName);
        }
    }

    private void validateIdColumn(String columnName) {
        if (!ALLOWED_COLUMNS.contains(columnName)) {
            throw new IllegalArgumentException("Unsupported id column: " + columnName);
        }
    }

    private void validateFkRef(ForeignKeyRef fkRef) {
        if (fkRef == null) {
            throw new IllegalArgumentException("Foreign key reference cannot be null");
        }

        validateTable(fkRef.getTableName());

        Set<String> allowedColumns = ALLOWED_FK_COLUMNS.getOrDefault(fkRef.getTableName(), Set.of());
        if (!allowedColumns.contains(fkRef.getColumnName())) {
            throw new IllegalArgumentException(
                    "Unsupported foreign key column for " + fkRef.getTableName() + ": " + fkRef.getColumnName()
            );
        }
    }
}
