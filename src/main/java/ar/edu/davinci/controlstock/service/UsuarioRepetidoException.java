package ar.edu.davinci.controlstock.service;

public class UsuarioRepetidoException extends RuntimeException {

    public UsuarioRepetidoException(String username) {
        super("Ya existe un usuario llamado " + username);
    }
}