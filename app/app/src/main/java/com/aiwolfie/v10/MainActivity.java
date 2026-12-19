package com.aiwolfie.v10;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.view.ViewGroup;

public class MainActivity extends Activity {

    private LinearLayout chatLayout;
    private EditText inputMessage;
    private ScrollView scrollView;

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
        status.setText("Multi-Agent AI • Demo Interface");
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

        addMessage("AIwolfie", "Halo bro! AIwolfie V10 siap. Tulis pesanmu di bawah.");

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

        sendButton.setOnClickListener(v -> {
            String message = inputMessage.getText().toString().trim();

            if (!message.isEmpty()) {
                addMessage("Kamu", message);
                addMessage("AIwolfie",
                    "Pesan diterima bro! Mesin AI belum dihubungkan. " +
                    "Koneksi AI akan ditambahkan pada tahap berikutnya.");
                inputMessage.setText("");
            }
        });

        root.addView(bottom);
        setContentView(root);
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
}
