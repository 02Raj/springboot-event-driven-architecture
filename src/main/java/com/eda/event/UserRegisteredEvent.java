package com.eda.event;

import lombok.Getter;

@Getter
public class UserRegisteredEvent extends DomainEvent {

    private final Long userId;
    private final String userName;
    private final String email;
    private final String phone;

    public UserRegisteredEvent(Object source,
                               Long userId,
                               String userName,
                               String email,
                               String phone) {
        super(source, "USER_REGISTERED");
        this.userId = userId;
        this.userName = userName;
        this.email = email;
        this.phone = phone;
    }
}
