package com.unionsai.airephraser.ChatClient;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RequestBody {

    @SerializedName("model")
    public final String model;
    @SerializedName("temperature")
    public final float temperature;
    @SerializedName("max_tokens")
    public final Integer max_tokens;

    @SerializedName("messages")
    private List<Message> messages;


    public RequestBody(String model, float temperature, int max_tokens, List<Message> messages) {
        this.model = model;
        this.temperature = temperature;
        this.max_tokens = max_tokens;
        this.messages = messages;
    }


    public static class Message {

        @SerializedName("role")
        private String role;

        @SerializedName("content")
        private String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }
}
