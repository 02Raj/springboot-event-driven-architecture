package com.eda.service;

import com.eda.entity.AppUser;
import com.eda.event.DomainEventFactory;
import com.eda.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final ApplicationEventPublisher eventPublisher;
    private final AppUserRepository userRepository;

    @Transactional
    public AppUser register(String name, String email, String phone) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered: " + email);
        }

        AppUser user = AppUser.builder()
                .name(name)
                .email(email)
                .phone(phone)
                .build();

        AppUser saved = userRepository.save(user);

        // 🔥 Fire event — Welcome email, rewards, analytics sab trigger honge
        eventPublisher.publishEvent(
            DomainEventFactory.userRegistered(this, saved.getId(), name, email, phone)
        );

        return saved;
    }
}
