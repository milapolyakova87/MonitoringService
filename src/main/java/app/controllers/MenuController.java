package app.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MenuController {

    private final ActivityLogController activityLogController;

    @GetMapping("/")
    public String showMenu(Model model) {
        activityLogController.viewActivityLogs(model);
        return "base";
    }
}
