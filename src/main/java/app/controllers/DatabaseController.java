package app.controllers;

import app.model.ActionType;
import app.model.ActivityLog;
import app.model.Role;
import app.model.User;
import app.model.UserAction;
import app.model.dto.UserDTO;
import app.services.MonitoringAgent;
import app.services.PdfService;
import app.services.UserActionService;
import app.services.UserService;
import app.utils.SecurityUtils;
import app.services.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DatabaseController {

    private final UserService userService;
    private final UserActionService userActionService;
    private final ActivityLogService activityLogService;
    private final MonitoringAgent monitoringAgent;
    private final PdfService pdfService;

    @GetMapping("/database")
    public String showDatabase(Model model) {
        User currentUser = SecurityUtils.getCurrentUser();

        List<UserDTO> users = userService.getAllUsersDTO();
        model.addAttribute("users", users);

        if (currentUser != null) {
            model.addAttribute("currentUser",
                    userService.getUserDTOById(currentUser.getId()));
        } else {
            model.addAttribute("currentUser", null);
        }
        return "database";
    }

    @PostMapping("/update-user")
    public String updateUser(
            @RequestParam Long id,
            @RequestParam String username,
            @RequestParam String email) {

        User admin = SecurityUtils.requireAuthenticatedUser();
        User user = userService.findById(id)
                .orElseThrow(()
                        -> new IllegalArgumentException("Пользователь с ID " + id + " не найден"));

        user.setUsername(username);
        user.setEmail(email);
        userService.updateUser(user);

        logUserAction(admin.getId(),
                ActionType.MODIFY, "Редактирование пользователя: " + username);
        logActivity(admin,
                "MODIFY_USER",
                "Изменены данные пользователя: " + username,
                true);

        return "redirect:/database";
    }

    @PostMapping("/delete-user/{id}")
    public String deleteUser(@PathVariable Long id) {
        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (!currentUser.getRoles().contains(Role.ADMIN)) {
            return "redirect:/error";
        }

        User user = userService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь с ID " + id + " не найден"));

        String context = "Удаление пользователя: " + user.getUsername();

        userService.deleteUserWithLogs(id);

        logUserAction(currentUser.getId(), ActionType.DELETE, context);
        logActivity(currentUser, "DELETE_USER", context, true);

        return "redirect:/database";
    }

    private void logUserAction(Long userId, ActionType actionType, String context) {
        userActionService.saveUserAction(userId, actionType, context);

        UserAction userAction = new UserAction();
        userAction.setUserId(userId);
        userAction.setActionType(actionType);
        userAction.setContext(context);
        userAction.setCreated(LocalDateTime.now());

        monitoringAgent.sendUserAction(userAction);
    }

    @GetMapping("/user-pdf/{id}")
    public ResponseEntity<byte[]> generatePdf(@PathVariable Long id) throws IOException {
        User user = userService.findById(id)
                .orElseThrow(()
                        -> new IllegalArgumentException("Пользователь с ID " + id + " не найден"));

        byte[] pdfBytes = pdfService.generatePdf(user);

        logActivity(SecurityUtils.getCurrentUser(),
                "EXPORT_USER_PDF",
                "Экспорт PDF пользователя: "
                        + user.getUsername(), false);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=user_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    private void logActivity(User user, String action, String context, boolean critical) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setAction(action);
        log.setContext(context);
        log.setCritical(critical);
        activityLogService.save(log);
    }
}