package com.unionsai.airephraser.ChatClient;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface OpenAIAPIService {

    @Headers({
            "Content-Type: application/json",
            "Authorization: Bearer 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" // replace YOUR_API_KEY with your actual API key
    })

    @POST("v1/chat/completions")
    Call<String> getCompletion(@Body RequestBody body);
}
