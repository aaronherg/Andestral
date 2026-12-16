package com.gooservis.andestral.Services.Motores;

import com.gooservis.andestral.Models.Motores.Motor;
import com.gooservis.andestral.Parameters.Motores.MotorParameters;
import com.gooservis.andestral.Security.ContextoAutenticacion;
import java.util.List;

public interface MotorService {
    List<Motor> listar(ContextoAutenticacion contexto);

    Motor guardar(ContextoAutenticacion contexto, MotorParameters parametro);

    void desconectar(ContextoAutenticacion contexto, String codigo);

    String clave(Long empresaId, String codigo);

    String identificadorModelo(String codigo, String modelo);
}
