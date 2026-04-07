package com.platform.service;

import com.platform.model.Investor;
import com.platform.model.Startup;
import com.platform.model.User;
import com.platform.repository.InvestorRepository;
import com.platform.repository.StartupRepository;
import com.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final StartupRepository startupRepository;
    private final InvestorRepository investorRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User registerStartup(String email, String contactInfo, String password) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }
        User user = new User();
        user.setEmail(email);
        user.setContactInfo(contactInfo);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.UserRole.STARTUP);
        user = userRepository.save(user);

        Startup startup = new Startup();
        startup.setUser(user);
        startup.setStartupName("");
        startup.setTotalInvestedAmount(0.0);
        startup.setTotalInvestors(0);
        startup.setBlockchainSynced(false);
        startupRepository.save(startup);

        log.info("Startup registered: {}", email);
        return user;
    }

    @Transactional
    public User registerInvestor(String email, String contactInfo, String password, String investorName) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }
        User user = new User();
        user.setEmail(email);
        user.setContactInfo(contactInfo);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.UserRole.INVESTOR);
        user = userRepository.save(user);

        Investor investor = new Investor();
        investor.setUser(user);
        investor.setInvestorName(investorName);
        investor.setTotalInvested(0.0);
        investorRepository.save(investor);

        log.info("Investor registered: {}", email);
        return user;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}