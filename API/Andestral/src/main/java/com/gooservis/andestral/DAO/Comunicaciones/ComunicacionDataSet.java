package com.gooservis.andestral.DAO.Comunicaciones;

import com.gooservis.andestral.Models.Comunicaciones.Llamada;
import com.gooservis.andestral.Models.Comunicaciones.Reunion;
import java.util.List;

public interface ComunicacionDataSet {
    List<Reunion> reuniones(Long empresaId);

    Reunion reunion(Long empresaId, Long reunionId);

    Long crearReunion(Long empresaId, Reunion reunion, String actor);

    void cerrarReunion(Long empresaId, Long reunionId, String actor);

    void agregarAcuerdo(Long empresaId, Long reunionId, Long miembroId, String texto, String actor);

    List<Llamada> llamadas(Long empresaId);

    Long crearLlamada(Long empresaId, Llamada llamada, String actor);

    void cerrarLlamada(Long empresaId, Long llamadaId, int segundos, String resumen, String tipo, String actor);

    void agregarFrase(Long empresaId, Long llamadaId, Long reunionId, Long miembroId, String texto, String actor);
}
