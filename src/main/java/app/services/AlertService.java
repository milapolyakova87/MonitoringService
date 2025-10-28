package app.services;

import app.model.Alert;
import app.repositories.AlertRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final AlertRepository alertRepository;
    private final NotificationService notificationService;

    public void createAlert(Alert alert) {
        alertRepository.save(alert);
    }

    @Retryable(
            include = {RuntimeException.class},
            backoff = @Backoff(delay = 2000),
            maxAttempts = 3
    )
    public void sendAlert(Alert alert) {
        String subject = "Оповещение о критической активности";
        String htmlBody = """
            <div style="font-family: Arial, sans-serif; color: #333; line-height: 1.6;">
                <h2 style="color: #d32f2f;">Обнаружена подозрительная активность!</h2>
                <p><strong>Пользователь ID:</strong> %d</p>
                <p><strong>Сообщение:</strong><br>%s</p>
                <p><strong>Время:</strong> %s</p>
                <hr>
                <small style="color: #777;">Система мониторинга • %s</small>
            </div>
            """.formatted(
                alert.getUserId(),
                alert.getMessage(),
                alert.getCreated(),
                alert.getCreated().toLocalDate()
        );

        notificationService.sendAlertToAdmins(subject, htmlBody);
        log.info("Оповещение отправлено всем администраторам");
    }

    @Recover
    public void recoverSendAlert(RuntimeException e, Alert alert) {
        log.error(
                "Не удалось отправить оповещение после 3 попыток. Сообщение: {}, Пользователь: {}, Ошибка: {}",
                alert.getMessage(),
                alert.getUserId(),
                e.getMessage(),
                e
        );
    }
}