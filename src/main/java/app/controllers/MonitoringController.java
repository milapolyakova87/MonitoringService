package app.controllers;

import app.model.ActionType;
import app.model.Alert;
import app.model.User;
import app.model.UserAction;
import app.services.MonitoringAgent;
import app.services.UserActionService;
import app.services.AlertService;
import app.services.ActivityLogService;
import app.services.UserService;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDateTime;

@RestController
@RequiredArgsConstructor
@Slf4j
public class MonitoringController {

    private final MonitoringAgent monitoringAgent;
    private final UserActionService userActionService;
    private final AlertService alertService;
    private final ActivityLogService activityLogService;
    private final UserService userService;

    @PostMapping("/action")
    public void logUserAction(
            @RequestParam Long userId,
            @RequestParam ActionType actionType,
            @RequestParam @Size(max = 255,
                    message = "Контекст не может быть длиннее 255 символов")
            String context) {

        boolean isCritical = actionType.isCritical();

        User user = userService.findById(userId).orElse(null);

        if (user == null) {
            log.warn("Пользователь с ID {} не найден при действии '{}'", userId, actionType);
        }

        activityLogService.logActivity(actionType.name(), context, isCritical, user);

        if (isCritical) {
            UserAction action = new UserAction(
                    null,
                    userId,
                    actionType,
                    LocalDateTime.now(),
                    context);
            userActionService.saveUserAction(action);
            monitoringAgent.sendUserAction(action);

            Alert alert = new Alert(null, userId,
                    "Критическое действие: " + actionType + " — " + context,
                    LocalDateTime.now());
            alertService.createAlert(alert);
            alertService.sendAlert(alert);
        }
    }

    @PostMapping("/createAlert")
    public void sendAlert(@RequestParam Long userId, @RequestParam String message) {
        Alert alert = new Alert(null,userId, message, LocalDateTime.now());
        alertService.createAlert(alert);
        alertService.sendAlert(alert);
    }
}
