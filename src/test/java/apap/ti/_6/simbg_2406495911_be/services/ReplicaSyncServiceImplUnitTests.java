package apap.ti._6.simbg_2406495911_be.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import apap.ti._6.simbg_2406495911_be.exceptions.SyncInProgressException;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

class ReplicaSyncServiceImplUnitTests {

    @Test
    void databaseLockFailureRollsBackAndAllowsTheNextAttempt() throws Exception {
        JdbcTemplate jdbc = mock(JdbcTemplate.class);
        PlatformTransactionManager transaction = mock(PlatformTransactionManager.class);
        SimpleTransactionStatus blocked = new SimpleTransactionStatus();
        SimpleTransactionStatus available = new SimpleTransactionStatus();
        when(transaction.getTransaction(any())).thenReturn(blocked, available);
        Connection connection = mock(Connection.class);
        DatabaseMetaData metadata = mock(DatabaseMetaData.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet result = mock(ResultSet.class);
        when(jdbc.execute(org.mockito.ArgumentMatchers.<ConnectionCallback<Boolean>>any()))
                .thenAnswer(call -> call.<ConnectionCallback<Boolean>>getArgument(0).doInConnection(connection));
        when(connection.getMetaData()).thenReturn(metadata);
        when(metadata.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(result);
        when(result.next()).thenReturn(true);
        when(result.getBoolean(1)).thenReturn(false, true);
        ReplicaSyncService service = new ReplicaSyncServiceImpl(jdbc, transaction);

        assertThrows(SyncInProgressException.class,
                () -> service.execute(ReplicaSyncService.Replica.DAPUR, () -> fail("Operation started without a lock")));
        assertEquals("done", service.execute(ReplicaSyncService.Replica.DAPUR, () -> "done"));

        verify(transaction).rollback(blocked);
        verify(transaction).commit(available);
        verify(statement, times(2)).setInt(1, 1);
    }
}
