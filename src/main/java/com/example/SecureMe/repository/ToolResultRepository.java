package com.example.SecureMe.repository;

import com.example.SecureMe.model.ToolResult;
import com.example.SecureMe.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ToolResultRepository extends JpaRepository<ToolResult, Long> {
    // ── METHOD 1 ──────────────────────────────────────────────────────
    // Used by: HistoryController (to show a user all their history, paginated)
    Page<ToolResult> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);


    // ── METHOD 2 ──────────────────────────────────────────────────────
    // Used by: HistoryController (when user filters by a specific tool)
    Page<ToolResult> findByUserAndToolNameOrderByCreatedAtDesc(User user, String toolName, Pageable pageable);


    // ── METHOD 3 ──────────────────────────────────────────────────────
    // Used by: AdminController (to show recent 5 tool runs on dashboard)
    Page<ToolResult> findAllByOrderByCreatedAtDesc(Pageable pageable);


    // ── METHOD 4 ──────────────────────────────────────────────────────
    // Used by: AdminController (to count how many tool runs happened TODAY)
    @Query("SELECT COUNT(t) FROM ToolResult t WHERE t.createdAt >= :startOfDay")
    long countByCreatedAtAfter(LocalDateTime startOfDay);


    // ── METHOD 5 ──────────────────────────────────────────────────────
    // Used by: AdminController (count high-risk results today)
    @Query("SELECT COUNT(t) FROM ToolResult t WHERE t.createdAt >= :startOfDay AND t.result LIKE '%HIGH%'")
    long countHighRiskAfter(LocalDateTime startOfDay);
}