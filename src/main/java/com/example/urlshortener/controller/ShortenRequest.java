package com.example.urlshortener.controller;

// Plain class representing the JSON body: { "url": "https://..." }
public class ShortenRequest {

    private String url;

    public ShortenRequest() {
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
