package app.services;

import app.model.Role;
import app.model.User;
import app.repositories.UserRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final UserRepository userRepository;
    private final JavaMailSender javaMailSender;

    public void sendAlertToAdmins(String subject, String htmlBody) {
        List<String> adminEmails = userRepository.findByRoles(Role.ADMIN)
                .stream()
                .map(User::getEmail)
                .toList();

        if (adminEmails.isEmpty()) {
            log.warn("Нет пользователей с ролью ADMIN для отправки уведомления");
            return;
        }

        try {
            for (String email : adminEmails) {
                MimeMessage message = javaMailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setTo(email);
                helper.setFrom("veragoldan@gmail.com");
                helper.setSubject(subject);
                helper.setText(htmlBody, true);

                javaMailSender.send(message);
                log.info("Оповещение отправлено администратору: {}", email);
            }
        } catch (MessagingException e) {
            log.error("Не удалось отправить email хотя бы одному администратору", e);
            throw new RuntimeException("Ошибка при отправке email уведомления", e);
        }
    }
}