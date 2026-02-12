package com.unionsai.airephraser.ChatClient;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OpenAiApi {

    @POST("/v1/chat/completions")
    Call<OpenAiResponse> completeText(@Body RequestBody request);
}
