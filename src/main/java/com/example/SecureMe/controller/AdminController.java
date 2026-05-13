package com.example.SecureMe.controller;
import com.example.SecureMe.DTO.LoginDTO;
import com.example.SecureMe.model.Content;
import com.example.SecureMe.model.User;
import com.example.SecureMe.repository.ContentRepository;
import com.example.SecureMe.repository.ToolResultRepository;
import com.example.SecureMe.repository.UserRepository;
import com.example.SecureMe.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ToolResultRepository toolResultRepository;

    @Autowired
    private ContentRepository contentRepository;

    private boolean isAdmin(HttpSession session) {
        User admin = (User) session.getAttribute("admin");
        return admin != null && "ADMIN".equals(admin.getRole());
    }

    // ── Auth ──────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String showAdminLoginForm() {
        return "admin/adminlogin";
    }

    @PostMapping("/login")
    public String loginAdmin(
            @ModelAttribute LoginDTO loginDTO,
            Model model,
            HttpSession session) {

        User admin = userService.loginUser(loginDTO);

        if (admin == null || !"ADMIN".equals(admin.getRole())) {
            model.addAttribute("error", "Invalid email or password!");
            return "admin/adminlogin";
        }

        session.setAttribute("admin", admin);
        return "redirect:/admin";
    }

    @GetMapping("/logout")
    public String logoutAdmin(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    // ── Profile ───────────────────────────────────────────────────────

    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("admin", session.getAttribute("admin"));
        return "admin/adminprofile";
    }

    // ── Dashboard ─────────────────────────────────────────────────────

    @GetMapping({"", "/dashboard"})
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();

        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount",     userRepository.count());
        stats.put("toolRunsToday", toolResultRepository.countByCreatedAtAfter(startOfDay));
        stats.put("contentCount",  contentRepository.count());
        stats.put("highRiskCount", toolResultRepository.countHighRiskAfter(startOfDay));

        List recentUsers = userRepository
                .findAll(PageRequest.of(0, 5))
                .getContent();

        model.addAttribute("stats",       stats);
        model.addAttribute("recentUsers", recentUsers != null ? recentUsers : List.of());
        model.addAttribute("admin",       session.getAttribute("admin"));

        return "admin/dashboard";
    }

    // ── Users ─────────────────────────────────────────────────────────

    @GetMapping("/users")
    public String manageUsers(
            @RequestParam(defaultValue = "0") int    page,
            @RequestParam(required = false)   String q,
            @RequestParam(required = false)   String role,
            HttpSession session,
            Model model) {

        if (!isAdmin(session)) return "redirect:/admin/login";

        Page<User> usersPage = userRepository.findAll(PageRequest.of(page, 10));

        model.addAttribute("users",       usersPage.getContent());
        model.addAttribute("currentPage", usersPage.getNumber());
        model.addAttribute("totalPages",  usersPage.getTotalPages());
        model.addAttribute("searchQuery", q);
        model.addAttribute("filterRole",  role);
        model.addAttribute("admin",       session.getAttribute("admin"));

        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String toggleRole(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";

        userRepository.findById(id).ifPresent(user -> {
            user.setRole("ADMIN".equals(user.getRole()) ? "USER" : "ADMIN");
            userRepository.save(user);
        });

        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";

        // Delete user's tool results first, then delete the user
        toolResultRepository.deleteByUserId(id);
        userRepository.deleteById(id);

        return "redirect:/admin/users";
    }

    // ── Content ───────────────────────────────────────────────────────

    @GetMapping("/content")
    public String manageContent(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("contentList", contentRepository.findAll());
        model.addAttribute("admin",       session.getAttribute("admin"));
        return "admin/content";
    }

    @GetMapping("/content/add")
    public String showAddContentForm(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        model.addAttribute("contentForm", new Content());
        model.addAttribute("isEdit",      false);
        model.addAttribute("admin",       session.getAttribute("admin"));
        return "admin/content-form";
    }

    @PostMapping("/content/add")
    public String saveContent(@ModelAttribute("contentForm") Content content,
                              HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        if (content.getSummary()     == null || content.getSummary().isBlank())     content.setSummary(content.getTitle());
        if (content.getAccentColor() == null || content.getAccentColor().isBlank()) content.setAccentColor("#6c757d");
        if (content.getIcon()        == null || content.getIcon().isBlank())        content.setIcon("bi-file-earmark-text");
        if (content.getToolHref()    == null || content.getToolHref().isBlank())    content.setToolHref("#");
        contentRepository.save(content);
        return "redirect:/admin/content";
    }

    @GetMapping("/content/edit/{id}")
    public String showEditContentForm(@PathVariable Long id, HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        Content content = contentRepository.findById(id).orElse(null);
        if (content == null) return "redirect:/admin/content";
        model.addAttribute("contentForm", content);
        model.addAttribute("isEdit",      true);
        model.addAttribute("admin",       session.getAttribute("admin"));
        return "admin/content-form";
    }

    @PostMapping("/content/edit/{id}")
    public String updateContent(@PathVariable Long id,
                                @ModelAttribute("contentForm") Content updated,
                                HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        contentRepository.findById(id).ifPresent(existing -> {
            existing.setTitle(updated.getTitle());
            existing.setBody(updated.getBody());
            existing.setCategory(updated.getCategory());
            existing.setAuthor(updated.getAuthor());
            if (updated.getSummary()     != null && !updated.getSummary().isBlank())     existing.setSummary(updated.getSummary());
            if (updated.getAccentColor() != null && !updated.getAccentColor().isBlank()) existing.setAccentColor(updated.getAccentColor());
            if (updated.getIcon()        != null && !updated.getIcon().isBlank())        existing.setIcon(updated.getIcon());
            if (updated.getToolHref()    != null && !updated.getToolHref().isBlank())    existing.setToolHref(updated.getToolHref());
            contentRepository.save(existing);
        });
        return "redirect:/admin/content";
    }

    @PostMapping("/content/delete/{id}")
    public String deleteContent(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/admin/login";
        contentRepository.deleteById(id);
        return "redirect:/admin/content";
    }
}

