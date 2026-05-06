package com.example.financesimulator.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "t_stats")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Stats {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "month")
    private int month;

    @Column(name = "client_current")
    private int clientCurrent;

    @Column(name = "income")
    private int income;

    @Column(name = "clear_income")
    private int clearIncome;

    @Column(name = "consumption")
    private int consumption;

    @Column(name = "balance")
    private int balance;

    @Column(name = "salaries")
    private int salaries;

    @Column(name = "resources")
    private int resources;

    @Column(name = "money_for_product")
    private int moneyForProduct;

    @Column(name = "taxes")
    private int taxes;

    @Column(name = "money_for_ad")
    private int moneyForAd;

    @Column(name = "loan")
    private int loan;

    @Column(name = "rent")
    private int rent;

    @Column(name = "margin")
    private double margin;

    @Column(name = "initial_investment")
    private int initialInvestment;

}
