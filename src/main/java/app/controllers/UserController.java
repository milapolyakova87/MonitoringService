package app.controllers;

import app.model.User;
import app.model.dto.UserDTO;
import app.services.UserService;

import app.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users")
    public String getAllUsers(Model model) {
        List<UserDTO> users = userService.getAllUsersDTO();
        model.addAttribute("users", users);

        User currentUser = SecurityUtils.getCurrentUser();
        model.addAttribute("currentUser", currentUser);

        return "database";
    }
}