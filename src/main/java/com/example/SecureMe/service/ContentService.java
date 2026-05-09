package com.example.SecureMe.service;

import com.example.SecureMe.model.Content;
import com.example.SecureMe.repository.ContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ContentService {

    @Autowired
    private ContentRepository contentRepository;

    public List<Content> getAllContent() {
        return contentRepository.findAll();
    }

    public Content getContentById(Long id) {
        Optional<Content> result = contentRepository.findById(id);
        if (result.isPresent()) {
            return result.get();
        }
        return null;
    }

    public List<Content> getContentByCategory(String category) {
        return contentRepository.findByCategory(category);
    }

    public List<Content> getFeaturedContent() {
        List<Content> all = contentRepository.findAll();
        int size = Math.min(3, all.size());
        return all.subList(0, size);
    }

    public List<String> getAllCategories() {
        return contentRepository.findAll()
                .stream()
                .map(Content::getCategory)
                .distinct()
                .toList();
    }

    public Content saveContent(Content content) {
        return contentRepository.save(content);
    }
}