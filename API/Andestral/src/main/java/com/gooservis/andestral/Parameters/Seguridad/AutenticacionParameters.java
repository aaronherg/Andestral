package com.gooservis.andestral.Parameters.Seguridad;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AutenticacionParameters {
    private String correo;
    private String contrasena;
    private String nuevaContrasena;
    private String codigo;
    private String desafio;
    private String tokenHuella;
    private String nombres;
    private String apellidos;
    private String empresa;
    private String pais;
    private String prefijo;
    private String telefono;
    private String dispositivo;
    private String plataforma;
    private String ip;
}
