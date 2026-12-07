package com.foodapp.assistant.dto;

import java.util.List;

public class AssistantQueryResponse {
    private String reply;
    private String model;
    private String ragMode;
    private List<AssistantSourceDto> sources;

    public AssistantQueryResponse() {}

    public AssistantQueryResponse(String reply, String model, String ragMode, List<AssistantSourceDto> sources) {
        this.reply = reply;
        this.model = model;
        this.ragMode = ragMode;
        this.sources = sources;
    }

    public String getReply() { return reply; }
    public String getModel() { return model; }
    public String getRagMode() { return ragMode; }
    public List<AssistantSourceDto> getSources() { return sources; }
}
