package com.example.SecureMe.model;

import jakarta.persistence.*;

@Entity
@Table(name = "content")
public class Content {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String author;

    private String accentColor;
    private String icon;
    private String toolHref;

    public Content() {}

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getSummary() { return summary; }
    public String getCategory() { return category; }
    public String getAuthor() { return author; }
    public String getAccentColor() { return accentColor; }
    public String getIcon() { return icon; }
    public String getToolHref() { return toolHref; }

    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setBody(String body) { this.body = body; }
    public void setSummary(String summary) { this.summary = summary; }
    public void setCategory(String category) { this.category = category; }
    public void setAuthor(String author) { this.author = author; }
    public void setAccentColor(String accentColor) { this.accentColor = accentColor; }
    public void setIcon(String icon) { this.icon = icon; }
    public void setToolHref(String toolHref) { this.toolHref = toolHref; }
}