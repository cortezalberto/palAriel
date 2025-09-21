package org.jcr.entidades;

public enum ObraSocial {
    OSDE("OSDE"),
    PAMI("PAMI"),
    SANCOR("Sancor Salud"),
    SWISS_MEDICAL("Swiss Medical"),
    GALENO("Galeno");

    private final String descripcion;

    ObraSocial(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
