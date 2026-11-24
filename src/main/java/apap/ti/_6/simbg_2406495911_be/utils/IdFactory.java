package apap.ti._6.simbg_2406495911_be.utils;

import apap.ti._6.simbg_2406495911_be.enums.TipeModel;

import java.util.EnumMap;
import java.util.Map;

public class IdFactory {
    private static final Map<TipeModel, Long> LAST_GENERATED_COUNTER =
            new EnumMap<>(TipeModel.class);

    public static String generateId(TipeModel tipe, long counter) {

        if (tipe == null) {
            throw new IllegalArgumentException("ID type cannot be null");
        }

        String result =
                switch (tipe) {
                    case DAPUR -> String.format("DPR%04d", counter);
                    case BAHAN_BAKU -> String.format("BAH%04d", counter);
                    case PEMASOK -> String.format("SUP%04d", counter);
                    case PESANAN_PEMBELIAN -> String.format("PO%04d", counter);
                    case DETAIL_PESANAN_PEMBELIAN -> String.format("DPO%04d", counter);
                    case PENERIMAAN_BARANG -> String.format("RCV%04d", counter);
                    case DETAIL_PENERIMAAN_BARANG -> String.format("DTR%04d", counter);
                    case BATCH_PERSEDIAAN -> String.format("BAT%04d", counter);
                    case MUTASI_STOK -> String.format("MUT%04d", counter);
                    case PEMAKAIAN_BAHAN -> String.format("PMK%04d", counter);
                    case DETAIL_PEMAKAIAN_BAHAN -> String.format("DPM%04d", counter);
                    default -> "Tipe tidak valid";
                };
        return result;
    }

    public static synchronized String generateNextId(TipeModel tipe, String lastId) {
        long persistedCounter = getCounter(lastId);
        long generatedCounter = LAST_GENERATED_COUNTER.getOrDefault(tipe, 0L);
        long nextCounter = Math.max(persistedCounter, generatedCounter) + 1;
        LAST_GENERATED_COUNTER.put(tipe, nextCounter);
        return generateId(tipe, nextCounter);
    }

    private static long getCounter(String id) {
        if (id == null || id.isBlank()) {
            return 0;
        }

        String numericPart = id.replaceAll("\\D", "");
        if (numericPart.isBlank()) {
            throw new IllegalArgumentException("Last ID does not contain a number");
        }
        return Long.parseLong(numericPart);
    }
}
