package com.gooservis.andestral.Services.Seguridad;

import com.gooservis.andestral.Models.Seguridad.Acceso;
import com.gooservis.andestral.Models.Seguridad.Sesion;
import com.gooservis.andestral.Models.Seguridad.Usuario;
import com.gooservis.andestral.Parameters.Seguridad.AutenticacionParameters;
import com.gooservis.andestral.Parameters.Seguridad.CuentaParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;
import java.util.Map;

public interface AutenticacionService {
    Map<String, Object> registrar(AutenticacionParameters p);

    Map<String, Object> confirmarRegistro(AutenticacionParameters p);

    Map<String, Object> iniciar(AutenticacionParameters p);

    Map<String, Object> confirmarDosFactores(AutenticacionParameters p);

    Map<String, Object> iniciarHuella(AutenticacionParameters p);

    Map<String, Object> recuperar(AutenticacionParameters p);

    void validarRecuperacion(AutenticacionParameters p);

    void restablecer(AutenticacionParameters p);

    Usuario perfil(ContextoAutenticacion contexto);

    Usuario actualizarPerfil(ContextoAutenticacion contexto, CuentaParameters p);

    void cambiarClave(ContextoAutenticacion contexto, CuentaParameters p);

    Map<String, Object> pedirCodigoDosFactores(ContextoAutenticacion contexto);

    Usuario dosFactores(ContextoAutenticacion contexto, CuentaParameters p, String desafio);

    String activarHuella(ContextoAutenticacion contexto);

    void desactivarHuella(ContextoAutenticacion contexto);

    List<Sesion> sesiones(ContextoAutenticacion contexto);

    void cerrarSesion(ContextoAutenticacion contexto, Long sesionId);

    void cerrarOtras(ContextoAutenticacion contexto);

    void salir(ContextoAutenticacion contexto);

    List<Acceso> accesos(ContextoAutenticacion contexto);

    String ajustes(ContextoAutenticacion contexto);

    void guardarAjustes(ContextoAutenticacion contexto, String ajustes);
}
