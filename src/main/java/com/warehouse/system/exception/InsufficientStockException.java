package com.warehouse.system.exception;

/**
 * Бросается, когда пытаются списать (OUT) больше товара, чем есть в наличии на складе.
 */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
