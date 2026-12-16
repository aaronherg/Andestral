package com.gooservis.andestral.Componentes;

import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Services.Seguridad.ContextoAutenticacionService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class TiempoRealHandler extends TextWebSocketHandler {
    private final ContextoAutenticacionService contextoService;
    private final Eventos eventos;

    public TiempoRealHandler(ContextoAutenticacionService contextoService, Eventos eventos) {
        this.contextoService = contextoService;
        this.eventos = eventos;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession sesion) throws Exception {
        String token = sesion.getUri() == null ? null : UriComponentsBuilder.fromUri(sesion.getUri()).build().getQueryParams().getFirst("token");
        try {
            ContextoAutenticacion contexto = contextoService.resolverToken(token);
            sesion.getAttributes().put("contexto", contexto);
            eventos.unir(contexto.empresaId(), sesion);
        } catch (Exception error) {
            sesion.close(CloseStatus.POLICY_VIOLATION);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession sesion, TextMessage mensaje) {
        if ("ping".equals(mensaje.getPayload())) eventos.enviarA(sesion, "pong");
    }

    @Override
    public void afterConnectionClosed(WebSocketSession sesion, CloseStatus estado) {
        eventos.quitar(sesion);
    }
}
