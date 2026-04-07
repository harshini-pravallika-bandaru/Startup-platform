package com.platform.service;


import com.platform.model.Investment;
import com.platform.model.Investor;
import com.platform.model.Startup;
import com.platform.repository.InvestmentRepository;
import com.platform.repository.InvestorRepository;
import com.platform.repository.StartupRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestmentService {

    private final InvestmentRepository investmentRepository;
    private final StartupRepository startupRepository;
    private final InvestorRepository investorRepository;

    @Transactional
    public Investment invest(Long investorUserId, Long startupId, Double amount, String notes) {
        Investor investor = investorRepository.findByUserId(investorUserId)
                .orElseThrow(() -> new RuntimeException("Investor not found"));
        Startup startup = startupRepository.findById(startupId)
                .orElseThrow(() -> new RuntimeException("Startup not found"));

        Investment investment = new Investment();
        investment.setInvestor(investor);
        investment.setStartup(startup);
        investment.setAmount(amount);
        investment.setNotes(notes);
        investment.setStatus(Investment.InvestmentStatus.CONFIRMED);
        investment = investmentRepository.save(investment);

        startup.setTotalInvestedAmount(
                (startup.getTotalInvestedAmount() == null ? 0.0 : startup.getTotalInvestedAmount()) + amount
        );
        startup.setTotalInvestors(
                (startup.getTotalInvestors() == null ? 0 : startup.getTotalInvestors()) + 1
        );
        startupRepository.save(startup);

        investor.setTotalInvested(
                (investor.getTotalInvested() == null ? 0.0 : investor.getTotalInvested()) + amount
        );
        investorRepository.save(investor);


        log.info("Investment recorded: investor={} startup={} amount={}", investorUserId, startupId, amount);
        return investment;
    }

    public List<Investment> getInvestorHistory(Long investorUserId) {
        Investor investor = investorRepository.findByUserId(investorUserId)
                .orElseThrow(() -> new RuntimeException("Investor not found"));
        return investmentRepository.findByInvestorIdOrderByInvestmentDateDesc(investor.getId());
    }
}