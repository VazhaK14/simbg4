package apap.ti._6.simbg_2406495911_be.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

@Tag("integration")
class MutasiStokSchemaMigrationIntegrationTests {
    @Test
    void sequenceStartsAfterLargestExistingNumberAndIsNotReset() throws Exception {
        EmbeddedDatabase database = new EmbeddedDatabaseBuilder()
                .generateUniqueName(true)
                .setType(EmbeddedDatabaseType.H2)
                .build();
        try {
            JdbcTemplate jdbc = new JdbcTemplate(database);
            jdbc.execute("CREATE TABLE mutasi_stok (id VARCHAR(255) PRIMARY KEY)");
            jdbc.update("INSERT INTO mutasi_stok (id) VALUES ('MUT9999'), ('MUT10000')");

            InitializingBean migration = new MutasiStokSchemaMigration().initializeMutasiStokSchema(jdbc, "update");
            migration.afterPropertiesSet();
            assertEquals(10001L, jdbc.queryForObject("SELECT nextval('mutasi_stok_id_seq')", Long.class));

            migration.afterPropertiesSet();
            assertEquals(10002L, jdbc.queryForObject("SELECT nextval('mutasi_stok_id_seq')", Long.class));
            assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM mutasi_stok", Integer.class));
        } finally {
            database.shutdown();
        }
    }
}
