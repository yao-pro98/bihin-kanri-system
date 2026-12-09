package com.yaopro98.bihin.common;

import java.util.List;

/**
 * ページング結果
 *
 * @param content 現在ページのデータ
 * @param total   全件数
 * @param page    現在ページ（1始まり）
 * @param size    1ページの件数
 */
public record PageResponse<T>(List<T> content, long total, int page, int size) {
}
