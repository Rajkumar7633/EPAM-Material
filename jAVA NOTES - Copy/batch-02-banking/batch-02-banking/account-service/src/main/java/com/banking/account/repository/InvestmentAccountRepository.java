package com.banking.account.repository;

import com.banking.account.entity.InvestmentAccount;
import com.banking.account.entity.RiskProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InvestmentAccountRepository extends JpaRepository<InvestmentAccount, Long> {

    List<InvestmentAccount> findByRiskProfile(RiskProfile riskProfile);
}
