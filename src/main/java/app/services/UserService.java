package app.services;

import app.model.Role;
import app.model.User;
import app.model.dto.RegisterRequest;
import app.model.dto.UserDTO;
import app.repositories.UserRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import app.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ActivityLogService activityLogService;
    private final UserActionService userActionService;

    @Transactional
    public void deleteUserWithLogs(Long userId) {
        log.info("Запущено удаление пользователя с ID: {} и связанных данных", userId);
        try {
            userActionService.deleteByUserId(userId);
            activityLogService.deleteLogsByUser(userId);
            userRepository.deleteById(userId);
            log.info("Пользователь с ID: {} и связанные данные успешно удалены", userId);
        } catch (Exception e) {
            log.error("Ошибка при удалении пользователя с ID: {}", userId, e);
            throw e;
        }
    }

    public User registerUser(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.getRoles().add(Role.USER);

        User savedUser = userRepository.save(user);
        log.info("Регистрация нового пользователя: {}", savedUser.getUsername());
        return savedUser;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь " + username + " не найден"));
    }

    public Optional<User> findById(Long userId) {
        return userRepository.findById(userId);
    }

    public void updateUser(User user) {
        if (!userRepository.existsById(user.getId())) {
            throw new IllegalArgumentException("Пользователь с ID " + user.getId() + " не найден");
        }
        userRepository.save(user);
    }

    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPassword(null);
        dto.setRoles(user.getRoles().stream()
                .map(Enum::name)
                .collect(Collectors.toSet()));
        return dto;
    }

    public List<UserDTO> getAllUsersDTO() {
        if (SecurityUtils.isAdmin()) {
            return userRepository.findAll().stream()
                    .map(this::mapToDTO)
                    .collect(Collectors.toList());
        } else {
            User currentUser = SecurityUtils.requireAuthenticatedUser();
            return List.of(mapToDTO(currentUser));
        }
    }

    public UserDTO getUserDTOById(Long id) {
        User user = findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь с ID " + id + " не найден"));
        return mapToDTO(user);
    }
}