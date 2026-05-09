package com.example.SecureMe.repository;

import com.example.SecureMe.model.ToolResult;
import com.example.SecureMe.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

// JpaRepository<ToolResult, Long>:
//   → ToolResult = the entity (table) this repo manages
//   → Long       = the type of the primary key (id)
// This automatically gives us: save(), findAll(), findById(), delete(), count() etc.
public interface ToolResultRepository extends JpaRepository<ToolResult, Long> {

    // ══════════════════════════════════════════════════════════════════
    // HOW SPRING QUERY METHODS WORK:
    // Spring reads the METHOD NAME and auto-generates the SQL for you.
    // You never write SQL — just name the method correctly.
    //
    // Pattern:  findBy[Field][Condition][OrderBy][Field][Direction]
    //
    // Example:  findByUserOrderByCreatedAtDesc
    //           └──┬──┘└───┬──┘└────────────┬──────────────────────┘
    //         "find" "where user=" "order by created_at DESC"
    // ══════════════════════════════════════════════════════════════════


    // ── METHOD 1 ──────────────────────────────────────────────────────
    // Used by: HistoryController (to show a user all their history, paginated)
    //
    // SQL equivalent:
    //   SELECT * FROM tool_results
    //   WHERE user_id = ?
    //   ORDER BY created_at DESC
    //   LIMIT ? OFFSET ?         ← pagination handled by Pageable
    //
    // Page<ToolResult> = a "page slice" of results (not the full list)
    //   it contains: the items, total pages, current page number, etc.
    // Pageable = tells Spring: "give me page 2, 10 items per page"
    Page<ToolResult> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);


    // ── METHOD 2 ──────────────────────────────────────────────────────
    // Used by: HistoryController (when user filters by a specific tool)
    //
    // SQL equivalent:
    //   SELECT * FROM tool_results
    //   WHERE user_id = ?
    //   AND tool_name = ?
    //   ORDER BY created_at DESC
    //   LIMIT ? OFFSET ?
    //
    // toolName values: "password", "link", "email", "breach"
    Page<ToolResult> findByUserAndToolNameOrderByCreatedAtDesc(User user, String toolName, Pageable pageable);


    // ── METHOD 3 ──────────────────────────────────────────────────────
    // Used by: AdminController (to show recent 5 tool runs on dashboard)
    //
    // SQL equivalent:
    //   SELECT * FROM tool_results
    //   ORDER BY created_at DESC
    //   LIMIT ? OFFSET ?
    //
    // We pass Pageable with size=5 to get only the latest 5
    Page<ToolResult> findAllByOrderByCreatedAtDesc(Pageable pageable);


    // ── METHOD 4 ──────────────────────────────────────────────────────
    // Used by: AdminController (to count how many tool runs happened TODAY)
    //
    // @Query = when the method name would be too long/complex,
    //          we write JPQL (Java Persistence Query Language) manually.
    //
    // JPQL is like SQL but uses CLASS names (ToolResult) and FIELD names (createdAt)
    // instead of table names (tool_results) and column names (created_at)
    //
    // :startOfDay = a parameter we pass in (see AdminController usage)
    // SQL equivalent:
    //   SELECT COUNT(*) FROM tool_results WHERE created_at >= ?
    @Query("SELECT COUNT(t) FROM ToolResult t WHERE t.createdAt >= :startOfDay")
    long countByCreatedAtAfter(LocalDateTime startOfDay);


    // ── METHOD 5 ──────────────────────────────────────────────────────
    // Used by: AdminController (count high-risk results today)
    //
    // "High risk" means the result string contains the word "HIGH"
    // (Python tools return JSON like: {"riskLevel": "HIGH", ...})
    //
    // JPQL LIKE works same as SQL LIKE
    // '%HIGH%' means: contains "HIGH" anywhere in the string
    //
    // SQL equivalent:
    //   SELECT COUNT(*) FROM tool_results
    //   WHERE created_at >= ?
    //   AND result LIKE '%HIGH%'
    @Query("SELECT COUNT(t) FROM ToolResult t WHERE t.createdAt >= :startOfDay AND t.result LIKE '%HIGH%'")
    long countHighRiskAfter(LocalDateTime startOfDay);
}