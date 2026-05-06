package com.example.financesimulator.gamelogic;

import com.example.financesimulator.entities.Business;
import com.example.financesimulator.entities.User;
import com.example.financesimulator.services.BusinessService;
import com.example.financesimulator.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class EnemyAI {

    private final UserService userService;
    private final BusinessService businessService;

    public Business getEnemy(int number, List<Business> businesses) {
        for (Business b : businesses) {
            if (b.getNumber() == number) {
                return b;
            }
        }
        return null;
    }

    public List<Business> getEnemies(Long userId) {
        User user = userService.getUserById(userId);
        return user.getBusinesses();
    }

    public int findMargin(Business business, List<Business> businesses) {
        double maxAttraction = 0;
        double minAttraction = 5;
        double margin = 0;
        for (Business b : businesses) {
            if (b.getAttraction() > maxAttraction) {
                maxAttraction = b.getAttraction();
            }
            if (b.getAttraction() < minAttraction) {
                minAttraction = b.getAttraction();
            }
        }
        if (business.getAttraction() >= maxAttraction) {
            margin = business.getAverageCheck() + 50;
        } else if (business.getAttraction() <= minAttraction) {
            margin = business.getAverageCheck() - 50;
        } else {
            margin = business.getAverageCheck();
        }
        return (int) margin;
    }

    public int findAvgSalary(Business business, List<Business> businesses) {
        int sum = 0;
        for (Business b : businesses) {
            sum = sum + b.getAvgSalary();
        }
        double globalAvgSalary = sum / businesses.size();
        if (business.getClearIncome() <= 600000) {
            return (int) globalAvgSalary;
        }
        double adMoney = business.getAvgSalary() + (5000);
        return (int) adMoney;
    }

    public int findAdMoney(Business business, List<Business> businesses) {
        int sum = 0;
        for (Business b : businesses) {
            sum = sum + b.getMoneyForAd();
        }
        double globalMoneyForAd = sum / businesses.size();
        if (business.getClearIncome() <= 600000) {
            return (int) globalMoneyForAd;
        }
        double adMoney = business.getAvgSalary() + (20000);
        return (int) adMoney;
    }

    public int findWorkerCount(Business business) {
        if ((business.getWorkerCount() * 900) - business.getClientCurrent() > 600) {
            return business.getWorkerCount() - 1;
        } else if ((business.getWorkerCount() * 900) - business.getClientCurrent() < -600) {
            return business.getWorkerCount() + 1;
        } else return business.getWorkerCount();
    }

    public void updateEn(Long userId, int number) {
        List<Business> enemies = this.getEnemies(userId);
        Business enemy = this.getEnemy(number, enemies);
        int avgCheck = this.findMargin(enemy, enemies);
        int avgSalary = this.findAvgSalary(enemy, enemies);
        int adMoney = this.findAdMoney(enemy, enemies);
        int workerCount = this.findWorkerCount(enemy);
        businessService.updateEnemy(enemy, enemies, avgCheck, adMoney, avgSalary, workerCount);
    }

}
