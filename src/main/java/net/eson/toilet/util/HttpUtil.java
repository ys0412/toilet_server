package net.eson.toilet.util;

import okhttp3.*;

import java.io.IOException;

/**
 * @author Eson
 * @date 2025年08月22日 16:40
 */
public class HttpUtil {
    private static final OkHttpClient client = new OkHttpClient();

    public static String get(String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Unexpected code " + response);
            }
            return response.body().string();
        }
    }

    public static String postJson(String url, String jsonBody) throws IOException {
        RequestBody body = RequestBody.create(
                jsonBody, MediaType.get("application/json; charset=utf-8")
        );
        Request request = new Request.Builder().url(url).post(body).build();
        try (Response response = client.newCall(request).execute()) {
            return response.body().string();
        }
    }
}
    