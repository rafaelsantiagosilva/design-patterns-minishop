package com.minishop.exception;

public class InvalidOrderException extends RuntimeException {
    public InvalidOrderException() { super("[ERRO] Pedido inválido!"); }
    public InvalidOrderException(String message) {
        super(message);
    }
}
