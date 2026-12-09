package com.yaopro98.bihin.common;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/**
 * CSV 出力（F11）：UTF-8 BOM 付き・CRLF 改行・全項目をダブルクォートで囲む（Excel で開ける形式）
 */
public final class CsvWriter {

    private static final byte[] BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private CsvWriter() {
    }

    /** CSV のバイト列を作成する（1行目はヘッダー） */
    public static byte[] toBytes(List<String[]> rows) {
        StringBuilder sb = new StringBuilder();
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                String value = row[i] == null ? "" : row[i];
                sb.append('"').append(value.replace("\"", "\"\"")).append('"');
            }
            sb.append("\r\n");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.writeBytes(BOM);
        out.writeBytes(sb.toString().getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    /** ダウンロード用のレスポンスを作成する */
    public static ResponseEntity<byte[]> download(String fileName, List<String[]> rows) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
        headers.setContentDisposition(ContentDisposition.attachment().filename(fileName).build());
        return ResponseEntity.ok().headers(headers).body(toBytes(rows));
    }

    /** null を空文字にして文字列化する */
    public static String str(Object value) {
        return value == null ? "" : value.toString();
    }
}
