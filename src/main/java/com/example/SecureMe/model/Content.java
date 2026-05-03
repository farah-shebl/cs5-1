package com.example.SecureMe.model;

import jakarta.persistence.*;

@Entity // Marks this class as a database entity (table)
@Table(name = "content") // Specifies the table name in the database
public class Content {

    @Id // Primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Auto-increment ID (handled by database)
    private Long id;

    @Column(nullable = false)
    // Title of the awareness article e.g. "What is Phishing?"
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    // Main body of the article — TEXT type holds up to 65,000 characters
    // (much larger than VARCHAR which is only 255 characters)
    private String body;

    @Column(nullable = false)
    // Groups articles by topic: "phishing", "passwords", "privacy", "malware"
    // Used to filter: show me all phishing articles
    private String category;

    @Column(nullable = false)
    // Who wrote this article — usually "Admin"
    private String author;

    // Default constructor (required by JPA)
    public Content() {}

    // Constructor for easier object creation
    public Content(String title, String body, String category, String author) {
        this.title = title;
        this.body = body;
        this.category = category;
        this.author = author;
    }

    // Getters & Setters (used by Spring and JPA)

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
}