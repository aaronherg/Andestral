package com.gooservis.andestral.Componentes;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;

@Component
public class Eventos {
    private static final Logger LOG = LoggerFactory.getLogger(Eventos.class);
    private final Map<Long, Set<WebSocketSession>> conectados = new ConcurrentHashMap<>();
    private final ObjectMapper json;

    public Eventos(ObjectMapper json) {
        this.json = json;
    }

    public void unir(Long empresaId, WebSocketSession sesion) {
        conectados.computeIfAbsent(empresaId, k -> ConcurrentHashMap.newKeySet()).add(sesion);
    }

    public void quitar(WebSocketSession sesion) {
        conectados.values().forEach(grupo -> grupo.removeIf(s -> s.getId().equals(sesion.getId())));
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
        String texto = json.writeValueAsString(mensaje);
        conectados.getOrDefault(empresaId, Set.of()).forEach(sesion -> enviarA(sesion, texto));
    }

    public void enviarA(WebSocketSession sesion, String texto) {
        try {
            synchronized (sesion) {
                if (sesion.isOpen()) sesion.sendMessage(new TextMessage(texto));
            }
        } catch (IOException error) {
            LOG.debug("No fue posible enviar el evento", error);
        }
    }
}
