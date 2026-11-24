package apap.ti._6.simbg_2406495911_be.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration(proxyBeanMethods = false)
class PemakaianBahanSchemaMigration {
    private static final String POSTGRES_SEQUENCE = """
            DO $migration$
            DECLARE next_number bigint;
            BEGIN
                PERFORM pg_advisory_xact_lock(2406495930);
                IF to_regclass('%1$s') IS NULL THEN
                    LOCK TABLE %2$s IN SHARE ROW EXCLUSIVE MODE;
                    SELECT COALESCE(MAX(CAST(SUBSTRING(id FROM 4) AS bigint)), 0) + 1
                        INTO next_number FROM %2$s WHERE id ~ '^%3$s[0-9]+$';
                    EXECUTE 'CREATE SEQUENCE %1$s START WITH ' || next_number;
                END IF;
            END;
            $migration$;
            """;
    private static final String H2_SEQUENCE = """
            CREATE SEQUENCE IF NOT EXISTS %s START WITH (
                SELECT COALESCE(MAX(CAST(SUBSTRING(id, 4) AS bigint)), 0) + 1
                FROM %s WHERE REGEXP_LIKE(id, '^%s[0-9]+$')
            )
            """;

    @Bean
    @DependsOn("entityManagerFactory")
    InitializingBean initializePemakaianBahanSequences(JdbcTemplate jdbcTemplate) {
        return () -> jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            String database = connection.getMetaData().getDatabaseProductName();
            String sql = switch (database) {
                case "PostgreSQL" -> POSTGRES_SEQUENCE;
                case "H2" -> H2_SEQUENCE;
                default -> throw new IllegalStateException("Database pemakaian bahan tidak didukung: " + database);
            };
            try (var statement = connection.createStatement()) {
                statement.execute(sql.formatted("pemakaian_bahan_id_seq", "pemakaian_bahan", "PMK"));
                statement.execute(sql.formatted(
                        "detail_pemakaian_bahan_id_seq", "detail_pemakaian_bahan", "DPM"));
            }
            return null;
        });
    }
}
