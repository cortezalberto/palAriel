package org.jcr.entidades;

public enum Cargos {
    GERENTE("Gerente"),
    ADMINISTRATIVO("Administrativo"),
    CONSERJE("Conserje"),
    RECEPCIONISTA("Recepcionista"),
    LIMPIEZA("Personal de Limpieza"),
    MANTENIMIENTO("Mantenimiento");

    private final String descripcion;

    Cargos(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
