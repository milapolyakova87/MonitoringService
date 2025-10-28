package app.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@AllArgsConstructor
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 255, message = "Сообщение алерта не может превышать 255 символов")
    @Column(name = "message")
    private String message;

    @Column(name = "created")
    private LocalDateTime created;

    @Column(name = "user_id")
    private Long userId;

    //Пустой конструктор для JPA
    public Alert() {
    }

    //Явно объявленный конструктор
    public Alert(Long id, Long userId, String message, LocalDateTime created) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.created = created;
    }

}