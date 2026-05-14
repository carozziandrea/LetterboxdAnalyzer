package com.andrea.letterboxdanalyzer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "tmdb")
public class TmdbProperties {

    private String apiReadToken = "";
    private String baseUrl = "https://api.themoviedb.org/3";
    private int connectTimeoutMillis = 1500;
    private int readTimeoutMillis = 2500;
    private int maxLookupEntries = 40;

    public String getApiReadToken() {
        return apiReadToken;
    }

    public void setApiReadToken(String apiReadToken) {
        this.apiReadToken = apiReadToken;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public int getConnectTimeoutMillis() {
        return connectTimeoutMillis;
    }

    public void setConnectTimeoutMillis(int connectTimeoutMillis) {
        this.connectTimeoutMillis = connectTimeoutMillis;
    }

    public int getReadTimeoutMillis() {
        return readTimeoutMillis;
    }

    public void setReadTimeoutMillis(int readTimeoutMillis) {
        this.readTimeoutMillis = readTimeoutMillis;
    }

    public int getMaxLookupEntries() {
        return maxLookupEntries;
    }

    public void setMaxLookupEntries(int maxLookupEntries) {
        this.maxLookupEntries = maxLookupEntries;
    }
}
