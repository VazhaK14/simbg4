package apap.ti._6.simbg_2406495911_be.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Statement;

@Configuration(proxyBeanMethods = false)
class BahanBakuSchemaMigration {
    private static final String POSTGRESQL_MIGRATION = """
            DO $migration$
            DECLARE
                table_name text;
                constraint_name text;
            BEGIN
                PERFORM pg_advisory_xact_lock(2406495907);
                FOREACH table_name IN ARRAY ARRAY['bahan_baku', 'detail_pemakaian_bahan'] LOOP
                    constraint_name := table_name || '_satuan_check';
                    IF EXISTS (
                        SELECT 1 FROM pg_constraint
                        WHERE conrelid = to_regclass(table_name) AND conname = constraint_name
                            AND contype = 'c' AND strpos(pg_get_constraintdef(oid), 'GRAM') = 0
                    ) THEN
                        EXECUTE format(
                            'ALTER TABLE %I DROP CONSTRAINT %I, ADD CONSTRAINT %I CHECK (satuan IN '
                            || '(''KG'', ''LITER'', ''PCS'', ''PACK'', ''GRAM'', ''MILILITER'', ''BUTIR'', ''BUNGKUS''))',
                            table_name, constraint_name, constraint_name);
                    END IF;
                END LOOP;
            END;
            $migration$;
            """;

    @Bean
    @DependsOn("entityManagerFactory")
    InitializingBean initializeBahanBakuSatuan(
            JdbcTemplate jdbcTemplate, @Value("${spring.jpa.hibernate.ddl-auto:none}") String ddlAuto) {
        return () -> {
            if ("update".equals(ddlAuto)) {
                jdbcTemplate.execute((ConnectionCallback<Void>) connection -> {
                    if ("PostgreSQL".equals(connection.getMetaData().getDatabaseProductName())) {
                        try (Statement statement = connection.createStatement()) {
                            statement.execute(POSTGRESQL_MIGRATION);
                        }
                    }
                    return null;
                });
            }
        };
    }
}
