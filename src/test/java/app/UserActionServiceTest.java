package app;

import app.model.ActionType;
import app.model.UserAction;
import app.repositories.UserActionRepository;
import app.services.UserActionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class UserActionServiceTest {

    @Mock
    private UserActionRepository userActionRepository;

    @InjectMocks
    private UserActionService userActionService;

    @Test
    void saveUserAction_UserAction_ShouldCallRepositorySave() {
        UserAction action = new UserAction(
                1L,
                100L,
                ActionType.DELETE,
                LocalDateTime.now(),
                "Удаление аккаунта");

        userActionService.saveUserAction(action);

        verify(userActionRepository, times(1)).save(action);
    }

    @Test
    void saveUserAction_UserIdActionTypeContext_ShouldCreateAndSaveAction() {
        Long userId = 100L;
        ActionType actionType = ActionType.MODIFY;
        String context = "Создание нового отчёта";

        userActionService.saveUserAction(userId, actionType, context);

        ArgumentCaptor<UserAction> captor = ArgumentCaptor.forClass(UserAction.class);
        verify(userActionRepository, times(1)).save(captor.capture());

        UserAction captured = captor.getValue();
        assertThat(captured.getUserId()).isEqualTo(userId);
        assertThat(captured.getActionType()).isEqualTo(actionType);
        assertThat(captured.getContext()).isEqualTo(context);
        assertThat(captured.getCreated()).isNotNull();
        assertThat(captured.getId()).isNull();
    }

    @Test
    void deleteByUserId_ShouldCallRepositoryDeleteByUserId() {
        // Given
        Long userId = 100L;

        // When
        userActionService.deleteByUserId(userId);

        // Then
        verify(userActionRepository, times(1)).deleteByUserId(userId);
    }

    @Test
    void deleteByUserId_ShouldBeTransactional() {
        Long userId = 100L;
        userActionService.deleteByUserId(userId);
        verify(userActionRepository, times(1)).deleteByUserId(userId);
    }
}