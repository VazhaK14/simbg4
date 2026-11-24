package apap.ti._6.simbg_2406495911_be.services;

import apap.ti._6.simbg_2406495911_be.exceptions.SyncInProgressException;

import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

@Service
public class ReplicaSyncServiceImpl implements ReplicaSyncService {
    private static final Map<Replica, Integer> LOCK_IDS =
            Map.of(Replica.DAPUR, 1, Replica.BAHAN_BAKU, 2);

    private final Map<Replica, AtomicBoolean> running =
            Map.of(Replica.DAPUR, new AtomicBoolean(), Replica.BAHAN_BAKU, new AtomicBoolean());
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaction;

    public ReplicaSyncServiceImpl(
            JdbcTemplate jdbc, PlatformTransactionManager transactionManager) {
        this.jdbc = jdbc;
        this.transaction = new TransactionTemplate(transactionManager);
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public <T> T execute(Replica replica, Supplier<T> operation) {
        AtomicBoolean syncing = running.get(replica);
        if (!syncing.compareAndSet(false, true)) {
            throw new SyncInProgressException();
        }
        try {
            return transaction.execute(
                    status -> {
                        if (!acquireDatabaseLock(replica)) {
                            throw new SyncInProgressException();
                        }
                        return operation.get();
                    });
        } finally {
            syncing.set(false);
        }
    }

    private boolean acquireDatabaseLock(Replica replica) {
        return Boolean.TRUE.equals(
                jdbc.execute(
                        (ConnectionCallback<Boolean>)
                                connection -> {
                                    if (!"PostgreSQL"
                                            .equals(
                                                    connection
                                                            .getMetaData()
                                                            .getDatabaseProductName())) {
                                        return true;
                                    }
                                    // The lock is shared by application instances and released with
                                    // the
                                    // transaction.
                                    try (PreparedStatement statement =
                                            connection.prepareStatement(
                                                    "SELECT"
                                                        + " pg_try_advisory_xact_lock(240649591,"
                                                        + " ?)")) {
                                        statement.setInt(1, LOCK_IDS.get(replica));
                                        try (ResultSet result = statement.executeQuery()) {
                                            return result.next() && result.getBoolean(1);
                                        }
                                    }
                                }));
    }
}
