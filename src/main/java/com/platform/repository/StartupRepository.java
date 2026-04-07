package com.platform.repository;

import com.platform.model.Startup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StartupRepository extends JpaRepository<Startup, Long> {

    Optional<Startup> findByUserId(Long userId);

    @Query("SELECT s FROM Startup s ORDER BY s.totalInvestedAmount DESC")
    List<Startup> findMostInvested();

    @Query("SELECT s FROM Startup s WHERE s.successPredictionScore IS NOT NULL ORDER BY s.successPredictionScore DESC")
    List<Startup> findHighestPrediction();

    @Query("SELECT s FROM Startup s WHERE s.industryType = :industry ORDER BY s.totalInvestedAmount DESC")
    List<Startup> findMostInvestedByIndustry(@Param("industry") Startup.IndustryType industry);

    @Query("SELECT s FROM Startup s WHERE s.industryType = :industry AND s.successPredictionScore IS NOT NULL ORDER BY s.successPredictionScore DESC")
    List<Startup> findHighestPredictionByIndustry(@Param("industry") Startup.IndustryType industry);
}