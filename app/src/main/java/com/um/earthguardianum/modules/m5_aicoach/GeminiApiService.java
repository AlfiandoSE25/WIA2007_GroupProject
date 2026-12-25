package com.um.earthguardianum.modules.m5_aicoach;

import android.os.Handler;
import android.os.Looper;

import com.um.earthguardianum.BuildConfig;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Calls the Gemini REST API. No extra library is needed. */
public class GeminiApiService {

    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

    private static final String SYSTEM_PROMPT =
            "You are Eco-Coach, a sustainability assistant for Universiti Malaya students. "
            + "Answer questions about low-carbon campus habits, energy saving, waste and transport. "
            + "Keep answers under 120 words, in plain text without Markdown. "
            + "If you are not sure about a UM-specific fact, say so instead of guessing. Do not name specific stations, routes, buildings or bin locations unless the user mentioned them. "
            + "Only if asked about an unrelated topic, politely decline. Otherwise never mention this limit.";

    public interface Callback {
        void onSuccess(String reply);
        void onError(String message);
    }

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainThread = new Handler(Looper.getMainLooper());

    /** history = the whole conversation, ending with the newest user message. */
    public void send(List<ChatAdapter.Message> history, Callback callback) {
        List<ChatAdapter.Message> snapshot = new ArrayList<>(history);
        executor.execute(() -> {
            try {
                String reply = request(snapshot);
                mainThread.post(() -> callback.onSuccess(reply));
            } catch (IOException | JSONException e) {
                mainThread.post(() -> callback.onError(e instanceof java.net.UnknownHostException ? "No internet connection. Please try again." : e.getMessage()));
            }
        });
    }

    private String request(List<ChatAdapter.Message> history) throws IOException, JSONException {
        if (BuildConfig.GEMINI_API_KEY.isEmpty()) {
            throw new IOException("GEMINI_API_KEY is missing in local.properties");
        }

        JSONArray contents = new JSONArray();
        for (ChatAdapter.Message m : history) {
            contents.put(new JSONObject()
                    .put("role", m.fromUser ? "user" : "model")
                    .put("parts", textParts(m.apiText)));
        }
        JSONObject body = new JSONObject()
                .put("system_instruction", new JSONObject().put("parts", textParts(SYSTEM_PROMPT)))
                .put("contents", contents);

        HttpURLConnection conn = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        try {
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(30_000);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("x-goog-api-key", BuildConfig.GEMINI_API_KEY);
            conn.setDoOutput(true);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            if (code == 429) throw new IOException("Too many requests. Please wait a minute.");
            if (code != 200) throw new IOException("AI service error (HTTP " + code + ")");
            return parseReply(read(conn.getInputStream()));
        } finally {
            conn.disconnect();
        }
    }

    private static JSONArray textParts(String text) throws JSONException {
        return new JSONArray().put(new JSONObject().put("text", text));
    }

    private static String parseReply(String json) throws JSONException {
        JSONArray parts = new JSONObject(json)
                .getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts");
        StringBuilder reply = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            JSONObject part = parts.getJSONObject(i);
            if (!part.optBoolean("thought")) reply.append(part.optString("text"));
        }
        return reply.toString().trim();
    }

    private static String read(InputStream stream) throws IOException {
        try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            return out.toString("UTF-8");
        }
    }

    public void shutdown() {
        executor.shutdownNow();
        mainThread.removeCallbacksAndMessages(null);
    }
}
