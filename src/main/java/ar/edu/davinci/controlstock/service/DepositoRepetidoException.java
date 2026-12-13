package ar.edu.davinci.controlstock.service;

public class DepositoRepetidoException extends RuntimeException {

    public DepositoRepetidoException(String nombre) {
        super("Ya existe un depósito llamado " + nombre);
    }
}