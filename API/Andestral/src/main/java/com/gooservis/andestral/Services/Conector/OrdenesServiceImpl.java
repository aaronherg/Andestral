package com.gooservis.andestral.Services.Conector;

import com.gooservis.andestral.Componentes.Eventos;
import com.gooservis.andestral.Componentes.Texto;
import com.gooservis.andestral.DAO.Estaciones.VinculoDataSet;
import com.gooservis.andestral.Services.TiempoReal.TiempoRealService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

@Service
public class OrdenesServiceImpl implements OrdenesService {
    private static final long VIGENCIA_MS = 45_000;

    private record Pendiente(Long estacionId, CompletableFuture<Map<String, Object>> futuro, LinkedBlockingQueue<String> partes) {
    }

    private final VinculoDataSet datos;
    private final TiempoRealService tiempoReal;
    private final Eventos eventos;
    private final Map<Long, LinkedBlockingQueue<Orden>> colas = new ConcurrentHashMap<>();
    private final Map<String, Pendiente> pendientes = new ConcurrentHashMap<>();
    private final Map<Long, Long> vistas = new ConcurrentHashMap<>();
    private final Map<Long, Long> empresas = new ConcurrentHashMap<>();
    private final ScheduledExecutorService reloj = Executors.newSingleThreadScheduledExecutor();

    public OrdenesServiceImpl(VinculoDataSet datos, TiempoRealService tiempoReal, Eventos eventos) {
        this.datos = datos;
        this.tiempoReal = tiempoReal;
        this.eventos = eventos;
    }

    @PostConstruct
    public void iniciar() {
        datos.apagarTodas();
        reloj.scheduleWithFixedDelay(this::revisar, 15, 15, TimeUnit.SECONDS);
    }

    @PreDestroy
    public void detener() {
        reloj.shutdownNow();
    }

    private void revisar() {
        long limite = System.currentTimeMillis() - VIGENCIA_MS;
        vistas.forEach((estacionId, visto) -> {
            if (visto < limite && vistas.remove(estacionId, visto)) {
                datos.marcar(estacionId, false);
                eventos.cambio(empresas.get(estacionId), "estaciones");
            }
        });
    }

    @Override
    public boolean conectada(Long estacionId) {
        Long visto = estacionId == null ? null : vistas.get(estacionId);
        return visto != null && System.currentTimeMillis() - visto < VIGENCIA_MS;
    }

    @Override
    public Map<String, Object> ejecutar(Long empresaId, Long estacionId, String tipo, Map<String, Object> datosOrden, int segundos) {
        return ejecutar(empresaId, estacionId, tipo, datosOrden, segundos, parte -> {
        });
    }

    @Override
    public Map<String, Object> ejecutar(Long empresaId, Long estacionId, String tipo, Map<String, Object> datosOrden, int segundos, Consumer<String> parcial) {
        if (!conectada(estacionId)) throw new IllegalStateException("El equipo de trabajo está apagado. Abre sAndestral en ese equipo.");
        Orden orden = new Orden(UUID.randomUUID().toString(), tipo, datosOrden);
        CompletableFuture<Map<String, Object>> futuro = new CompletableFuture<>();
        LinkedBlockingQueue<String> partes = new LinkedBlockingQueue<>();
        pendientes.put(orden.ordenId(), new Pendiente(estacionId, futuro, partes));
        colas.computeIfAbsent(estacionId, k -> new LinkedBlockingQueue<>()).add(orden);
        tiempoReal.avisarEstacion(datos.estacionUuid(estacionId));
        try {
            long limite = System.currentTimeMillis() + segundos * 1000L;
            while (!futuro.isDone() || !partes.isEmpty()) {
                String parte = partes.poll(40, TimeUnit.MILLISECONDS);
                if (parte != null) parcial.accept(parte);
                else if (System.currentTimeMillis() > limite) throw new IllegalStateException("El equipo no respondió a tiempo.");
            }
            return futuro.get();
        } catch (ExecutionException error) {
            throw new IllegalStateException(error.getCause().getMessage());
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la orden.");
        } finally {
            pendientes.remove(orden.ordenId());
            colas.get(estacionId).remove(orden);
        }
    }

    @Override
    public List<Orden> recoger(String token) {
        Long[] estacion = estacion(token);
        empresas.put(estacion[0], estacion[1]);
        if (vistas.put(estacion[0], System.currentTimeMillis()) == null) {
            datos.marcar(estacion[0], true);
            eventos.cambio(estacion[1], "estaciones");
        }
        List<Orden> lista = new ArrayList<>();
        LinkedBlockingQueue<Orden> cola = colas.computeIfAbsent(estacion[0], k -> new LinkedBlockingQueue<>());
        try {
            Orden primera = cola.poll(20, TimeUnit.SECONDS);
            if (primera != null) {
                lista.add(primera);
                cola.drainTo(lista);
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
        vistas.put(estacion[0], System.currentTimeMillis());
        return lista;
    }

    @Override
    public boolean parcial(String token, String ordenId, String texto) {
        Long[] estacion = estacion(token);
        vistas.put(estacion[0], System.currentTimeMillis());
        Pendiente pendiente = ordenId == null ? null : pendientes.get(ordenId);
        if (pendiente == null || !pendiente.estacionId().equals(estacion[0])) return false;
        if (texto != null && !texto.isEmpty()) pendiente.partes().add(texto);
        return true;
    }

    @Override
    public void resultado(String token, String ordenId, boolean correcto, Map<String, Object> datosResultado) {
        Long[] estacion = estacion(token);
        vistas.put(estacion[0], System.currentTimeMillis());
        Pendiente pendiente = ordenId == null ? null : pendientes.get(ordenId);
        if (pendiente == null || !pendiente.estacionId().equals(estacion[0])) return;
        Map<String, Object> valor = datosResultado == null ? Map.of() : datosResultado;
        if (correcto) pendiente.futuro().complete(valor);
        else pendiente.futuro().completeExceptionally(new IllegalStateException(String.valueOf(valor.getOrDefault("error", "La orden falló en el equipo."))));
    }

    @Override
    public Map<String, Object> credencial(String token) {
        Long[] estacion = estacion(token);
        return tiempoReal.credencialEstacion(datos.estacionUuid(estacion[0]));
    }

    @Override
    public List<Map<String, Object>> proyectos(String token) {
        return datos.proyectos(estacion(token)[0]);
    }

    private Long[] estacion(String token) {
        Long[] estacion = token == null || token.isBlank() ? null : datos.estacionPorToken(Texto.huella(token));
        if (estacion == null) throw new SecurityException("Este equipo ya no está vinculado.");
        return estacion;
    }
}
