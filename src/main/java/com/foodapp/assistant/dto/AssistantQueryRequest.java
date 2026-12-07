package com.foodapp.assistant.dto;

public class AssistantQueryRequest {
    private String query;
    private String model;

    public AssistantQueryRequest() {}

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
}
