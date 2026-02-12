package com.unionsai.airephraser.ChatClient;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class OpenAiResponse {
    @SerializedName("choices")
    public List<Choice> choices;

    public OpenAiResponse(List<Choice> choices) {
        this.choices = choices;
    }

    public class Choice {
        @SerializedName("text")
        private String text;

        @SerializedName("finish_reason")
        private String finishReason;

        @SerializedName("index")
        private int index;

        @SerializedName("message")
        private Message message;

        public String getText() {
            return text;
        }

        public String getFinishReason() {
            return finishReason;
        }

        public int getIndex() {
            return index;
        }

        public Message getMessage() {
            return message;
        }
    }

    public class Message {
        @SerializedName("role")
        private String role;

        @SerializedName("content")
        private String content;

        public String getRole() {
            return role;
        }

        public String getContent() {
            return content;
        }
    }
}
