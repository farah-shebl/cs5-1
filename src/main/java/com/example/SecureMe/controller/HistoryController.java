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
import org.springframework.web.bind.annotation.PathVariable;   //needed for /history/{id}
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HistoryController {

    @Autowired
    private ToolResultRepository toolResultRepository;

    private static final int PAGE_SIZE = 10;

    @GetMapping("/history")
    public String showHistory(
            @RequestParam(required = false) String tool,
            @RequestParam(defaultValue = "0") int page,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Pageable pageable = PageRequest.of(page, PAGE_SIZE);

        Page<ToolResult> historyPage;

        if (tool != null && !tool.isEmpty()) {
            historyPage = toolResultRepository
                    .findByUserAndToolNameOrderByCreatedAtDesc(user, tool, pageable);
        } else {
            historyPage = toolResultRepository
                    .findByUserOrderByCreatedAtDesc(user, pageable);
        }

        model.addAttribute("historyList",  historyPage.getContent());
        model.addAttribute("currentPage",  historyPage.getNumber());
        model.addAttribute("totalPages",   historyPage.getTotalPages());
        model.addAttribute("filterTool",   tool);
        model.addAttribute("user",         user);

        return "history";
    }


    // /history/{id} but the route did not exist, causing a 404 on every click.
    @GetMapping("/history/{id}")
    public String showHistoryDetail(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        java.util.Optional<ToolResult> entry = toolResultRepository.findById(id);

        // Security: only let the owner view their own result
        if (entry.isEmpty() || !entry.get().getUser().getId().equals(user.getId())) {
            return "redirect:/history";
        }

        model.addAttribute("entry", entry.get());
        model.addAttribute("user",  user);
        return "history-detail";
    }
}