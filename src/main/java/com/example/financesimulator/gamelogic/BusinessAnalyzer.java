package com.example.financesimulator.gamelogic;

import com.example.financesimulator.entities.Business;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class BusinessAnalyzer {

    public String analyze(Business business, List<Business> businesses) {
        List<String> comments = new ArrayList<>();

        // Очередь — мощности не хватает
        int capacity = business.getWorkerCount() * 1000;
        if (business.getClientCurrent() > capacity * 0.95) {
            comments.add("😤 Слишком мало сотрудников — клиенты уходят из-за очередей.");
        }

        // Простой — слишком много сотрудников
        if (capacity - business.getClientCurrent() > 1000) {
            comments.add("💤 Сотрудники простаивают — вы переплачиваете за персонал.");
        }

        // Низкое качество
        double avgQuality = businesses.stream().mapToDouble(Business::getQuality).average().orElse(0.5);
        if (business.getQuality() < avgQuality * 0.8) {
            comments.add("😞 Качество ниже среднего по рынку — сотрудники не вкладываются.");
        }

        // Высокая маржа = высокие цены
        double avgMargin = businesses.stream().mapToDouble(Business::getMargin).average().orElse(0.3);
        if (business.getMargin() > avgMargin + 0.1) {
            comments.add("💸 Цены слишком высокие — клиента душит жаба.");
        }

        // Низкая реклама
        double avgAd = businesses.stream().mapToDouble(Business::getMoneyForAd).average().orElse(0);
        if (business.getMoneyForAd() < avgAd * 0.8) {
            comments.add("📭 Очень мало рекламы — о вас просто не знают.");
        }

        // Убыток
        if (business.getClearIncome() < 0) {
            comments.add("🔴 Бизнес работает в убыток — расходы превышают доходы.");
        }

        // Баланс критически низкий
        if (business.getBalance() < business.getLoan() * 2) {
            comments.add("⚠️ Баланс опасно мал — при убытке бизнес может обанкротиться.");
        }

        // Скидка съедает прибыль
        if (business.getDiscount() > 20 && business.getClearIncome() < 500000) {
            comments.add("🏷️ Скидка слишком большая — вы торгуете почти в ноль.");
        }

        // Склад пустой
        if (business.getResources() == 0) {
            comments.add("📦 Склад пустой — в следующий раз закупайте больше товара, вы теряете клиентов.");
        }

        if (comments.isEmpty()) {
            comments.add("✅ Всё выглядит неплохо. Продолжайте в том же духе!");
        }

        return String.join(";;", comments);
    }
}