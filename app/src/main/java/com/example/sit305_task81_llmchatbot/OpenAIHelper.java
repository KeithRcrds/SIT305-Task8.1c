package com.example.sit305_task81_llmchatbot;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OpenAIHelper {

    private static final String API_URL = "https://api.openai.com/v1/responses";
    private static final MediaType JSON_MEDIA_TYPE =
            MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client;

    public OpenAIHelper() {
        client = new OkHttpClient();
    }

    public interface AIResponseCallback {
        void onSuccess(String reply);
        void onError(String errorMessage);
    }

    public void sendMessageToAI(String userMessage, AIResponseCallback callback) {
        String apiKey = BuildConfig.OPENAI_API_KEY;

        if (apiKey == null || apiKey.trim().isEmpty()) {
            callback.onError("API key is missing. Please check local.properties.");
            return;
        }

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("model", "gpt-4.1");
            jsonBody.put("input", userMessage);

            RequestBody requestBody = RequestBody.create(
                    jsonBody.toString(),
                    JSON_MEDIA_TYPE
            );

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError("Network error: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = response.body() != null
                            ? response.body().string()
                            : "";

                    if (!response.isSuccessful()) {
                        callback.onError("API error: " + response.code() + "\n" + responseBody);
                        return;
                    }

                    try {
                        String assistantText = parseAssistantText(responseBody);
                        callback.onSuccess(assistantText);
                    } catch (JSONException e) {
                        callback.onError("JSON parsing error: " + e.getMessage());
                    }
                }
            });

        } catch (JSONException e) {
            callback.onError("Request JSON error: " + e.getMessage());
        }
    }

    private String parseAssistantText(String responseBody) throws JSONException {
        JSONObject root = new JSONObject(responseBody);

        if (root.has("output_text") && !root.isNull("output_text")) {
            String outputText = root.optString("output_text", "");
            if (!outputText.trim().isEmpty()) {
                return outputText;
            }
        }

        JSONArray outputArray = root.optJSONArray("output");

        if (outputArray != null) {
            for (int i = 0; i < outputArray.length(); i++) {
                JSONObject outputItem = outputArray.optJSONObject(i);
                if (outputItem == null) {
                    continue;
                }

                JSONArray contentArray = outputItem.optJSONArray("content");
                if (contentArray == null) {
                    continue;
                }

                for (int j = 0; j < contentArray.length(); j++) {
                    JSONObject contentItem = contentArray.optJSONObject(j);
                    if (contentItem == null) {
                        continue;
                    }

                    String type = contentItem.optString("type", "");

                    if ("output_text".equals(type)) {
                        String text = contentItem.optString("text", "");
                        if (!text.trim().isEmpty()) {
                            return text;
                        }
                    }
                }
            }
        }

        return "No assistant text found.";
    }
}