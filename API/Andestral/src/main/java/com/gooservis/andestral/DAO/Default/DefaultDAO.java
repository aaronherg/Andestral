package com.gooservis.andestral.DAO.Default;

import com.gooservis.andestral.Models.Default;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Add;
import com.gooservis.andestral.Parameters.Default.DefaultParameters.Update;
import com.gooservis.andestral.Parameters.Response.PaginationResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DefaultDAO implements DefaultDataSet {
    private final JdbcTemplate jdbc;

    public DefaultDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Default create(Add parametro, String actor) {
        String uuid = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO `Default` (defaultUuid, nombre, descripcion, usuarioCreacionUuid) "
                        + "VALUES (?, ?, ?, ?)",
                uuid, parametro.getNombre(), parametro.getDescripcion(), actor);
        return findByUuid(uuid);
    }

    @Override
    public Default update(Update parametro, String actor) {
        int actualizados = jdbc.update(
                "UPDATE `Default` SET nombre=COALESCE(NULLIF(?,''),nombre), "
                        + "descripcion=COALESCE(NULLIF(?,''),descripcion), "
                        + "estado=COALESCE(NULLIF(?,''),estado), fechaModificacion=NOW(3), "
                        + "fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? "
                        + "WHERE defaultUuid=? AND estado<>'Eliminado'",
                parametro.getNombre(), parametro.getDescripcion(), parametro.getEstado(),
                actor, parametro.getDefaultUuid());
        return actualizados == 0 ? null : findByUuid(parametro.getDefaultUuid());
    }

    @Override
    public Default findById(Long id) {
        return jdbc.query("SELECT * FROM `Default` WHERE defaultId=? AND estado<>'Eliminado'",
                new BeanPropertyRowMapper<>(Default.class), id).stream().findFirst().orElse(null);
    }

    @Override
    public List<Default> findAll() {
        return jdbc.query("SELECT * FROM `Default` WHERE estado<>'Eliminado' ORDER BY defaultId",
                new BeanPropertyRowMapper<>(Default.class));
    }

    @Override
    public PaginationResponse<Default> findAllPages(Integer page, Integer size) {
        int normalizedPage = page == null || page < 1 ? 1 : page;
        int normalizedSize = size == null || size < 1 ? 20 : Math.min(size, 200);
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM `Default` WHERE estado<>'Eliminado'",
                Long.class);
        List<Default> records = jdbc.query(
                "SELECT * FROM `Default` WHERE estado<>'Eliminado' "
                        + "ORDER BY defaultId LIMIT ? OFFSET ?",
                new BeanPropertyRowMapper<>(Default.class),
                normalizedSize,
                (normalizedPage - 1) * normalizedSize);
        int totalPages = (int) Math.ceil((double) total / normalizedSize);
        return new PaginationResponse<>(
                normalizedPage,
                normalizedSize,
                total,
                totalPages,
                normalizedPage > 1,
                normalizedPage < totalPages,
                records);
    }

    @Override
    public boolean delete(Long id, String actor) {
        return jdbc.update("UPDATE `Default` SET estado='Eliminado', fechaModificacion=NOW(3), "
                        + "fechaVersion=NOW(3), version=version+1, usuarioModificacionUuid=? "
                        + "WHERE defaultId=? AND estado<>'Eliminado'", actor, id) > 0;
    }

    private Default findByUuid(String uuid) {
        return jdbc.query("SELECT * FROM `Default` WHERE defaultUuid=?",
                new BeanPropertyRowMapper<>(Default.class), uuid).stream().findFirst().orElse(null);
    }
}
