package com.example.SecureMe.controller;

import com.example.SecureMe.model.ToolResult;
import com.example.SecureMe.model.User;
import com.example.SecureMe.repository.ToolResultRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

// ══════════════════════════════════════════════════════════════════════
// WHAT CHANGED FROM THE OLD VERSION — SUMMARY
//
//  OLD                            NEW (fixed)
//  ─────────────────────────────────────────────────────────────────
//  returns List<ToolResult>       returns Page<ToolResult>   (pagination)
//  model attr: "history"          model attr: "historyList"  (matches HTML)
//  no "page" param                reads ?page=0 from URL     (pagination)
//  no "tool" filter               reads ?tool=password       (filter)
//  no totalPages / currentPage    sends both to HTML         (pagination)
// ══════════════════════════════════════════════════════════════════════

@Controller
public class HistoryController {

    @Autowired
    private ToolResultRepository toolResultRepository;

    // How many rows to show per page
    // Change this number to show more or fewer rows
    private static final int PAGE_SIZE = 10;

    // ── GET /history ──────────────────────────────────────────────────
    // URL examples:
    //   /history                       → page 0, no filter
    //   /history?page=1                → page 1, no filter
    //   /history?tool=password         → page 0, only password results
    //   /history?tool=link&page=2      → page 2, only link results
    //
    // @RequestParam(required = false) means the param is OPTIONAL
    //   → if not in the URL, Spring sets it to the defaultValue
    @GetMapping("/history")
    public String showHistory(
            @RequestParam(required = false) String tool,          // ?tool=password (optional filter)
            @RequestParam(defaultValue = "0") int page,           // ?page=0 (default = first page)
            HttpSession session,
            Model model) {

        // ── Step 1: Security check ────────────────────────────────────
        // Get the logged-in user from the session.
        // If nobody is logged in → redirect to login page.
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // ── Step 2: Build a Pageable object ───────────────────────────
        // Pageable tells Spring: "give me PAGE number X, with PAGE_SIZE items"
        //
        // PageRequest.of(page, PAGE_SIZE):
        //   page      = which page to fetch (0 = first, 1 = second, ...)
        //   PAGE_SIZE = how many rows per page (we set 10 above)
        //
        // Example: PageRequest.of(0, 10) → rows 1–10
        //          PageRequest.of(1, 10) → rows 11–20
        Pageable pageable = PageRequest.of(page, PAGE_SIZE);

        // ── Step 3: Fetch results (with or without filter) ────────────
        // Page<ToolResult> is a special object that contains:
        //   .getContent()      → the List of rows for this page
        //   .getTotalPages()   → total number of pages
        //   .getNumber()       → current page number (0-based)
        //   .isEmpty()         → true if no results found
        //
        // We check if "tool" filter is active:
        //   - tool is null       → user wants ALL tools → use findByUser...
        //   - tool is "password" → filter by tool name → use findByUserAndToolName...
        Page<ToolResult> historyPage;

        if (tool != null && !tool.isEmpty()) {
            // FILTERED: only results for the selected tool
            // SQL: SELECT * FROM tool_results
            //      WHERE user_id = ? AND tool_name = ?
            //      ORDER BY created_at DESC
            //      LIMIT 10 OFFSET (page * 10)
            historyPage = toolResultRepository
                    .findByUserAndToolNameOrderByCreatedAtDesc(user, tool, pageable);
        } else {
            // NO FILTER: all results for this user
            // SQL: SELECT * FROM tool_results
            //      WHERE user_id = ?
            //      ORDER BY created_at DESC
            //      LIMIT 10 OFFSET (page * 10)
            historyPage = toolResultRepository
                    .findByUserOrderByCreatedAtDesc(user, pageable);
        }

        // ── Step 4: Pass everything to history.html ───────────────────
        //
        // IMPORTANT: The attribute NAMES here must exactly match
        //            what history.html uses with th:text / th:each / th:if
        //
        // history.html uses:
        //   ${historyList}   → the list of ToolResult rows for this page
        //   ${currentPage}   → which page we're on (for pagination buttons)
        //   ${totalPages}    → total pages (for pagination loop)
        //   ${filterTool}    → which tool is selected (for active button style)

        // historyPage.getContent() = the actual List<ToolResult> for this page
        model.addAttribute("historyList",  historyPage.getContent());

        // historyPage.getNumber() = current page index (0, 1, 2, ...)
        model.addAttribute("currentPage",  historyPage.getNumber());

        // historyPage.getTotalPages() = how many pages exist in total
        model.addAttribute("totalPages",   historyPage.getTotalPages());

        // tool = the filter value from the URL (?tool=password)
        // may be null if no filter is active — HTML checks for null too
        model.addAttribute("filterTool",   tool);

        // user = pass the logged-in user (used in navbar etc.)
        model.addAttribute("user",         user);

        // ── Step 5: Return the template name ─────────────────────────
        // Spring looks for: src/main/resources/templates/history.html
        return "history";
    }
}
