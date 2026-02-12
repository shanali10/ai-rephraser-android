package com.unionsai.airephraser.Models;

public class ChattingModel {
    String userInputQstnText;
    String aiResponseText;
    String chattingNumber;

    public String getChattingNumber() {
        return chattingNumber;
    }

    public void setChattingNumber(String chattingNumber) {
        this.chattingNumber = chattingNumber;
    }

    public ChattingModel() {
    }

    public ChattingModel(String userInputQstnText) {
        this.userInputQstnText = userInputQstnText;
    }


    public ChattingModel(String userInputQstnText, String aiResponseText) {
        this.userInputQstnText = userInputQstnText;
        this.aiResponseText = aiResponseText;
    }

    public String getUserInputQstnText() {
        return userInputQstnText;
    }

    public void setUserInputQstnText(String userInputQstnText) {
        this.userInputQstnText = userInputQstnText;
    }

    public String getAiResponseText() {
        return aiResponseText;
    }

    public void setAiResponseText(String aiResponseText) {
        this.aiResponseText = aiResponseText;
    }
}
