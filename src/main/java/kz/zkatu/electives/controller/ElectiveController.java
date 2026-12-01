package kz.zkatu.electives.controller;

import kz.zkatu.electives.model.Course;
import kz.zkatu.electives.model.RecommendationRequest;
import kz.zkatu.electives.service.AiRecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/electives")
public class ElectiveController {

    private final AiRecommendationService aiService;

    public ElectiveController(AiRecommendationService aiService) {
        this.aiService = aiService;
    }

    @GetMapping
    public List<Course> getAllCourses() {
        return aiService.getAllCourses();
    }

    @PostMapping("/recommend")
    public List<Course> getRecommendations(@RequestBody RecommendationRequest request) {
        return aiService.recommend(request);
    }

    @PostMapping("/chat")
    public Map<String, String> chatWithAi(@RequestBody Map<String, String> payload) {
        String question = payload.getOrDefault("message", "");
        String reply = aiService.askAiAdvisor(question);
        return Map.of("reply", reply);
    }
}
