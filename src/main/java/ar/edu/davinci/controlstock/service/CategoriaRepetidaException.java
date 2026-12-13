package ar.edu.davinci.controlstock.service;

public class CategoriaRepetidaException extends RuntimeException {

    public CategoriaRepetidaException(String nombre) {
        super("Ya existe una categoría llamada " + nombre);
    }
}