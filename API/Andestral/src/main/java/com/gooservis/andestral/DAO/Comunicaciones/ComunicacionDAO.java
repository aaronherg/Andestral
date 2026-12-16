package com.gooservis.andestral.DAO.Comunicaciones;

import com.gooservis.andestral.Componentes.Insercion;
import com.gooservis.andestral.Models.Comunicaciones.Acuerdo;
import com.gooservis.andestral.Models.Comunicaciones.Frase;
import com.gooservis.andestral.Models.Comunicaciones.Llamada;
import com.gooservis.andestral.Models.Comunicaciones.Reunion;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ComunicacionDAO implements ComunicacionDataSet {
    private final JdbcTemplate jdbc;

    public ComunicacionDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Reunion> reuniones(Long empresaId) {
        List<Reunion> lista = jdbc.query("SELECT * FROM Reuniones WHERE empresaId=? AND estado<>'Eliminado' ORDER BY pasada, fecha, hora", new BeanPropertyRowMapper<>(Reunion.class), empresaId);
        lista.forEach(this::completar);
        return lista;
    }

    @Override
    public Reunion reunion(Long empresaId, Long reunionId) {
        Reunion item = jdbc.query("SELECT * FROM Reuniones WHERE empresaId=? AND reunionId=? AND estado<>'Eliminado'", new BeanPropertyRowMapper<>(Reunion.class), empresaId, reunionId).stream().findFirst().orElse(null);
        if (item != null) completar(item);
        return item;
    }

    private void completar(Reunion item) {
        item.setParticipantes(jdbc.queryForList("SELECT miembroId FROM ReunionParticipantes WHERE reunionId=? ORDER BY miembroId", Long.class, item.getReunionId()));
        item.setAcuerdos(jdbc.query("SELECT * FROM Acuerdos WHERE reunionId=? AND estado<>'Eliminado' ORDER BY acuerdoId", new BeanPropertyRowMapper<>(Acuerdo.class), item.getReunionId()));
    }

    @Override
    public Long crearReunion(Long empresaId, Reunion r, String actor) {
        Long id = Insercion.ejecutar(jdbc, "INSERT INTO Reuniones (reunionUuid, empresaId, titulo, fecha, hora, temas, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), empresaId, r.getTitulo(), r.getFecha(), r.getHora(), r.getTemas(), actor);
        r.getParticipantes().stream().distinct().forEach(m -> jdbc.update("INSERT INTO ReunionParticipantes (reunionId, miembroId) VALUES (?, ?)", id, m));
        return id;
    }

    @Override
    public void cerrarReunion(Long empresaId, Long reunionId, String actor) {
        jdbc.update("UPDATE Reuniones SET pasada=1, fechaModificacion=NOW(3), fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE reunionId=? AND empresaId=?", actor, reunionId, empresaId);
    }

    @Override
    public void agregarAcuerdo(Long empresaId, Long reunionId, Long miembroId, String texto, String actor) {
        jdbc.update("INSERT INTO Acuerdos (acuerdoUuid, empresaId, reunionId, miembroId, texto, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?)", UUID.randomUUID().toString(), empresaId, reunionId, miembroId, texto, actor);
    }

    @Override
    public List<Llamada> llamadas(Long empresaId) {
        List<Llamada> lista = jdbc.query("SELECT * FROM Llamadas WHERE empresaId=? AND estado<>'Eliminado' ORDER BY llamadaId DESC LIMIT 200", new BeanPropertyRowMapper<>(Llamada.class), empresaId);
        lista.forEach(l -> l.setFrases(jdbc.query("SELECT * FROM Frases WHERE llamadaId=? ORDER BY fraseId", new BeanPropertyRowMapper<>(Frase.class), l.getLlamadaId())));
        return lista;
    }

    @Override
    public Long crearLlamada(Long empresaId, Llamada l, String actor) {
        return Insercion.ejecutar(jdbc, "INSERT INTO Llamadas (llamadaUuid, empresaId, miembroId, motivo, tipo, segundos, resumen, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                UUID.randomUUID().toString(), empresaId, l.getMiembroId(), l.getMotivo(), l.getTipo(), l.getSegundos() == null ? 0 : l.getSegundos(), l.getResumen(), actor);
    }

    @Override
    public void cerrarLlamada(Long empresaId, Long llamadaId, int segundos, String resumen, String tipo, String actor) {
        jdbc.update("UPDATE Llamadas SET segundos=?, resumen=?, tipo=?, fechaModificacion=NOW(3), version=version+1, usuarioModificacionUuid=? WHERE llamadaId=? AND empresaId=?", segundos, resumen, tipo, actor, llamadaId, empresaId);
    }

    @Override
    public void agregarFrase(Long empresaId, Long llamadaId, Long reunionId, Long miembroId, String texto, String actor) {
        jdbc.update("INSERT INTO Frases (fraseUuid, empresaId, llamadaId, reunionId, miembroId, texto, usuarioCreacionUuid) VALUES (?, ?, ?, ?, ?, ?, ?)", UUID.randomUUID().toString(), empresaId, llamadaId, reunionId, miembroId, texto, actor);
    }
}
