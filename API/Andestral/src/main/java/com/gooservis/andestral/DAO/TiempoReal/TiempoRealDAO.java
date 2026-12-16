package com.gooservis.andestral.DAO.TiempoReal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TiempoRealDAO implements TiempoRealDataSet {
    private final JdbcTemplate jdbc;

    public TiempoRealDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public String empresaUuid(Long empresaId) {
        return jdbc.queryForList("SELECT empresaUuid FROM Empresas WHERE empresaId=?", String.class, empresaId)
                .stream().findFirst().orElse(null);
    }
}
