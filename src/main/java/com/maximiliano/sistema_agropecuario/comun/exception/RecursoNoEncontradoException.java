package com.maximiliano.sistema_agropecuario.comun.exception;

public class RecursoNoEncontradoException extends RuntimeException{
    public RecursoNoEncontradoException(String mensaje) {
        super (mensaje);
    }

    public static RecursoNoEncontradoException de(String entidad, Long id) {
        return new RecursoNoEncontradoException(entidad + " no encontrado con id: " + id);
    }
}
