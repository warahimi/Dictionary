package com.cwc.dictionary.dto;

/** Simple request object to carry the user's prompt */
public class AskRequest {
    private String prompt;

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
}
