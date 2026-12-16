package com.gooservis.andestral.Services.TiempoReal;

import com.gooservis.andestral.DAO.TiempoReal.TiempoRealDataSet;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Luminis.LuminisClient;
import jakarta.annotation.PreDestroy;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.springframework.stereotype.Service;

@Service
public class TiempoRealServiceImpl implements TiempoRealService {
    private static final String SERVIDOR = "andestral-servidor";
    private final TiempoRealDataSet datos;
    private final LuminisClient luminis;
    private final ExecutorService envios = Executors.newSingleThreadExecutor();

    public TiempoRealServiceImpl(TiempoRealDataSet datos, LuminisClient luminis) {
        this.datos = datos;
        this.luminis = luminis;
    }

    @Override
    public Map<String, Object> credencial(ContextoAutenticacion contexto) {
        if (!luminis.listo()) return Map.of("disponible", false, "url", "", "usuario", "", "apikey", "");
        return Map.of("disponible", true, "url", luminis.socket(),
                "usuario", usuario(contexto.empresaId()), "apikey", luminis.claveDispositivos());
    }

    @Override
    public void publicar(Long empresaId, Object mensaje) {
        if (!luminis.listo()) return;
        String destino = usuario(empresaId);
        envios.execute(() -> luminis.publicar(SERVIDOR, destino, mensaje));
    }

    @Override
    public Map<String, Object> credencialEstacion(String estacionUuid) {
        if (!luminis.listo()) return Map.of("disponible", false, "url", "", "usuario", "", "apikey", "");
        return Map.of("disponible", true, "url", luminis.socket(), "usuario", "est-" + estacionUuid, "apikey", luminis.claveDispositivos());
    }

    @Override
    public void avisarEstacion(String estacionUuid) {
        if (luminis.listo()) envios.execute(() -> luminis.publicar(SERVIDOR, "est-" + estacionUuid, Map.of("tipo", "orden")));
    }

    @PreDestroy
    public void detener() {
        envios.shutdown();
    }

    private String usuario(Long empresaId) {
        return "emp-" + datos.empresaUuid(empresaId);
    }
}
