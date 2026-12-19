package com.minishop.exception;

public class InvalidOrderException extends MiniShopException {
    public InvalidOrderException() { super("[ERRO] Pedido inválido!"); }
    public InvalidOrderException(String message) {
        super(message);
    }
}
