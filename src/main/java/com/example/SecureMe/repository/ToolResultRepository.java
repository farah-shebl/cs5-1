package com.example.SecureMe.repository;

import com.example.SecureMe.model.ToolResult;
import com.example.SecureMe.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ToolResultRepository extends JpaRepository<ToolResult, Long> {}