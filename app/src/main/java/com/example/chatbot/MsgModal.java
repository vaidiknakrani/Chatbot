package com.example.chatbot;

public class MsgModal {
    private String text;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public MsgModal(String text) {
        this.text = text;
    }
}
