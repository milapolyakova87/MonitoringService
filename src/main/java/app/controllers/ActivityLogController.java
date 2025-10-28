package app.controllers;

import app.model.ActivityLog;
import app.model.User;
import app.services.ActivityLogService;
import app.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/activity")
@RequiredArgsConstructor
public class ActivityLogController {
    private final ActivityLogService activityLogService;

    @GetMapping
    public String viewActivityLogs(Model model) {
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }

        List<ActivityLog> activityLogs = activityLogService.getAllActivityLogs();
        model.addAttribute("activityLogs", activityLogs);
        model.addAttribute("recentActions", activityLogs);
        return "logs";
    }

    @GetMapping("/")
    public String showHomePage(Model model,
                               @RequestParam(defaultValue = "date_desc") String sortBy) {
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            return "redirect:/login";
        }

        List<ActivityLog> activityLogs = activityLogService.getAllActivityLogs();

        List<ActivityLog> sortedLogs = "rating_desc".equals(sortBy)
                ? activityLogs.stream()
                .sorted((a, b) -> Boolean.compare(b.isCritical(), a.isCritical()))
                .toList()
                : activityLogs.stream()
                .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
                .toList();

        model.addAttribute("recentActions", sortedLogs);
        model.addAttribute("sortBy", sortBy);
        return "base";
    }
}