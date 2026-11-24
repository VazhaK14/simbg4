package apap.ti._6.simbg_2406495911_be.services;

import java.util.function.Supplier;

public interface ReplicaSyncService {
    enum Replica {
        DAPUR,
        BAHAN_BAKU
    }

    <T> T execute(Replica replica, Supplier<T> operation);
}
