package com.cart3r.angel;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public final class AngelApi {

    private static final String BASE =
        "https://cart3r-angel-api.dangkhoi20032026.workers.dev";

    private AngelApi() {}

    public static JSONObject login(String key) throws Exception {
        JSONObject body = new JSONObject();
        body.put("key", key);
        return request("/login", "POST", body, null);
    }

    public static JSONObject check(String token) throws Exception {
        return request("/check", "GET", null, token);
    }

    public static JSONObject logout(String token) throws Exception {
        return request("/logout", "POST", new JSONObject(), token);
    }

    // OWNER: kiểm tra secret bằng cách tải danh sách key
    public static JSONObject ownerList(String secret) throws Exception {
        return request("/owner/list", "GET", null, secret);
    }

    // OWNER: tạo USER key có hạn 24 giờ
    public static JSONObject ownerCreate(String secret) throws Exception {
        return request(
            "/owner/create",
            "POST",
            new JSONObject(),
            secret
        );
    }

    // OWNER: thu hồi USER key theo ID
    public static JSONObject ownerRevoke(
        String secret,
        long id
    ) throws Exception {
        JSONObject body = new JSONObject();
        body.put("id", id);

        return request(
            "/owner/revoke",
            "POST",
            body,
            secret
        );
    }

    private static JSONObject request(
        String path,
        String method,
        JSONObject body,
        String bearer
    ) throws Exception {

        HttpURLConnection connection = null;

        try {
            URL url = new URL(BASE + path);
            connection = (HttpURLConnection) url.openConnection();

            connection.setRequestMethod(method);
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);

            connection.setRequestProperty(
                "Accept", "application/json"
            );

            if (bearer != null && !bearer.isEmpty()) {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer " + bearer
                );
            }

            if (body != null) {
                connection.setDoOutput(true);

                connection.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=utf-8"
                );

                byte[] bytes = body.toString().getBytes(
                    StandardCharsets.UTF_8
                );

                try (OutputStream out = connection.getOutputStream()) {
                    out.write(bytes);
                }
            }

            int status = connection.getResponseCode();

            InputStream stream =
                status >= 200 && status < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            if (stream == null) {
                throw new Exception("HTTP " + status);
            }

            StringBuilder response = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    stream,
                    StandardCharsets.UTF_8
                )
            )) {
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }

            JSONObject result =
                new JSONObject(response.toString());

            if (status < 200 || status >= 300) {
                throw new Exception(
                    result.optString("error", "HTTP " + status)
                );
            }

            return result;

        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}
