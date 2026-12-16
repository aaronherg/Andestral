package com.gooservis.andestral.Componentes;

import java.sql.PreparedStatement;
import java.sql.Statement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;

public final class Insercion {
    private Insercion() {
    }

    public static Long ejecutar(JdbcTemplate jdbc, String sql, Object... valores) {
        GeneratedKeyHolder llave = new GeneratedKeyHolder();
        jdbc.update(conexion -> {
            PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < valores.length; i++) ps.setObject(i + 1, valores[i]);
            return ps;
        }, llave);
        return llave.getKey().longValue();
    }
}
