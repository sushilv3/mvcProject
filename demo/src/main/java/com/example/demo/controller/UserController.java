package com.example.demo.controller;

import com.example.demo.entity.Car;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        User user = new User();
        user.addCar(new Car());   // at least one car row
        model.addAttribute("user", user);
        return "user-form";
    }

   @PostMapping("/save")
   public String saveUser(@ModelAttribute User user,
                          @RequestParam(value = "preferences", required = false)
                          String[] preferences) {

       if (preferences != null) {
           user.setPreferences(String.join(",", preferences));
       } else {
           user.setPreferences(null);
       }

       if (user.getCars() != null) {
           user.getCars().forEach(car -> car.setUser(user));
       }

       userService.saveUser(user);
       return "redirect:/users/list";
   }

    @GetMapping("/list")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "user-list";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {

        User user = userService.getUserById(id);

        if (user.getPreferences() != null) {
            List<String> prefList = Arrays.asList(user.getPreferences().split(","));
            model.addAttribute("selectedPreferences", prefList);
        }

        model.addAttribute("user", user);
        return "user-form";
    }
}
