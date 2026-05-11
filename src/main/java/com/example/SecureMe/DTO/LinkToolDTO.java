package com.example.SecureMe.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LinkToolDTO {
    @NotBlank(message = "Please enter a URL to check.")
    @Size(max = 2048, message = "URL must not exceed 2048 characters.")
    private String url;

    public String getUrl() {return url;}

    public void setUrl(String url) {this.url = (url != null) ? url.trim() : url;}
}