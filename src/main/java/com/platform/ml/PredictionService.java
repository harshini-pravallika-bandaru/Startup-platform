package com.platform.ml;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.platform.model.Startup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class PredictionService {

    @Value("${anthropic.api.key:}")
    private String anthropicApiKey;

    @Value("${anthropic.model:claude-sonnet-4-20250514}")
    private String model;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public PredictionResult predictSuccess(Startup startup) {
        try {
            return callPythonModel(startup);
        } catch (Exception e) {
            log.warn("Python model unavailable: {}. Using rule-based fallback.", e.getMessage());
            return ruleBasedPrediction(startup);
        }
    }

    private PredictionResult callPythonModel(Startup startup) throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("linkedin_followers",                  sl(startup.getLinkedinFollowers()));
        payload.put("timelapse_until_fifth_year",          sd(startup.getTimelapseUntilFifthYear()));
        payload.put("employees_on_linkedin",               si(startup.getEmployeesOnLinkedin()));
        payload.put("twitter_followers",                   sl(startup.getTwitterFollowers()));
        payload.put("last_round_investors_count",          si(startup.getLastRoundInvestorsCount()));
        payload.put("last_raised_amount",                  sd(startup.getLastRaisedAmount()));
        payload.put("investor_count",                      si(startup.getInvestorCount()));
        payload.put("lead_investor_count",                 si(startup.getLeadInvestorCount()));
        payload.put("total_funding_amount",                sd(startup.getTotalFundingAmount()));
        payload.put("founders_count",                      si(startup.getFoundersCount()));
        payload.put("round_count",                         si(startup.getRoundCount()));
        payload.put("facebook_followers",                  sl(startup.getFacebookFollowers()));
        payload.put("founders_different_nationality",      si(startup.getFoundersDifferentNationality()));
        payload.put("founders_entrepreneurial_background", si(startup.getFoundersEntrepreneurialBackground()));
        payload.put("founders_male_count",                 si(startup.getFoundersMaleCount()));
        payload.put("founders_female_count",               si(startup.getFoundersFemaleCount()));
        payload.put("founders_degree",                     si(startup.getFoundersDegree()));
        payload.put("trade_names_count",                   si(startup.getTradeNamesCount()));
        payload.put("inventions_count",                    si(startup.getInventionsCount()));
        payload.put("startup_age",                         si(startup.getStartupAge()));

        WebClient client = WebClient.builder()
                .baseUrl("http://localhost:5000")
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();

        String response = client.post()
                .uri("/predict")
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        JsonNode json = objectMapper.readTree(response);
        PredictionResult result = new PredictionResult();
        result.setScore(json.path("score").asDouble(50.0));
        result.setGrade(json.path("grade").asText("C"));
        result.setCluster(json.path("cluster").asText("HIL"));
        result.setExplanation(json.path("explanation").asText(""));
        result.setRecommendation(json.path("recommendation").asText(""));
        return result;
    }

    public PredictionResult ruleBasedPrediction(Startup startup) {
        double score = 40.0;

        long linkedin = sl(startup.getLinkedinFollowers());
        if (linkedin > 0) score += Math.min(Math.log10(linkedin + 1) / 5.0, 1.0) * 15.0;

        double timelapse = sd(startup.getTimelapseUntilFifthYear());
        if (timelapse > 0) score += (1.0 - Math.min(timelapse / 60.0, 1.0)) * 10.0;

        score += Math.min(si(startup.getEmployeesOnLinkedin()) / 500.0, 1.0) * 8.0;

        long twitter = sl(startup.getTwitterFollowers());
        if (twitter > 0) score += Math.min(Math.log10(twitter + 1) / 5.0, 1.0) * 7.0;

        score += Math.min(sd(startup.getLastRaisedAmount()) / 10_000_000.0, 1.0) * 8.0;
        score += Math.min(si(startup.getInvestorCount()) / 20.0, 1.0) * 5.0;
        score += Math.min(si(startup.getLeadInvestorCount()) * 1.5, 6.0);

        if (startup.getIndustryType() != null) {
            switch (startup.getIndustryType()) {
                case B2B_SOFTWARE_AND_SERVICES -> score += 5.0;
                case CONSUMER                  -> score += 4.0;
                case HEALTHCARE                -> score += 4.0;
                case FINANCIAL                 -> score += 2.0;
                default -> {}
            }
        }

        if (si(startup.getFoundersFemaleCount()) > 0) score += 1.5;
        if (si(startup.getFoundersDifferentNationality()) > 1) score += 2.0;

        score = Math.max(0, Math.min(100, score));
        double finalScore = Math.round(score * 10.0) / 10.0;

        PredictionResult result = new PredictionResult();
        result.setScore(finalScore);
        result.setGrade(toGrade(finalScore));
        result.setCluster(toCluster(startup));
        result.setExplanation("Rule-based fallback (Python model offline)\nScore: "
                + finalScore + "/100");
        result.setRecommendation(buildRecommendation(finalScore));
        return result;
    }

    private String toGrade(double s) {
        if (s >= 80) return "A";
        if (s >= 70) return "B";
        if (s >= 60) return "C";
        if (s >= 50) return "D";
        return "F";
    }

    private String toCluster(Startup s) {
        if (sl(s.getTwitterFollowers()) > 10000 || sl(s.getFacebookFollowers()) > 10000) return "HAS";
        if (si(s.getRoundCount()) >= 3) return "HRS";
        if (sd(s.getTotalFundingAmount()) > 5000000) return "HFS";
        return "HIL";
    }

    private String buildRecommendation(double score) {
        if (score >= 75) return "High investment potential.";
        if (score >= 60) return "Moderate potential. Grow social media and funding.";
        if (score >= 45) return "Focus on LinkedIn presence and quality investors.";
        return "High risk. Needs stronger social proof and funding traction.";
    }

    private int    si(Integer v) { return v != null ? v : 0; }
    private long   sl(Long v)    { return v != null ? v : 0L; }
    private double sd(Double v)  { return v != null ? v : 0.0; }

    public static class PredictionResult {
        private double score;
        private String grade;
        private String explanation;
        private String recommendation;
        private String cluster;

        public double getScore()                        { return score; }
        public void   setScore(double score)            { this.score = score; }
        public String getGrade()                        { return grade; }
        public void   setGrade(String grade)            { this.grade = grade; }
        public String getExplanation()                  { return explanation; }
        public void   setExplanation(String explanation){ this.explanation = explanation; }
        public String getRecommendation()               { return recommendation; }
        public void   setRecommendation(String r)       { this.recommendation = r; }
        public String getCluster()                      { return cluster; }
        public void   setCluster(String cluster)        { this.cluster = cluster; }
    }
}