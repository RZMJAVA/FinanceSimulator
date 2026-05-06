package com.example.financesimulator.controllers;

import com.example.financesimulator.entities.Business;
import com.example.financesimulator.entities.Stats;
import com.example.financesimulator.entities.User;
import com.example.financesimulator.gamelogic.GameEngine;
import com.example.financesimulator.services.BusinessService;
import com.example.financesimulator.services.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@AllArgsConstructor
public class MainController {

    private final GameEngine gameEngine;
    private final BusinessService businessService;
    private final UserService userService;

    @GetMapping("/registration")
    public String getRegPage() {
        return "registration";
    }

    @PostMapping("/registration")
    public String registration(@RequestParam String username,
                               @RequestParam String password,
                               RedirectAttributes ra) {
        try {
            User user = userService.registration(username, password);
            gameEngine.startGame("Burger Lab", user.getId(), 1);
            ra.addFlashAttribute("success", "Аккаунт создан! Войдите в систему.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/registration";
        }
    }

    @GetMapping("/login")
    public String getLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes ra) {
        try {
            User user = userService.login(username, password);
            if (user == null) {
                ra.addFlashAttribute("error", "Неверный логин или пароль.");
                return "redirect:/login";
            }
            session.setAttribute("user", user);
            return "redirect:/main-page";
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    @GetMapping("/main-page")
    public String getMainPage(HttpSession session, Model model) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) {
            return "redirect:/login"; // если не залогинен
        }
        User user = userService.getUser(user1.getUsername());
        List<Business> businesses = user.getBusinesses();
        Business mainBusiness = null;
        List<Business> otherBusinesses = new ArrayList<>();

        for (Business b : businesses) {
            if (b.getNumber() == 1) {
                mainBusiness = b;
            } else {
                otherBusinesses.add(b);
            }
        }
        model.addAttribute("mainBusiness", mainBusiness);
        model.addAttribute("businesses", otherBusinesses);
        return "main-page2";
    }

    @PostMapping("/transfer")
    public String transferToPS(HttpSession session, @RequestParam Long userId, @RequestParam int amount) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) {
            return "redirect:/login"; // если не залогинен
        }
        User user = userService.getUser(user1.getUsername());
        gameEngine.transferToPS(amount, user.getId());
        return "redirect:/main-page";
    }

    @PostMapping("/buy_product")
    public String buyProduct(HttpSession session, @RequestParam Long userId,
                             @RequestParam int quantity, RedirectAttributes ra) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) return "redirect:/login";
        try {
            User user = userService.getUser(user1.getUsername());
            gameEngine.buyProduct(user.getId(), quantity);
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/main-page";
    }

    @PostMapping("/pay_rent")
    public String payRent(HttpSession session, @RequestParam Long userId, RedirectAttributes ra) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) return "redirect:/login";
        try {
            User user = userService.getUser(user1.getUsername());
            gameEngine.payRent(user.getId());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/main-page";
    }

    @PostMapping("/pay_loan")
    public String payLoan(HttpSession session, @RequestParam Long userId, RedirectAttributes ra) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) return "redirect:/login";
        try {
            User user = userService.getUser(user1.getUsername());
            gameEngine.payLoan(user.getId());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/main-page";
    }

    @PostMapping("/pay_taxes")
    public String payTaxes(HttpSession session, @RequestParam Long userId, RedirectAttributes ra) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) return "redirect:/login";
        try {
            User user = userService.getUser(user1.getUsername());
            gameEngine.payTaxes(user.getId());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/main-page";
    }

    @PostMapping("/pay_salaries")
    public String paySalaries(HttpSession session, @RequestParam Long userId, RedirectAttributes ra) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) return "redirect:/login";
        try {
            User user = userService.getUser(user1.getUsername());
            gameEngine.paySalaries(user.getId());
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/main-page";
    }

    @PostMapping("/get_credit")
    public String getCredit(HttpSession session, @RequestParam Long userId, @RequestParam int amount, @RequestParam int months) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) {
            return "redirect:/login"; // если не залогинен
        }
        User user = userService.getUser(user1.getUsername());
        gameEngine.getCredit(user.getId(), amount, months);
        return "redirect:/main-page";
    }

    @PostMapping("/update-business")
    public String updateBusiness(
            HttpSession session,
            @RequestParam int averageCheck,
            @RequestParam int workerCount,
            @RequestParam int avgSalary,
            @RequestParam int adMoney,
            @RequestParam int discount
    ) {
        User user = (User) session.getAttribute("user");
        User user1 = userService.getUser(user.getUsername());
        gameEngine.moveGame(user.getId(), averageCheck, workerCount, avgSalary, adMoney, discount);
        return "redirect:/main-page";
    }

    @GetMapping("/fin-model")
    public String getFinModel(HttpSession session, Model model) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) {
            return "redirect:/login"; // если не залогинен
        }
        User user = userService.getUser(user1.getUsername());

        List<Business> businesses = user.getBusinesses();
        Business business = new Business();
        for (Business b : businesses) {
            if (b.getNumber() == 1) {
                business = b;
            }
        }
        model.addAttribute("business", business);

        return "fin-model";
    }

    @GetMapping("/statistic")
    public String getStats(HttpSession session, Model model) {
        User user1 = (User) session.getAttribute("user");
        if (user1 == null) {
            return "redirect:/login"; // если не залогинен
        }
        User user = userService.getUser(user1.getUsername());
        List<Stats> stats = user.getStats();
        model.addAttribute("stats", stats);
        return "statistic";
    }


}
