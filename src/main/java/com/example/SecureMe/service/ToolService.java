package com.example.SecureMe.service;

import com.example.SecureMe.model.ToolResult;
import com.example.SecureMe.model.User;
import com.example.SecureMe.repository.ToolResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class ToolService {

    @Autowired
    private ToolResultRepository toolResultRepository;

    @Autowired
    private RestTemplate restTemplate;

    private static final String PYTHON_BASE = "http://localhost:5000";


    public PasswordResult analyzePassword(String password, User user) {

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("password", password);

        @SuppressWarnings("unchecked")
        Map<String, Object> pythonResponse = (Map<String, Object>)
                restTemplate.postForObject(PYTHON_BASE + "/analyze-password", requestBody, Map.class);

        // Python now returns exactly what HTML needs — no translation required
        String level    = (String)  pythonResponse.get("level");
        int    score    = (Integer) pythonResponse.get("score");

        @SuppressWarnings("unchecked")
        List<String> feedback = (List<String>) pythonResponse.get("feedback");

        if (user != null) {
            ToolResult tr = new ToolResult(user, "password", "[hidden]", pythonResponse.toString());
            toolResultRepository.save(tr);
        }

        return new PasswordResult(level, score, feedback);
    }


    public LinkResult checkLink(String url, User user) {

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("url", url);

        @SuppressWarnings("unchecked")
        Map<String, Object> pythonResponse = (Map<String, Object>)
                restTemplate.postForObject(PYTHON_BASE + "/check-link", requestBody, Map.class);

        // Python now returns exactly what HTML needs — no translation required
        String level       = (String) pythonResponse.get("level");
        String explanation = (String) pythonResponse.get("explanation");
        String inputData   = (String) pythonResponse.get("inputData");

        @SuppressWarnings("unchecked")
        List<String> flags = (List<String>) pythonResponse.get("flags");

        if (user != null) {
            ToolResult tr = new ToolResult(user, "link", url, pythonResponse.toString());
            toolResultRepository.save(tr);
        }

        return new LinkResult(level, explanation, flags, inputData);
    }


    public EmailResult detectEmailScam(String emailText, User user) {

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("email_text", emailText);

        @SuppressWarnings("unchecked")
        Map<String, Object> pythonResponse = (Map<String, Object>)
                restTemplate.postForObject(PYTHON_BASE + "/detect-email", requestBody, Map.class);

        // Python now returns exactly what HTML needs — no translation required
        String level          = (String) pythonResponse.get("level");
        String highlightedEmail = (String) pythonResponse.get("highlightedEmail");

        @SuppressWarnings("unchecked")
        List<String> patterns = (List<String>) pythonResponse.get("patterns");

        String storedInput = emailText.length() > 200
                ? emailText.substring(0, 200) + "..."
                : emailText;

        if (user != null) {
            ToolResult tr = new ToolResult(user, "email", storedInput, pythonResponse.toString());
            toolResultRepository.save(tr);
        }

        return new EmailResult(level, patterns, highlightedEmail);
    }


    public BreachResult checkBreach(String identifier, User user) {

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("email", identifier);

        @SuppressWarnings("unchecked")
        Map<String, Object> pythonResponse = (Map<String, Object>)
                restTemplate.postForObject(PYTHON_BASE + "/check-breach", requestBody, Map.class);

        // Python now returns exactly what HTML needs — no translation required
        String level    = (String)  pythonResponse.get("level");
        int breachCount = (Integer) pythonResponse.getOrDefault("breachCount", 0);
        String inputData = (String) pythonResponse.get("inputData");

        @SuppressWarnings("unchecked")
        List<String> actions = (List<String>) pythonResponse.getOrDefault("actions", new ArrayList<>());

        if (user != null) {
            ToolResult tr = new ToolResult(user, "breach", identifier, pythonResponse.toString());
            toolResultRepository.save(tr);
        }

        return new BreachResult(level, breachCount, actions, inputData);
    }


    public static class PasswordResult {
        private String level;
        private int score;
        private List<String> feedback;

        public PasswordResult(String level, int score, List<String> feedback) {
            this.level    = level;
            this.score    = score;
            this.feedback = feedback;
        }

        public String getLevel()          { return level; }
        public int getScore()             { return score; }
        public List<String> getFeedback() { return feedback; }
    }

    public static class LinkResult {
        private String level;
        private String explanation;
        private List<String> flags;
        private String inputData;

        public LinkResult(String level, String explanation, List<String> flags, String inputData) {
            this.level       = level;
            this.explanation = explanation;
            this.flags       = flags;
            this.inputData   = inputData;
        }

        public String getLevel()          { return level; }
        public String getExplanation()    { return explanation; }
        public List<String> getFlags()    { return flags; }
        public String getInputData()      { return inputData; }
    }

    public static class EmailResult {
        private String level;
        private List<String> patterns;
        private String highlightedEmail;

        public EmailResult(String level, List<String> patterns, String highlightedEmail) {
            this.level            = level;
            this.patterns         = patterns;
            this.highlightedEmail = highlightedEmail;
        }

        public String getLevel()            { return level; }
        public List<String> getPatterns()   { return patterns; }
        public String getHighlightedEmail() { return highlightedEmail; }
    }

    public static class BreachResult {
        private String level;
        private int breachCount;
        private List<String> actions;
        private String inputData;

        public BreachResult(String level, int breachCount, List<String> actions, String inputData) {
            this.level       = level;
            this.breachCount = breachCount;
            this.actions     = actions;
            this.inputData   = inputData;
        }

        public String getLevel()         { return level; }
        public int getBreachCount()      { return breachCount; }
        public List<String> getActions() { return actions; }
        public String getInputData()     { return inputData; }
    }
}