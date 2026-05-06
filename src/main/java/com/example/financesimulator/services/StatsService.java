package com.example.financesimulator.services;

import com.example.financesimulator.entities.Business;
import com.example.financesimulator.entities.Stats;
import com.example.financesimulator.entities.User;
import com.example.financesimulator.repositories.StatsRepository;
import com.example.financesimulator.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class StatsService {

    private final StatsRepository statsRepository;
    private final UserRepository userRepository;

    public void createStat(Business business) {
        if (business.isLoanTrue() && business.isRentTrue() && business.isTaxTrue() && business.isSalariesTrue() && business.isProductsTrue()) {
            Stats stats = new Stats();
            stats.setMonth(business.getMonth());
            stats.setIncome(business.getIncome());
            stats.setBalance(business.getBalance());
            stats.setClearIncome(business.getClearIncome());
            stats.setClientCurrent(business.getClientCurrent());
            stats.setRent(business.getRent());
            stats.setLoan(business.getLoan());
            stats.setTaxes(business.getTaxes());
            stats.setMoneyForAd(business.getMoneyForAd());
            stats.setSalaries(business.getSalaries());
            stats.setResources(business.getResources() * business.getAvgPrice());
            stats.setMargin(business.getMargin());
            stats.setUser(business.getUser());
            stats.setInitialInvestment(business.getInitialInvestment());
            statsRepository.save(stats);
        }
    }

    public List<Stats> getStats(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException(
                "User with id " + userId + " not found"
        ));
        return user.getStats();
    }

}
