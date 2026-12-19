package com.minishop.exception;

public abstract class MiniShopException extends RuntimeException {
    public MiniShopException(String message) {
        super(message);
    }
}
