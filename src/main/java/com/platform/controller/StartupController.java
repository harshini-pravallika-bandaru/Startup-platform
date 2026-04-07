package com.platform.controller;

import com.platform.model.Startup;
import com.platform.model.Investment;
import com.platform.model.User;
import com.platform.repository.UserRepository;
import com.platform.service.StartupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/startup")
@RequiredArgsConstructor
@Slf4j
public class StartupController {

    private final StartupService startupService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Startup startup = startupService.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Startup not found"));

        List<Investment> investments =
                startupService.getInvestmentsForStartup(startup.getId());

        model.addAttribute("startup", startup);
        model.addAttribute("user", user);
        model.addAttribute("investments", investments);
        model.addAttribute("industries", Startup.IndustryType.values());
        return "startup/dashboard";
    }

    @PostMapping("/update")
    public String updateProfile(@ModelAttribute Startup formData,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Startup existing = startupService.findByUserId(user.getId())
                    .orElseThrow(() -> new RuntimeException("Startup not found"));

            existing.setStartupName(formData.getStartupName());
            existing.setIndustryType(formData.getIndustryType());
            existing.setFoundersCount(formData.getFoundersCount());
            existing.setFoundersDifferentNationality(formData.getFoundersDifferentNationality());
            existing.setFoundersEntrepreneurialBackground(formData.getFoundersEntrepreneurialBackground());
            existing.setFoundersMaleCount(formData.getFoundersMaleCount());
            existing.setFoundersFemaleCount(formData.getFoundersFemaleCount());
            existing.setFoundersDegree(formData.getFoundersDegree());
            existing.setRoundCount(formData.getRoundCount());
            existing.setInvestorCount(formData.getInvestorCount());
            existing.setLeadInvestorCount(formData.getLeadInvestorCount());
            existing.setTotalFundingAmount(formData.getTotalFundingAmount());
            existing.setLastRoundInvestorsCount(formData.getLastRoundInvestorsCount());
            existing.setLastRaisedAmount(formData.getLastRaisedAmount());
            existing.setTimelapseUntilFifthYear(formData.getTimelapseUntilFifthYear());
            existing.setLinkedinFollowers(formData.getLinkedinFollowers());
            existing.setTwitterFollowers(formData.getTwitterFollowers());
            existing.setFacebookFollowers(formData.getFacebookFollowers());
            existing.setEmployeesOnLinkedin(formData.getEmployeesOnLinkedin());
            existing.setTradeNamesCount(formData.getTradeNamesCount());
            existing.setInventionsCount(formData.getInventionsCount());
            existing.setStartupAge(formData.getStartupAge());

            startupService.updateProfile(existing);
            redirectAttributes.addFlashAttribute("message",
                    "Profile updated! Your prediction score has been calculated.");
        } catch (Exception e) {
            log.error("Update failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Update failed: " + e.getMessage());
        }
        return "redirect:/startup/dashboard";
    }
}