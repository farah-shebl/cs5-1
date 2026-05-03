package com.example.SecureMe.model;

import jakarta.persistence.*;

@Entity //Marks this class as a database entity (table)
@Table(name = "user") //Specifies the table name in the database
public class User {

    @Id //Primary Key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    //Auto-increment ID (handled by database)
    private Long id;

    @Column(nullable = false)
    //User's display name (cannot be null)
    private String name;

    @Column(unique = true, nullable = false)
    //Email must be unique and is required (used for login)
    private String email;

    @Column(nullable = false)
    //IMPORTANT: store only HASHED passwords (never plain text)
    private String password;

    @Column(nullable = false)
    //Role defines user permissions (USER or ADMIN)
    private String role;

    //Default constructor (required by JPA)
    public User() {}

    //Constructor for easier object creation
    public User(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    //Getters & Setters (used by Spring and JPA)

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    //Hash the password before setting it "ely hysht8l 3ala el auth"
    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}

