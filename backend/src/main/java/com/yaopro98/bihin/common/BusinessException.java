package com.yaopro98.bihin.common;

/**
 * 業務ルール違反（画面にメッセージを表示する。HTTP 400）
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
