package com.yaopro98.bihin.common;

/**
 * 対象データが存在しない（HTTP 404）
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
