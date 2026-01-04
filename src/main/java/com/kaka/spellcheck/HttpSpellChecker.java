package com.kaka.spellcheck;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 使用公共 HTTP API 的适配器实现。
 * 依赖隔离在此类内。
 */
public class HttpSpellChecker implements SpellChecker {
    private final String endpoint;

    public HttpSpellChecker() {
        // 默认使用公共 API
        this("https://api.languagetool.org/v2/check");
    }

    public HttpSpellChecker(String endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public List<SpellError> check(String content) {
        List<SpellError> result = new ArrayList<>();
        if (content == null || content.isEmpty()) return result;

        try {
            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");

            String payload = "language=en-US&text=" + java.net.URLEncoder.encode(content, "UTF-8");
            byte[] out = payload.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(out.length);
            conn.connect();
            try (OutputStream os = conn.getOutputStream()) {
                os.write(out);
            }

            int code = conn.getResponseCode();
            BufferedReader reader = new BufferedReader(new InputStreamReader(
                    code >= 400 ? conn.getErrorStream() : conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line).append('\n');

            if (code >= 400) return result;

            JSONObject json = new JSONObject(sb.toString());
            JSONArray matches = json.optJSONArray("matches");
            if (matches == null) return result;

            for (int i = 0; i < matches.length(); i++) {
                JSONObject m = matches.getJSONObject(i);
                int offset = m.optInt("offset", 0);
                int length = m.optInt("length", 0);
                String message = m.optString("message", "");

                String word = "";
                try { word = content.substring(offset, Math.min(content.length(), offset + length)); } catch (Exception ex) { word = ""; }

                String suggestion = "";
                JSONArray repl = m.optJSONArray("replacements");
                if (repl != null && repl.length() > 0) suggestion = repl.getJSONObject(0).optString("value", "");
                if (suggestion.isEmpty()) suggestion = message;

                int lineNo = 1;
                int colNo = 1;
                if (offset > 0) {
                    String prefix = content.substring(0, Math.min(content.length(), offset));
                    int lastNew = prefix.lastIndexOf('\n');
                    if (lastNew >= 0) {
                        lineNo = prefix.split("\\n", -1).length;
                        colNo = offset - lastNew;
                    } else {
                        lineNo = 1;
                        colNo = offset + 1;
                    }
                }

                result.add(new SpellError(lineNo, colNo, word, suggestion));
            }

        } catch (Exception e) {
            //return null
        }

        return result;
    }
}
