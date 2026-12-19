package com.minishop.exception;

public class OutOfStockException extends RuntimeException {
    public OutOfStockException(String productName) {
        super("[FORA DE ESTOQUE] O produto \"" + productName + "\" está fora de estoque!");
    }
}
