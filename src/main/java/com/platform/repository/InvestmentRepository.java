package com.platform.repository;

import com.platform.model.Investment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {

    List<Investment> findByStartupIdOrderByInvestmentDateDesc(Long startupId);

    List<Investment> findByInvestorIdOrderByInvestmentDateDesc(Long investorId);

    @Query("SELECT SUM(i.amount) FROM Investment i WHERE i.startup.id = :startupId")
    Double sumAmountByStartupId(@Param("startupId") Long startupId);
}