package com.platform.service;


import com.platform.ml.PredictionService;
import com.platform.model.Startup;
import com.platform.model.Investment;
import com.platform.repository.StartupRepository;
import com.platform.repository.InvestmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class StartupService {

    private final StartupRepository startupRepository;
    private final InvestmentRepository investmentRepository;
    private final PredictionService predictionService;


    public Optional<Startup> findByUserId(Long userId) {
        return startupRepository.findByUserId(userId);
    }

    public Startup findById(Long id) {
        return startupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Startup not found"));
    }

    @Transactional
    public Startup updateProfile(Startup startup) {
        PredictionService.PredictionResult result = predictionService.predictSuccess(startup);
        startup.setSuccessPredictionScore(result.getScore());
        startup.setPredictionExplanation(result.getExplanation());
        startup.setPredictionUpdatedAt(LocalDateTime.now());

        Startup saved = startupRepository.save(startup);


        log.info("Startup {} updated, score: {}", saved.getId(), result.getScore());
        return saved;
    }

    public List<Startup> getMostInvested() {
        return startupRepository.findMostInvested();
    }

    public List<Startup> getHighestPrediction() {
        return startupRepository.findHighestPrediction();
    }

    public List<Startup> getMostInvestedByIndustry(Startup.IndustryType industry) {
        return startupRepository.findMostInvestedByIndustry(industry);
    }

    public List<Startup> getHighestPredictionByIndustry(Startup.IndustryType industry) {
        return startupRepository.findHighestPredictionByIndustry(industry);
    }

    public List<Investment> getInvestmentsForStartup(Long startupId) {
        return investmentRepository.findByStartupIdOrderByInvestmentDateDesc(startupId);
    }
}