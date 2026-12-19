package com.fridgechef.view;

import com.fridgechef.common.constant.SessionConst;
import com.fridgechef.ingredient.StorageLocation;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * JSP 화면만 반환한다. 데이터는 각 화면의 JavaScript가 REST API(/api/**)로 가져온다.
 */
@Controller
public class ViewController {

    @GetMapping("/")
    public String home(HttpSession session) {
        boolean loggedIn = session.getAttribute(SessionConst.LOGIN_MEMBER_ID) != null;
        return loggedIn ? "redirect:/fridge" : "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "member/login";
    }

    @GetMapping("/signup")
    public String signup() {
        return "member/signup";
    }

    @GetMapping("/fridge")
    public String fridge(Model model) {
        model.addAttribute("storageLocations", StorageLocation.values());
        return "ingredient/list";
    }

    @GetMapping("/ingredients/new")
    public String newIngredient(Model model) {
        model.addAttribute("storageLocations", StorageLocation.values());
        return "ingredient/form";
    }

    @GetMapping("/ingredients/{id}/edit")
    public String editIngredient(@PathVariable Long id, Model model) {
        model.addAttribute("storageLocations", StorageLocation.values());
        model.addAttribute("ingredientId", id);
        return "ingredient/form";
    }

    @GetMapping("/shopping")
    public String shopping(Model model) {
        model.addAttribute("storageLocations", StorageLocation.values());
        return "shopping/list";
    }

    @GetMapping("/recipes")
    public String recipes() {
        return "recipe/recommend";
    }

    @GetMapping("/recipes/history")
    public String recipeHistory() {
        return "recipe/history";
    }

    @GetMapping("/recipes/history/{id}")
    public String recipeHistoryDetail(@PathVariable Long id, Model model) {
        model.addAttribute("historyId", id);
        return "recipe/history-detail";
    }
}
