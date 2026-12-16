package com.gooservis.andestral.Componentes;

import com.gooservis.andestral.Services.TiempoReal.TiempoRealService;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class Eventos {
    private final TiempoRealService tiempoReal;

    public Eventos(TiempoRealService tiempoReal) {
        this.tiempoReal = tiempoReal;
    }

    public void cambio(Long empresaId, String modulo) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar(empresaId, Map.of("tipo", "cambio", "modulo", modulo));
                }
            });
        } else {
            enviar(empresaId, Map.of("tipo", "cambio", "modulo", modulo));
        }
    }

    public void enviar(Long empresaId, Object mensaje) {
        tiempoReal.publicar(empresaId, mensaje);
    }
}
