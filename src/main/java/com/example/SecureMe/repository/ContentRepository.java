package com.example.SecureMe.repository;

import com.example.SecureMe.model.Content;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContentRepository extends JpaRepository<Content, Long> {
    List<Content> findByCategory(String category);
    List<Content> findByAuthor(String author);
}