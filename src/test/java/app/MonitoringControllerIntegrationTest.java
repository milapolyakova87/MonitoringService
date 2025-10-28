package app;

import app.model.UserAction;
import app.repositories.AlertRepository;
import app.services.MonitoringAgent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@WithMockUser
class MonitoringControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AlertRepository alertRepository;

    @Autowired
    private MonitoringAgent monitoringAgent;

    @BeforeEach
    void setUp() {
        alertRepository.deleteAll();
        Mockito.reset(monitoringAgent);
    }

    @Test
    void sendAlert_ShouldCreateAlert() throws Exception {
        mockMvc.perform(post("/createAlert")
                        .param("userId", "1")
                        .param("message", "Тестовый алерт"))
                .andExpect(status().isOk());

        var alerts = alertRepository.findAll();
        assertThat(alerts).hasSize(1);
        assertThat(alerts.getFirst().getMessage()).isEqualTo("Тестовый алерт");
    }

    @Test
    void logUserAction_ShouldLogAndCreateAlert_WhenCritical() throws Exception {
        doNothing().when(monitoringAgent).sendUserAction(any(UserAction.class));

        mockMvc.perform(post("/action")
                        .param("userId", "1")
                        .param("actionType", "DELETE")
                        .param("context", "Пользователь пытается удалить аккаунт"))
                .andExpect(status().isOk());

        assertThat(alertRepository.findAll()).hasSize(1);
    }

    @Test
    @WithMockUser(username = "admin", authorities = "ROLE_ADMIN")
    void logUserAction_ShouldSendAlertToAdmins_WhenCritical() throws Exception {
        doNothing().when(monitoringAgent).sendUserAction(any(UserAction.class));

        mockMvc.perform(post("/action")
                        .param("userId", "1")
                        .param("actionType", "DELETE")
                        .param("context", "Критическое удаление"))
                .andExpect(status().isOk());

        assertThat(alertRepository.findAll()).hasSize(1);
    }

    @TestConfiguration
    static class TestConfig {
        @Bean
        @Primary
        MonitoringAgent monitoringAgent() {
            return Mockito.mock(MonitoringAgent.class);
        }
    }
}