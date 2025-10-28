package app.services;

import app.model.ActionType;
import app.model.UserAction;
import app.repositories.UserActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserActionService {

    private final UserActionRepository userActionRepository;

    public void saveUserAction(UserAction userAction) {
        userActionRepository.save(userAction);
    }

    public void saveUserAction(Long userId, ActionType actionType, String context) {
        UserAction action = new UserAction(null,
                userId,
                actionType,
                LocalDateTime.now(),
                context);
        userActionRepository.save(action);
    }

    @Transactional
    public void deleteByUserId(Long userId) {
        userActionRepository.deleteByUserId(userId);
    }
}