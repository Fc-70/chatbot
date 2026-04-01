package com.example.aichatbotii;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// GUAVA IMPORTS
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;

// GOOGLE AI IMPORTS (The specific Java paths)
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView chatTextView;
    private EditText messageInput;
    private GenerativeModelFutures model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chatTextView = findViewById(R.id.chatTextView);
        messageInput = findViewById(R.id.messageInput);
        Button sendButton = findViewById(R.id.sendButton);

        // 1. Initialize the model directly
        // Replace "YOUR_API_KEY" with your actual key from Google AI Studio
        GenerativeModel gm = new GenerativeModel("gemini-2.5-flash-lite", "AIzaSyCWpouO8bMjMgVNcmB1RWnDkmqHxs2fv20");
        model = GenerativeModelFutures.from(gm);

        sendButton.setOnClickListener(v -> {
            String text = messageInput.getText().toString().trim();
            if (!text.isEmpty()) {
                chatTextView.append("\n\nYou: " + text + "\n\nThinking...");
                askGemini(text);
                messageInput.setText("");
            }
        });
    }

    private void askGemini(String userText) {
        Content content = new Content.Builder()
                .addText(userText)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);
        Executor executor = Executors.newSingleThreadExecutor();

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                runOnUiThread(() -> {
                    String output = result.getText();
                    chatTextView.append("\nGemini: " + (output != null ? output : "No response"));
                });
            }

            @Override
            public void onFailure(@NonNull Throwable t) {
                runOnUiThread(() -> chatTextView.append("\nError: " + t.getMessage()));
            }
        }, executor);
    }
}