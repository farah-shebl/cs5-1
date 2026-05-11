package com.example.SecureMe.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity // Marks this class as a database entity (table)
@Table(name = "tool_results") // Specifies the table name in the database
public class ToolResult {

    @Id // Primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // Auto-increment ID (handled by database)
    private Long id;

    @ManyToOne // Many results can belong to ONE user
    @JoinColumn(name = "user_id", nullable = false)
    // Creates a foreign key column: user_id → user.id
    private User user;

    @Column(nullable = false)
    // Which tool was used: "password", "link", "email", or "breach"
    private String toolName;

    @Column(nullable = false, columnDefinition = "TEXT")
    // What the user submitted (use "[hidden]" for passwords, never save plain text)
    private String inputData;

    @Column(nullable = false, columnDefinition = "TEXT")
    // The full JSON result returned by Python, stored as a String
    // Example: "{strength=Strong, score=4, feedback=[]}"
    private String result;

    @Column(nullable = false)
    // Automatically set to current date/time when the record is saved
    private LocalDateTime createdAt;

    // @PrePersist runs automatically just before JPA saves this object
    // You never call this yourself — JPA calls it for you
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // Default constructor (required by JPA)
    public ToolResult() {}

    // Constructor for easier object creation
    public ToolResult(User user, String toolName, String inputData, String result) {
        this.user = user;
        this.toolName = toolName;
        this.inputData = inputData;
        this.result = result;
    }

    // Getters & Setters (used by Spring and JPA)

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }

    public String getInputData() {
        return inputData;
    }

    public void setInputData(String inputData) {
        this.inputData = inputData;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // No setCreatedAt — @PrePersist handles this automatically

    public String getRiskLevel() {

        if (result == null || result.isBlank()) return "—";

        String r = result.toLowerCase();

        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("level=([a-z]+)")
                .matcher(r);

        if (m.find()) {
            return m.group(1).toUpperCase();
        }

        return "—";
    }

}

