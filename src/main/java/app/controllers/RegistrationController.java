package app.controllers;

import app.model.User;
import app.model.dto.RegisterRequest;
import app.services.ActivityLogService;
import app.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
@Slf4j
public class RegistrationController {

    private final UserService userService;
    private final ActivityLogService activityLogService;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("registerRequest")) {
            model.addAttribute("registerRequest",
                    new RegisterRequest());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("registerRequest", request);
            return "register";
        }

        try {
            User savedUser = userService.registerUser(request);
            activityLogService.logActivity(
                    "REGISTRATION",
                    "Регистрация пользователя: " + savedUser.getUsername(),
                    false,
                    savedUser
            );
            return "redirect:/login?success";

        } catch (IllegalArgumentException e) {
            log.warn("Регистрация не удалась: {}", e.getMessage(), e);
            bindingResult.reject("username", e.getMessage());
            model.addAttribute("registerRequest", request);
            return "register";
        }
    }
}