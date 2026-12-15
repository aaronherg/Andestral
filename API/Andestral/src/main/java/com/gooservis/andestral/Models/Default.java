package com.gooservis.andestral.Models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Default extends BaseVersionado {
    private Long defaultId;
    private String defaultUuid;
    private String nombre;
    private String descripcion;
}
