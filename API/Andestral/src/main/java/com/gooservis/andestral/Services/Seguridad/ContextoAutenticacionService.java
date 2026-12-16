package com.gooservis.andestral.Services.Seguridad;

import com.gooservis.andestral.Security.ContextoAutenticacion;
import jakarta.servlet.http.HttpServletRequest;

public interface ContextoAutenticacionService {
    ContextoAutenticacion resolver(HttpServletRequest request);

    ContextoAutenticacion resolverToken(String token);
}
