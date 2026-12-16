package com.gooservis.andestral.Services.Seguridad;

import com.gooservis.andestral.DAO.Seguridad.AutenticacionDataSet;
import com.gooservis.andestral.Models.Seguridad.Sesion;
import com.gooservis.andestral.Models.Seguridad.Usuario;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import com.gooservis.andestral.Security.JwtContext;
import com.gooservis.andestral.Security.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

@Service
public class ContextoAutenticacionServiceImpl implements ContextoAutenticacionService {
    private final AutenticacionDataSet datos;
    private final JwtService jwtService;

    public ContextoAutenticacionServiceImpl(AutenticacionDataSet datos, JwtService jwtService) {
        this.datos = datos;
        this.jwtService = jwtService;
    }

    @Override
    public ContextoAutenticacion resolver(HttpServletRequest request) {
        return construir(JwtContext.claims(request).orElseThrow(() -> new SecurityException("La sesión no es válida")));
    }

    @Override
    public ContextoAutenticacion resolverToken(String token) {
        return construir(jwtService.obtenerClaims(token));
    }

    private ContextoAutenticacion construir(Claims claims) {
        Sesion sesion = datos.sesionPorJti(claims.getId());
        if (sesion == null) throw new SecurityException("La sesión fue cerrada. Inicia sesión de nuevo.");
        Usuario usuario = datos.porId(sesion.getUsuarioId());
        if (usuario == null) throw new SecurityException("El usuario no está activo");
        datos.tocarSesion(claims.getId());
        return new ContextoAutenticacion(usuario.getUsuarioId(), usuario.getUsuarioUuid(), usuario.getEmpresaId(), claims.getId(),
                (usuario.getNombres() + " " + usuario.getApellidos()).trim());
    }
}
