package kz.zkatu.electives.model;

import java.util.List;

public class RecommendationRequest {
    private String institute;
    private String careerGoal;
    private List<String> interests;

    public String getInstitute() { return institute; }
    public void setInstitute(String institute) { this.institute = institute; }
    public String getCareerGoal() { return careerGoal; }
    public void setCareerGoal(String careerGoal) { this.careerGoal = careerGoal; }
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }
}
