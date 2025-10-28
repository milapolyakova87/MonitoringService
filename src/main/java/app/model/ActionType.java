package app.model;

import lombok.Getter;

@Getter
public enum ActionType {
    LOGIN("user_login"),
    MODIFY("user_modify"),
    DELETE("user_delete"),
    ERROR("user_error");

    private final String topic;

    ActionType(String topic) {
        this.topic = topic;
    }

    public boolean isCritical() {
        return this == MODIFY || this == DELETE;
    }
}
