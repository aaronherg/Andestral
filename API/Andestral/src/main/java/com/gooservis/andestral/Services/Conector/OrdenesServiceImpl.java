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
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.stereotype.Service;

@Service
public class OrdenesServiceImpl implements OrdenesService {
    private static final long VIGENCIA_MS = 45_000;

    private record Pendiente(Long estacionId, CompletableFuture<Map<String, Object>> futuro) {
    }

    private final VinculoDataSet datos;
    private final TiempoRealService tiempoReal;
    private final Eventos eventos;
    private final Map<Long, ConcurrentLinkedQueue<Orden>> colas = new ConcurrentHashMap<>();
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
        if (!conectada(estacionId)) throw new IllegalStateException("El equipo de trabajo está apagado. Abre sAndestral en ese equipo.");
        Orden orden = new Orden(UUID.randomUUID().toString(), tipo, datosOrden);
        CompletableFuture<Map<String, Object>> futuro = new CompletableFuture<>();
        pendientes.put(orden.ordenId(), new Pendiente(estacionId, futuro));
        colas.computeIfAbsent(estacionId, k -> new ConcurrentLinkedQueue<>()).add(orden);
        tiempoReal.avisarEstacion(datos.estacionUuid(estacionId));
        try {
            return futuro.get(segundos, TimeUnit.SECONDS);
        } catch (TimeoutException error) {
            throw new IllegalStateException("El equipo no respondió a tiempo.");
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
        ConcurrentLinkedQueue<Orden> cola = colas.get(estacion[0]);
        if (cola != null) {
            Orden orden;
            while ((orden = cola.poll()) != null) lista.add(orden);
        }
        return lista;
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
