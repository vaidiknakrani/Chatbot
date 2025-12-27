package com.example.chatbot;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String USER_KEY = "user";
    private static final String BOT_KEY  = "bot";

    // Base URL MUST end with /
    private static final String GEMINI_BASE_URL =
            "https://generativelanguage.googleapis.com/";
    private static final String GEMINI_PATH =
            "v1beta/models/gemini-flash-latest:generateContent";
    private static final String GEMINI_API_KEY =
            "AIzaSyD_lk8a03vi54qW075gZeVofavuAaj6oDs ";

    private EditText userMsgEdt;
    private ArrayList<chatsModal> chatsModalArrayList;
    private chatRVAdapter chatRVAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView chatsRV = findViewById(R.id.idRVChats);
        userMsgEdt = findViewById(R.id.idEdtMessage);
        FloatingActionButton sendMsgFAB = findViewById(R.id.idFABSend);

        chatsModalArrayList = new ArrayList<>();
        chatRVAdapter = new chatRVAdapter(chatsModalArrayList, this);

        LinearLayoutManager manager = new LinearLayoutManager(this);
        chatsRV.setLayoutManager(manager);
        chatsRV.setAdapter(chatRVAdapter);

        sendMsgFAB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String msg = userMsgEdt.getText().toString().trim();
                if (msg.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Please enter your message",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                getResponse(msg);
                userMsgEdt.setText("");
            }
        });
    }

    private void getResponse(String message) {

        // add user message
        chatsModalArrayList.add(new chatsModal(message, USER_KEY));
        chatRVAdapter.notifyDataSetChanged();

        // Retrofit client
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(GEMINI_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        RetrofitAPI retrofitAPI = retrofit.create(RetrofitAPI.class);

        GeminiRequestBody body = new GeminiRequestBody(message);

        Call<GeminiResponse> call =
                retrofitAPI.generateContent(GEMINI_PATH, GEMINI_API_KEY, body);

        call.enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(Call<GeminiResponse> call,
                                   Response<GeminiResponse> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    String errText = "";
                    try {
                        if (response.errorBody() != null) {
                            errText = response.errorBody().string();
                        }
                    } catch (IOException ignored) {
                    }

                    chatsModalArrayList.add(
                            new chatsModal("Error: " + response.code()
                                    + " " + errText, BOT_KEY));
                    chatRVAdapter.notifyDataSetChanged();
                    return;
                }

                // success
                GeminiResponse res = response.body();
                String reply = "No reply";

                if (res != null
                        && res.candidates != null
                        && !res.candidates.isEmpty()
                        && res.candidates.get(0).content != null
                        && res.candidates.get(0).content.parts != null
                        && !res.candidates.get(0).content.parts.isEmpty()
                        && res.candidates.get(0).content.parts.get(0).text != null) {

                    reply = res.candidates.get(0).content.parts.get(0).text;
                }

                chatsModalArrayList.add(new chatsModal(reply, BOT_KEY));
                chatRVAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<GeminiResponse> call, Throwable t) {
                chatsModalArrayList.add(
                        new chatsModal("Failed: " + t.getMessage(), BOT_KEY));
                chatRVAdapter.notifyDataSetChanged();
            }
        });
    }
}