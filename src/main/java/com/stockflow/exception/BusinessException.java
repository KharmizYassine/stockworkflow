package com.stockflow.exception;

/** Règle métier violée (stock insuffisant, commande déjà reçue, etc.) -> HTTP 409. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
