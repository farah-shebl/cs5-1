package com.example.SecureMe.repository;

import com.example.SecureMe.model.ToolResult;
import com.example.SecureMe.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public interface ToolResultRepository extends JpaRepository<ToolResult, Long> {

    Page<ToolResult> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);

    Page<ToolResult> findByUserAndToolNameOrderByCreatedAtDesc(User user, String toolName, Pageable pageable);

    Page<ToolResult> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @Query("SELECT COUNT(t) FROM ToolResult t WHERE t.createdAt >= :startOfDay")
    long countByCreatedAtAfter(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT COUNT(t) FROM ToolResult t WHERE t.createdAt >= :startOfDay AND t.result LIKE '%HIGH%'")
    long countHighRiskAfter(@Param("startOfDay") LocalDateTime startOfDay);

    @Transactional
    @Modifying
    @Query("DELETE FROM ToolResult tr WHERE tr.user.id = :userId")
    void deleteByUserId(Long userId);
}