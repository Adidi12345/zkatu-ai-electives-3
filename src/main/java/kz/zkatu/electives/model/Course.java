package kz.zkatu.electives.model;

import java.util.List;

public class Course {
    private String code;
    private String title;
    private String institute;
    private int credits;
    private String semester;
    private String description;
    private String careerOutcome;
    private List<String> tags;
    private int matchScore;
    private String aiReason;

    public Course(String code, String title, String institute, int credits, String semester,
                  String description, String careerOutcome, List<String> tags) {
        this.code = code;
        this.title = title;
        this.institute = institute;
        this.credits = credits;
        this.semester = semester;
        this.description = description;
        this.careerOutcome = careerOutcome;
        this.tags = tags;
        this.matchScore = 0;
    }

    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getInstitute() { return institute; }
    public int getCredits() { return credits; }
    public String getSemester() { return semester; }
    public String getDescription() { return description; }
    public String getCareerOutcome() { return careerOutcome; }
    public List<String> getTags() { return tags; }
    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }
    public String getAiReason() { return aiReason; }
    public void setAiReason(String aiReason) { this.aiReason = aiReason; }
}
