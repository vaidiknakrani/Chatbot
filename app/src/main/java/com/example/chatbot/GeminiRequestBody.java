package com.example.chatbot;

import java.util.Collections;
import java.util.List;

public class GeminiRequestBody {
    public List<Content> contents;

    public GeminiRequestBody(String userText) {
        Content c = new Content();
        Part p = new Part();
        p.text = userText;
        c.parts = Collections.singletonList(p);
        contents = Collections.singletonList(c);
    }

    public static class Content {
        public List<Part> parts;
    }

    public static class Part {
        public String text;
    }
}