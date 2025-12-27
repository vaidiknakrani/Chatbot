package com.example.chatbot;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface RetrofitAPI {

    @POST("{path}")
    Call<GeminiResponse> generateContent(
            @Path(value = "path", encoded = true) String path,
            @Query("key") String apiKey,
            @Body GeminiRequestBody body
    );
}