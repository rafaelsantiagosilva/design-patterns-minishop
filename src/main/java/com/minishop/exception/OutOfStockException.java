package com.minishop.exception;

public class OutOfStockException extends MiniShopException {
    public OutOfStockException(String productName) {
        super("[FORA DE ESTOQUE] O produto \"" + productName + "\" está fora de estoque!");
    }
}
