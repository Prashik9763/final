package com.semiconductor.backend.serviceimpl;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.common.exception.ResourceNotFoundException;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.entity.UserNotificationPreference;
import com.semiconductor.backend.repository.UserNotificationPreferenceRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.service.NotificationPreferenceService;

@Service
@Transactional
public class NotificationPreferenceServiceImpl implements NotificationPreferenceService {

    private final UserRepository userRepository;
    private final UserNotificationPreferenceRepository repository;
    private final ObjectMapper objectMapper;

    public NotificationPreferenceServiceImpl(
            UserRepository userRepository,
            UserNotificationPreferenceRepository repository,
            ObjectMapper objectMapper) {

        this.userRepository = userRepository;
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Override
    public Map<String, Object> getCurrentUserPreferences(String email) {
        User user = getUserByEmail(email);
        return repository.findByUser_UserId(user.getUserId())
                .map(this::parsePreferences)
                .orElseGet(LinkedHashMap::new);
    }

    @Override
    public Map<String, Object> saveCurrentUserPreferences(String email, Map<String, Object> preferences) {
        User user = getUserByEmail(email);
        UserNotificationPreference entity = repository.findByUser_UserId(user.getUserId())
                .orElseGet(() -> {
                    UserNotificationPreference created = new UserNotificationPreference();
                    created.setUser(user);
                    return created;
                });

        try {
            entity.setPreferencesJson(objectMapper.writeValueAsString(preferences == null ? Map.of() : preferences));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Failed to serialize notification preferences", ex);
        }

        return parsePreferences(repository.save(entity));
    }

    private Map<String, Object> parsePreferences(UserNotificationPreference entity) {
        try {
            if (entity.getPreferencesJson() == null || entity.getPreferencesJson().isBlank()) {
                return new LinkedHashMap<>();
            }
            return objectMapper.readValue(entity.getPreferencesJson(), new TypeReference<LinkedHashMap<String, Object>>() {});
        } catch (Exception ex) {
            return new LinkedHashMap<>();
        }
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }
}
