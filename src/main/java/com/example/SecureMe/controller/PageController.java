package com.example.SecureMe.controller;

import com.example.SecureMe.model.Content;
import com.example.SecureMe.model.User;
import com.example.SecureMe.service.ContentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class PageController {

    @Autowired
    private ContentService contentService;

    // ── EL HOME PAGE ──
    // EL URL: /home
    // byb3at featuredTopics → btzhar fe section el awareness fel home page
    @GetMapping({"/home", "/"})
    public String home(HttpSession session, Model model) {

        //User user = (User) session.getAttribute("user");

        //if (user == null) {
          //  return "redirect:/login";
        //}

        List<Content> featuredTopics = contentService.getFeaturedContent();

        model.addAttribute("featuredTopics", featuredTopics);
        //model.addAttribute("user", user);

        return "home";
    }

    //show about page
    @GetMapping("/about")
    public String showAbout() { return "about"; }

    // ── SAF7ET LIST EL AWARENESS ──
    // EL URL: /awareness  OR  /awareness?category=phishing
    // byb3at topics (el articles) + categories (3shan filter buttons)
    @GetMapping("/awareness")
    public String awarenessIndex(
            @RequestParam(required = false) String category,
            HttpSession session,
            Model model) {

        //User user = (User) session.getAttribute("user");

        //if (user == null) {
          //  return "redirect:/login";
        //}

        // law fe category filter mtfa3al → hat articles bta3et el category دي بس
        // law mafesh filter → hat kol el articles
        List<Content> topics;

        if (category != null && !category.isEmpty()) {
            topics = contentService.getContentByCategory(category);
        } else {
            topics = contentService.getAllContent();
        }

        // kol asmاء el categories mn gheir takrar 3shan el filter buttons fo2
        List<String> categories = contentService.getAllCategories();

        model.addAttribute("topics", topics);
        model.addAttribute("categories", categories);
        //model.addAttribute("user", user);
        model.addAttribute("category", category);

        return "awareness/index";
    }

    // ── SAF7ET ARTICLE WA7ED ──
    // EL URL: /awareness/3  (el ra2m da howa el article id)
    // byb3at topic (article wa7ed) + relatedTopics (fel sidebar)
    @GetMapping("/awareness/{id}")
    public String awarenessDetail(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        //User user = (User) session.getAttribute("user");

        //if (user == null) {
          //  return "redirect:/login";
        //}

        Content topic = contentService.getContentById(id);

        if (topic == null) {
            return "redirect:/awareness";
        }

        // bygeb articles mn nafs el category
        // w byshil el article الحالي
        // w a2sa 7aga 4 articles
        List<Content> relatedTopics = contentService
                .getContentByCategory(topic.getCategory())
                .stream()
                .filter(c -> !c.getId().equals(id))
                .limit(4)
                .toList();

        model.addAttribute("topic", topic);
        model.addAttribute("relatedTopics", relatedTopics);
        //model.addAttribute("user", user);

        return "awareness/topic";
    }

}