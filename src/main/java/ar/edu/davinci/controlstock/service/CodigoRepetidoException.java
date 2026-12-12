package ar.edu.davinci.controlstock.service;

public class CodigoRepetidoException extends RuntimeException {

    public CodigoRepetidoException(String codigo) {
        super("Ya existe un producto con el código " + codigo);
    }
}