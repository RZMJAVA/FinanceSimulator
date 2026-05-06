package com.example.financesimulator.services;

import com.example.financesimulator.entities.Business;
import com.example.financesimulator.entities.User;
import com.example.financesimulator.gamelogic.BusinessAnalyzer;
import com.example.financesimulator.gamelogic.FinanceCalc;
import com.example.financesimulator.repositories.BusinessRepository;
import com.example.financesimulator.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor

public class BusinessService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final FinanceCalc finance;
    private final StatsService statsService;
    private final BusinessAnalyzer businessAnalyzer;

    public void createBusiness(int number, String name, Long userId, int difficult) {
        Business business = new Business();
        User user = this.getUser(userId);

        business.setNumber(number);
        business.setName(name);
        business.setUser(user);
        business.setAverageCheck(5000);
        business.setAvgPrice(3500);
        business.setDiscount(0);
        business.setMargin(finance.calculateMargin(business));
        business.setWorkerCount(3);
        business.setAvgSalary(200000);
        business.setAdCoef(1.0);

        business.setBalance(0);
        business.setPersonalSavings(0);
        business.setInitialInvestment(3500000);
        business.setMonth(0);
        business.setMaxClientCurrent(18000);
        business.setLoan(0);
        business.setTax(0.03);
        business.setRent(900000);
        business.setClientCurrent(0);
        business.setReputation(1.0);
        business.setPower(finance.calculatePower(business));
        business.setQuality(0.6);
        business.setAttraction(finance.calculateAttraction(business));
        business.setRentTrue(false);
        business.setSalariesTrue(false);
        business.setLoanTrue(false);
        business.setTaxTrue(false);
        business.setProductsTrue(false);

        user.getBusinesses().add(business);
        businessRepository.save(business);
        userRepository.save(user);
    }

    public void createEnemy(int number, String name, Long userId, int difficult) {
        Business business = new Business();
        User user = this.getUser(userId);

        business.setNumber(number);
        business.setName(name);
        business.setUser(user);
        business.setAverageCheck(5000);
        business.setAvgPrice(3500);
        business.setDiscount(0);
        business.setMargin(finance.calculateMargin(business));
        business.setWorkerCount(3);
        business.setAvgSalary(250000);
        business.setAdCoef(1.0);

        business.setBalance(500000);
        business.setMonth(0);
        business.setMaxClientCurrent(18000);
        business.setLoan(250000);
        business.setTax(0.03);
        business.setRent(800000);
        business.setClientCurrent(2500);
        business.setReputation(1.01);
        business.setPower(finance.calculatePower(business));
        business.setQuality(0.6);
        business.setAttraction(finance.calculateAttraction(business));

        user.getBusinesses().add(business);
        businessRepository.save(business);
        userRepository.save(user);
    }

    public void updateEnemy(Business business, List<Business> businesses, int avgCheck, int adMoney, int avgSalary, int workerCount) {
        business.setAverageCheck(avgCheck);
        business.setMargin(finance.calculateMargin(business));
        business.setMonth(business.getMonth() + 1);
        business.setAvgSalary(avgSalary);
        business.setWorkerCount(workerCount);
        business.setQuality(finance.calculateQuality(business, businesses));
        business.setAdCoef(finance.calculateAdCoef(business, businesses));
        business.setReputation(finance.calculateReputation(business));
        business.setAttraction(finance.calculateAttraction(business));
        business.setClientCurrent(finance.calculateClientCurrentEnemy(business, businesses));
        business.setIncome(finance.calculateIncome(business));
        business.setTaxes(finance.calculateTaxes(business));
        business.setResources(finance.calculateResources(business));
        business.setSalaries(finance.calculateSalaries(business));
        business.setConsumption(finance.calculateConsumption(business));
        business.setClearIncome(finance.calculateClearIncome(business));
        business.setMoneyForAd(adMoney);
        businessRepository.save(business);
    }

    public void updateBusiness(Long userId, int number, int avgCheck, int workerCount, int avgSalary, int moneyForAd, int discount) {
        Business business = this.getBusiness(number, userId);
        User user = this.getUser(userId);
        List<Business> businesses = user.getBusinesses();
        if (business.isLoanTrue() && business.isRentTrue() && business.isSalariesTrue() && business.isTaxTrue()) {
            business.setAverageCheck(avgCheck);
            business.setMargin(finance.calculateMargin(business));
            business.setDiscount(discount);
            business.setMonth(business.getMonth() + 1);
            business.setWorkerCount(workerCount);
            business.setAvgSalary(avgSalary);
            business.setMoneyForAd(moneyForAd);
            business.setQuality(finance.calculateQuality(business, businesses));
            business.setAdCoef(finance.calculateAdCoef(business, businesses));
            business.setReputation(finance.calculateReputation(business));
            business.setAttraction(finance.calculateAttraction(business));
            business.setClientCurrent(finance.calculateClientCurrent(business, businesses));
            business.setIncome(finance.calculateIncome(business));
            business.setClearIncome(finance.calculateIncome(business));
            business.setTaxes(finance.calculateTaxes(business));
            business.setResources(finance.calculateResources(business));
            business.setSalaries(finance.calculateSalaries(business));
            business.setBalance(business.getBalance() + business.getIncome());
            business.setComments(businessAnalyzer.analyze(business, businesses));
            business.setRentTrue(false);
            business.setSalariesTrue(false);
            business.setLoanTrue(false);
            business.setTaxTrue(false);
            business.setProductsTrue(false);
            businessRepository.save(business);
        }
        else throw new RuntimeException("Вы не выплатили все долги");
    }

    public void updatePSavings(int personalSavings, Long userId) {
        if (personalSavings <= 0) throw new RuntimeException("Invalid amount");
        Business business = this.getBusiness(1, userId);
        if (business.getBalance() < personalSavings) throw new RuntimeException("Balance too low!");
        business.setPersonalSavings(business.getPersonalSavings() + personalSavings);
        business.setBalance(business.getBalance() - personalSavings);
        businessRepository.save(business);
    }

    public void payRent(Long userId) {
        Business business = this.getBusiness(1, userId);
        if (business.getBalance() < business.getRent()) throw new RuntimeException("Balance is too low");
        business.setBalance(business.getBalance() - business.getRent());
        business.setRentTrue(true);
        business.setClearIncome(business.getClearIncome() - business.getRent());
        statsService.createStat(business);
        businessRepository.save(business);
    }

    public void payLoan(Long userId) {
        Business business = this.getBusiness(1, userId);

        if (business.getMonth() >= business.getLoanEndMonth()) {
            business.setLoan(0);
            business.setLoanTrue(true);
            businessRepository.save(business);
            return; // кредит закрыт, платить нечего
        }

        if (business.getBalance() < business.getLoan()) throw new RuntimeException("Balance is too low");

        business.setBalance(business.getBalance() - business.getLoan());
        business.setLoanTrue(true);
        business.setClearIncome(business.getClearIncome() - business.getLoan());
        statsService.createStat(business);
        businessRepository.save(business);
    }

    public void paySalaries(Long userId) {
        Business business = this.getBusiness(1, userId);
        if (business.getBalance() < business.getSalaries()) throw new RuntimeException("Balance is too low");
        business.setBalance(business.getBalance() - business.getSalaries());
        business.setSalariesTrue(true);
        business.setClearIncome(business.getClearIncome() - business.getSalaries());
        statsService.createStat(business);
        businessRepository.save(business);
    }

    public void payTaxes(Long userId) {
        Business business = this.getBusiness(1, userId);
        if (business.getBalance() < business.getTaxes()) throw new RuntimeException("Balance is too low");
        business.setBalance(business.getBalance() - business.getTaxes());
        business.setTaxTrue(true);
        business.setClearIncome(business.getClearIncome() - business.getTaxes());
        statsService.createStat(business);
        businessRepository.save(business);
    }

    public void buyProduct(int quantity, Long userId) {
        Business business = this.getBusiness(1, userId);
        int amount = business.getAvgPrice() * quantity;
        if (business.getBalance() < amount) throw new RuntimeException("Balance is too low");
        business.setBalance(business.getBalance() - amount);
        business.setClearIncome(business.getClearIncome() - amount);
        business.setMoneyForProduct(amount);
        business.setResources(business.getResources() + quantity);
        business.setProductsTrue(true);
        statsService.createStat(business);
        businessRepository.save(business);
    }

    public void getCredit(Long userId, int amount, int months) {
        Business business = this.getBusiness(1, userId);

        if (business.getLoanEndMonth() > business.getMonth())
            throw new RuntimeException("У вас уже есть активный кредит");

        double monthlyRate = 0.18 / 12; // 18% годовых / 12 месяцев = 1.5% в месяц
        // формула аннуитета
        double monthlyPayment = amount * (monthlyRate * Math.pow(1 + monthlyRate, months))
                / (Math.pow(1 + monthlyRate, months) - 1);
        business.setLoan((int) monthlyPayment);
        business.setLoanEndMonth(business.getMonth() + months);
        business.setBalance(business.getBalance() + amount);
        businessRepository.save(business);
    }

    public Business getBusiness(int number, Long userId) {
        return this.getUser(userId).getBusinesses()
                .stream()
                .filter(b -> b.getNumber() == number)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Business not found"));
    }

    public List<Business> getBusinesses(Long userId) {
        User user = this.getUser(userId);
        List<Business> businesses = user.getBusinesses();
        return businesses;
    }

    public User getUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
        return user;
    }

}
