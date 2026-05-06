package com.example.financesimulator.gamelogic;

import com.example.financesimulator.entities.Business;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FinanceCalc {

    public int calculatePower(Business business) {
        double power = business.getWorkerCount() * 700;
        return (int) power;
    }

    public double calculateQuality(Business business, List<Business> businesses) {
        int sumSalary = 0;

        for (Business b : businesses) {
            sumSalary += b.getAvgSalary();
        }

        double avgGlobalSalary = (double) sumSalary / businesses.size();

        double target = avgGlobalSalary + 50000.0;
        double salary = business.getAvgSalary();

        // 🔒 потолок
        if (salary >= target) {
            return 0.65;
        }

        // 📉📈 диапазон от 0 до target
        double ratio = salary / target; // 0..1

        // сглаживание (медленный рост)
        double smooth = Math.cbrt(ratio);

        // нормализация:
        // при avgSalary должно быть 0.6
        double baseRatio = avgGlobalSalary / target;
        double baseSmooth = Math.cbrt(baseRatio);

        double quality = smooth / baseSmooth * 0.6;

        // 🔒 границы
        if (quality > 0.65) quality = 0.65;
        if (quality < 0.2) quality = 0.2;

        return quality;
    }

    public double calculateMargin(Business business) {
        return (double) (business.getAverageCheck() - business.getAvgPrice()) / business.getAverageCheck();
    }

    public double calculateAttraction(Business business) {
        return (business.getQuality() * (1 - business.getMargin())) * business.getAdCoef() * business.getReputation();
    }

    public double calculateReputation(Business business) {
        double growth = (business.getAdCoef() - 1.0) * 0.03;
        double limit = 2.0;
        double newRep = business.getReputation() + growth * (1 - (business.getReputation() / limit));
        return newRep;
    }

    public int calculateClientCurrent(Business business, List<Business> businesses) {
        double currentMax = this.calculatePower(business) * 1.5;
        double sum = 0;
        for(Business b : businesses) {
            sum = sum + (b.getAttraction() * b.getAttraction() * b.getAttraction());
        }
        double targetFlow = ((business.getAttraction() * business.getAttraction() * business.getAttraction()) / sum) * business.getMaxClientCurrent();
        double total = Math.min(targetFlow, currentMax);
        double randomFactor = (Math.random() * 0.1) + 0.95;
        total = total * randomFactor;
        double clientCurrent = total * (1 + (business.getDiscount() * 0.01));

        clientCurrent = Math.min(clientCurrent, business.getResources());

        return (int) clientCurrent;
    }

    public int calculateClientCurrentEnemy(Business business, List<Business> businesses) {
        double currentMax = this.calculatePower(business) * 1.5;
        double sum = 0;
        for(Business b : businesses) {
            sum = sum + (b.getAttraction() * b.getAttraction() * b.getAttraction());
        }
        double targetFlow = ((business.getAttraction() * business.getAttraction() * business.getAttraction()) / sum) * business.getMaxClientCurrent();
        double total = Math.min(targetFlow, currentMax);
        double randomFactor = (Math.random() * 0.1) + 0.95;
        total = total * randomFactor;
        double clientCurrent = total * (1 + (business.getDiscount() * 0.01));
        return (int) clientCurrent;
    }


    public int calculateIncome(Business business) {
        double income = business.getAverageCheck() * business.getClientCurrent();
        return (int) income;
    }

    public int calculateTaxes(Business business) {
        double taxes = business.getIncome() * business.getTax();
        return (int) taxes;
    }

    public int calculateSalaries(Business business) {
        return business.getAvgSalary() * business.getWorkerCount();
    }

    public int calculateResources(Business business) {
        return business.getResources() - business.getClientCurrent();
    }

    public int calculateConsumption(Business business) {
        double consumption = business.getSalaries() + business.getTaxes()  + business.getRent() + business.getLoan() + business.getMoneyForAd() + (business.getAvgPrice() * business.getClientCurrent());
        return (int) consumption;
    }

    public int calculateClearIncome(Business business) {
        return business.getIncome() - business.getConsumption();
    }

    public double calculateAdCoef(Business business, List<Business> businesses) {
        int moneyForAd = business.getMoneyForAd();
        double quality = business.getQuality();
        double avgQuality = this.calculateAvgQuality(businesses);

        double adNorm = (moneyForAd - 100000.0) / 900000.0;
        adNorm = Math.max(0, Math.min(adNorm, 1)); // clamp

        double adEffect = Math.sqrt(adNorm);
        double qualityFactor = quality / avgQuality;
        if (qualityFactor < 0.7) {
            qualityFactor *= 0.3;
        }
        double result = 1 + (adEffect * qualityFactor * 0.3);
        result = Math.min(result, 1.3);
        return result;
    }

    public double calculateAvgQuality(List<Business> businesses) {
        double sum = 0;
        for (Business b : businesses) {
            sum = sum + b.getQuality();
        }
        return sum / businesses.size();
    }

}
