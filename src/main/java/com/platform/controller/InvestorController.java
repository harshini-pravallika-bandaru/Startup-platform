package com.platform.controller;

import com.platform.model.Investor;
import com.platform.model.Startup;
import com.platform.model.User;
import com.platform.repository.InvestorRepository;
import com.platform.repository.UserRepository;
import com.platform.service.InvestmentService;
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
@RequestMapping("/investor")
@RequiredArgsConstructor
@Slf4j
public class InvestorController {

    private final StartupService startupService;
    private final InvestmentService investmentService;
    private final UserRepository userRepository;
    private final InvestorRepository investorRepository;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication,
                            @RequestParam(required = false) String industry,
                            Model model) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Investor investor = investorRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Investor not found"));

        List<Startup> mostInvested;
        List<Startup> highestPrediction;

        if (industry != null && !industry.isBlank()) {
            try {
                Startup.IndustryType type = Startup.IndustryType.valueOf(industry);
                mostInvested = startupService.getMostInvestedByIndustry(type);
                highestPrediction = startupService.getHighestPredictionByIndustry(type);
                model.addAttribute("selectedIndustry", industry);
            } catch (IllegalArgumentException e) {
                mostInvested = startupService.getMostInvested();
                highestPrediction = startupService.getHighestPrediction();
            }
        } else {
            mostInvested = startupService.getMostInvested();
            highestPrediction = startupService.getHighestPrediction();
        }

        model.addAttribute("investor", investor);
        model.addAttribute("user", user);
        model.addAttribute("mostInvested", mostInvested);
        model.addAttribute("highestPrediction", highestPrediction);
        model.addAttribute("industries", Startup.IndustryType.values());
        return "investor/dashboard";
    }

    @PostMapping("/invest")
    public String invest(Authentication authentication,
                         @RequestParam Long startupId,
                         @RequestParam Double amount,
                         @RequestParam(required = false) String notes,
                         RedirectAttributes redirectAttributes) {
        try {
            User user = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            investmentService.invest(user.getId(), startupId, amount, notes);
            redirectAttributes.addFlashAttribute("message",
                    "Investment recorded successfully on blockchain!");
        } catch (Exception e) {
            log.error("Investment failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Investment failed: " + e.getMessage());
        }
        return "redirect:/investor/dashboard";
    }
}