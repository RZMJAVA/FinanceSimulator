package com.example.financesimulator.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "t_business")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class Business {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "difficult")
    private int difficultLevel;

    // Основное
    @Column(name = "number")
    private int number;

    @Column(name = "name")
    private String name;

    @Column(name = "balance")
    private int balance;

    @Column(name = "month")
    private int month;

    @Column(name = "clear_income")
    private int clearIncome;

    @Column(name = "money_for_ad")
    private int moneyForAd;

    // Работники
    @Column(name = "worker_count")
    private int workerCount;

    @Column(name = "avg_salary")
    private int avgSalary;

    // Траты
    @Column(name = "rent")
    private int rent;

    @Column(name = "tax")
    private double tax;

    @Column(name = "loan")
    private int loan;

    @Column(name = "resources")
    private int resources;

    @Column(name = "money_for_product")
    private int moneyForProduct;

    @Column(name = "avg_price")
    private int avgPrice;

    // Доход
    @Column(name = "average_check")
    private int averageCheck;

    @Column(name = "discount")
    private int discount;

    @Column(name = "client_current")
    private int clientCurrent;

    @Column(name = "margin")
    private double margin;

    @Column(name = "max_client_current")
    private int maxClientCurrent;

    @Column(name = "ad")
    private double adCoef;

    // Коэффициенты
    @Column(name = "quality")
    private double quality;

    @Column(name = "attraction")
    private double attraction;

    @Column(name = "power")
    private int power;

    @Column(name = "reputation")
    private double reputation;

    // Сводка
    @Column(name = "income")
    private int income;

    @Column(name = "consumption")
    private int consumption;

    @Column(name = "salaries")
    private int salaries;

    @Column(name = "taxes")
    private int taxes;

    @Column(name = "initial_investment")
    private int initialInvestment;

    @Column(name = "personal_savings")
    private int personalSavings;

    @Column(name = "comments")
    private String comments;


    @Column(name = "rent_is_true")
    private boolean rentTrue;

    @Column(name = "tax_is_true")
    private boolean taxTrue;

    @Column(name = "loan_is_true")
    private boolean loanTrue;

    @Column(name = "salaries_is_true")
    private boolean salariesTrue;

    @Column(name = "products_are_buy")
    private boolean productsTrue;


    @Column(name = "credit_sum")
    private int creditSum;

    @Column(name = "loan_end_month")
    private int loanEndMonth;

}
