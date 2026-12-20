
package com.aiwolfie.v10;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private LinearLayout chatLayout;
    private EditText inputMessage;
    private ScrollView scrollView;

    private final ExecutorService executor =
        Executors.newSingleThreadExecutor();

    private final Handler mainHandler =
        new Handler(Looper.getMainLooper());

    private static final String API_URL =
        "https://aiwolfie-backend.vercel.app/chat";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 20, 20, 20);
        root.setBackgroundColor(Color.rgb(18, 22, 35));

        TextView title = new TextView(this);
        title.setText("AIwolfie V10");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, 20, 10, 20);
        root.addView(title);

        TextView status = new TextView(this);
        status.setText("Gemini AI • Backend Connected");
        status.setTextColor(Color.GREEN);
        status.setGravity(Gravity.CENTER);
        root.addView(status);

        scrollView = new ScrollView(this);

        chatLayout = new LinearLayout(this);
        chatLayout.setOrientation(LinearLayout.VERTICAL);
        chatLayout.setPadding(5, 15, 5, 15);

        scrollView.addView(chatLayout);

        root.addView(scrollView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1
        ));

        addMessage("AIwolfie", "Halo bro! AIwolfie V10 siap.");

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);

        inputMessage = new EditText(this);
        inputMessage.setHint("Tulis pesan...");
        inputMessage.setTextColor(Color.WHITE);
        inputMessage.setHintTextColor(Color.LTGRAY);
        inputMessage.setSingleLine(true);

        bottom.addView(inputMessage, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1
        ));

        Button sendButton = new Button(this);
        sendButton.setText("KIRIM");
        bottom.addView(sendButton);

        sendButton.setOnClickListener(v -> sendMessage(sendButton));

        root.addView(bottom);
        setContentView(root);
    }

    private void sendMessage(Button sendButton) {
        String message = inputMessage.getText().toString().trim();

        if (message.isEmpty()) return;

        addMessage("Kamu", message);
        inputMessage.setText("");

        sendButton.setEnabled(false);
        addMessage("AIwolfie", "Sedang berpikir...");

        executor.execute(() -> {
            String reply;

            try {
                JSONObject request = new JSONObject();
                request.put("message", message);

                URL url = new URL(API_URL);
                HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(20000);
                connection.setReadTimeout(60000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                    "Content-Type", "application/json; charset=UTF-8"
                );

                byte[] body = request.toString().getBytes(
                    StandardCharsets.UTF_8
                );

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(body);
                }

                int responseCode = connection.getResponseCode();

                InputStream stream = responseCode >= 200 &&
                    responseCode < 300
                    ? connection.getInputStream()
                    : connection.getErrorStream();

                StringBuilder response = new StringBuilder();

                if (stream != null) {
                    try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                            stream, StandardCharsets.UTF_8
                        ))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            response.append(line);
                        }
                    }
                }

                connection.disconnect();

                if (responseCode >= 200 && responseCode < 300) {
                    JSONObject result =
                        new JSONObject(response.toString());

                    String answer = result.optString(
                        "reply", "AI tidak memberikan jawaban."
                    );

                    String engine = result.optString(
                        "engine", "AI"
                    );

                    reply = engine + ":\n" + answer;
                } else {
                    reply = "Server mengalami gangguan. Kode: "
                        + responseCode;
                }

            } catch (Exception e) {
                reply = "Gagal terhubung ke server. Periksa internet "
                    + "dan coba lagi.";
            }

            final String finalReply = reply;

            mainHandler.post(() -> {
                int count = chatLayout.getChildCount();

                if (count > 0) {
                    chatLayout.removeViewAt(count - 1);
                }

                addMessage("AIwolfie", finalReply);
                sendButton.setEnabled(true);
            });
        });
    }

    private void addMessage(String sender, String message) {
        TextView text = new TextView(this);
        text.setText(sender + ":\n" + message);
        text.setTextColor(Color.WHITE);
        text.setTextSize(16);
        text.setPadding(15, 12, 15, 12);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );

        params.setMargins(0, 5, 0, 5);
        chatLayout.addView(text, params);

        scrollView.post(() ->
            scrollView.fullScroll(ScrollView.FOCUS_DOWN)
        );
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
