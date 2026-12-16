package com.gooservis.andestral.DAO.Permisos;

import com.gooservis.andestral.Models.Permisos.Registro;
import java.util.List;

public interface RegistroDataSet {
    void anotar(Long empresaId, String quien, String accion, String actor);

    List<Registro> findAll(Long empresaId);

    void responder(Long empresaId, Long autorizacionId, String estadoAutorizacion, String nota, String actor);
}
