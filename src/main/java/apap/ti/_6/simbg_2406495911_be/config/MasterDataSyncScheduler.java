package apap.ti._6.simbg_2406495911_be.config;

import apap.ti._6.simbg_2406495911_be.services.BahanBakuService;
import apap.ti._6.simbg_2406495911_be.services.DapurService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
@ConditionalOnProperty(name = "app.master-sync.enabled", havingValue = "true")
class MasterDataSyncScheduler {
    private static final String INTERVAL = "${app.master-sync.interval-menit}";

    private final DapurService dapurService;
    private final BahanBakuService bahanBakuService;

    MasterDataSyncScheduler(DapurService dapurService, BahanBakuService bahanBakuService) {
        this.dapurService = dapurService;
        this.bahanBakuService = bahanBakuService;
    }

    @EventListener(ApplicationReadyEvent.class)
    void sinkronisasiSaatMulai() {
        sinkronisasiDapur();
        sinkronisasiBahan(true);
    }

    @Scheduled(fixedDelayString = INTERVAL, initialDelayString = INTERVAL, timeUnit = TimeUnit.MINUTES)
    void sinkronisasiDapur() {
        try {
            dapurService.sinkronisasi();
        } catch (RuntimeException exception) {
            log.warn("Sinkronisasi otomatis dapur gagal. Akan dicoba lagi pada interval berikutnya.", exception);
        }
    }

    @Scheduled(fixedDelayString = INTERVAL, initialDelayString = INTERVAL, timeUnit = TimeUnit.MINUTES)
    void sinkronisasiBahanBerkala() {
        sinkronisasiBahan(false);
    }

    private void sinkronisasiBahan(boolean penuh) {
        try {
            bahanBakuService.sinkronisasi(penuh);
        } catch (RuntimeException exception) {
            log.warn("Sinkronisasi otomatis bahan baku gagal. Akan dicoba lagi pada interval berikutnya.", exception);
        }
    }
}
