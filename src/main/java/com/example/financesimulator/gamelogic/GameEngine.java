package com.example.financesimulator.gamelogic;

import com.example.financesimulator.entities.Business;
import com.example.financesimulator.entities.User;
import com.example.financesimulator.services.BusinessService;
import com.example.financesimulator.services.StatsService;
import com.example.financesimulator.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@AllArgsConstructor

public class GameEngine {

    private final UserService userService;
    private final BusinessService businessService;
    private final EnemyAI enemyAI;

    public void startGame(String name, Long userId, int diff) {
        businessService.createBusiness(1, name, userId, diff);
        businessService.createEnemy(2, "KFS", userId, diff);
        businessService.createEnemy(3, "McDoner", userId, diff);
        businessService.createEnemy(4, "Burger-Nurs", userId, diff);
        businessService.createEnemy(5, "Doner na Maylina", userId, diff);
        businessService.createEnemy(6, "Pizza Italian", userId, diff);
        businessService.createEnemy(7, "Chicken Crispy", userId, diff);
    }

    @Transactional
    public void moveGame(Long userId, int avgCheck, int workerCount, int avgSalary, int adMoney, int discount) {
        enemyAI.updateEn(userId, 2);
        enemyAI.updateEn(userId, 3);
        enemyAI.updateEn(userId, 4);
        enemyAI.updateEn(userId, 5);
        enemyAI.updateEn(userId, 6);
        enemyAI.updateEn(userId, 7);
        businessService.updateBusiness(userId, 1, avgCheck, workerCount, avgSalary, adMoney, discount);
    }

    @Transactional
    public void payRent(Long userId) {
        businessService.payRent(userId);
    }

    @Transactional
    public void payLoan(Long userId) {
        businessService.payLoan(userId);
    }

    @Transactional
    public void payTaxes(Long userId) {
        businessService.payTaxes(userId);
    }

    @Transactional
    public void paySalaries(Long userId) {
        businessService.paySalaries(userId);
    }

    @Transactional
    public void buyProduct(Long userId, int quantity) {
        businessService.buyProduct(quantity, userId);
    }

    @Transactional
    public void getCredit(Long userId, int amount, int months) {
        businessService.getCredit(userId, amount, months);
    }

    @Transactional
    public void transferToPS(int amount, Long userId) {
        businessService.updatePSavings(amount, userId);
    }



}
