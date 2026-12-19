package com.minishop.exception;

public class EmptyCartException extends RuntimeException {
    public EmptyCartException() { super("[ERRO] Carrinho está vazio!"); }
    public EmptyCartException(String message) {
        super(message);
    }
}
