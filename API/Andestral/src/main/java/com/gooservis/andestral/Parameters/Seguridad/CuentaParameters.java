package com.gooservis.andestral.Parameters.Seguridad;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CuentaParameters {
    private String nombres;
    private String apellidos;
    private String documento;
    private String correo;
    private String empresa;
    private String pais;
    private String prefijo;
    private String telefono;
    private Boolean whatsapp;
    private String direccion;
    private String contrasenaActual;
    private String nuevaContrasena;
    private String codigo;
    private Boolean activo;
    private Long sesionId;
    private String ajustes;
}
