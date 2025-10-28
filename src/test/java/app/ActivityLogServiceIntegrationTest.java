package app;

import app.model.ActivityLog;
import app.model.User;
import app.model.dto.RegisterRequest;
import app.repositories.ActivityLogRepository;
import app.services.ActivityLogService;
import app.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@SpringBootTest(
        classes = MonitoringServiceApplication.class
)
@Transactional
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ActivityLogServiceIntegrationTest {

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private UserService userService;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Configuration
    @Primary
    static class TestConfig {
        @Bean
        @Primary
        JavaMailSender javaMailSender() {
            return mock(JavaMailSender.class);
        }
    }

    private User testUser;

    @BeforeEach
    void setUp() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("testuser@example.com");
        request.setPassword("pass!Pa$2");

        testUser = userService.registerUser(request);
    }

    @Test
    @WithMockUser(username = "testuser")
    void logActivity_ShouldPersistToDatabase() {
        activityLogService.logActivity("LOGIN", "Success", false, testUser);

        List<ActivityLog> logs = activityLogRepository.findByUser_Id(testUser.getId());
        assertThat(logs).hasSize(1);

        ActivityLog log = logs.getFirst();
        assertThat(log.getAction()).isEqualTo("LOGIN");
        assertThat(log.getContext()).isEqualTo("Success");
        assertThat(log.isCritical()).isFalse();
        assertThat(log.getUser().getId()).isEqualTo(testUser.getId());
    }
}