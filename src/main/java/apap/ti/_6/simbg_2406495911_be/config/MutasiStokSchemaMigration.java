package apap.ti._6.simbg_2406495911_be.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration(proxyBeanMethods = false)
public class MutasiStokSchemaMigration {
    private static final String POSTGRESQL_MIGRATION = """
            DO $migration$
            DECLARE
                next_number bigint;
            BEGIN
                -- Serialize initialization when several application instances start together.
                PERFORM pg_advisory_xact_lock(2406495911);
                IF to_regclass('mutasi_stok_id_seq') IS NULL THEN
                    LOCK TABLE mutasi_stok IN SHARE ROW EXCLUSIVE MODE;
                    SELECT COALESCE(MAX(CAST(SUBSTRING(id FROM 4) AS bigint)), 0) + 1
                        INTO next_number
                        FROM mutasi_stok
                        WHERE id ~ '^MUT[0-9]+$';
                    EXECUTE 'CREATE SEQUENCE mutasi_stok_id_seq START WITH ' || next_number;
                END IF;
                IF %s AND EXISTS (
                    SELECT 1 FROM pg_constraint
                    WHERE conrelid = to_regclass('mutasi_stok')
                      AND conname = 'mutasi_stok_alasan_check'
                      AND contype = 'c'
                      AND strpos(pg_get_constraintdef(oid), 'PEMAKAIAN') = 0
                ) THEN
                    ALTER TABLE mutasi_stok
                        DROP CONSTRAINT mutasi_stok_alasan_check,
                        ADD CONSTRAINT mutasi_stok_alasan_check CHECK (
                            alasan IN ('PENERIMAAN', 'PENYESUAIAN', 'KADALUWARSA', 'PEMAKAIAN'));
                END IF;
            END;
            $migration$;
            """;

    private static final String H2_MIGRATION = """
            CREATE SEQUENCE IF NOT EXISTS mutasi_stok_id_seq START WITH (
                SELECT COALESCE(MAX(CAST(SUBSTRING(id, 4) AS bigint)), 0) + 1
                FROM mutasi_stok
                WHERE REGEXP_LIKE(id, '^MUT[0-9]+$')
            )
            """;

    @Bean
    @DependsOn("entityManagerFactory")
    InitializingBean initializeMutasiStokSchema(
            JdbcTemplate jdbcTemplate, @Value("${spring.jpa.hibernate.ddl-auto:none}") String ddlAuto) {
        return () -> jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
            String database = connection.getMetaData().getDatabaseProductName();
            String migration = switch (database) {
                case "PostgreSQL" -> POSTGRESQL_MIGRATION.formatted("update".equals(ddlAuto));
                case "H2" -> H2_MIGRATION;
                default -> throw new IllegalStateException("Database mutasi stok tidak didukung: " + database);
            };
            try (var statement = connection.createStatement()) {
                statement.execute(migration);
            }
            return null;
        });
    }
}
