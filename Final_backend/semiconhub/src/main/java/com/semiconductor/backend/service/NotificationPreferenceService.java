package com.semiconductor.backend.service;

import java.util.Map;

public interface NotificationPreferenceService {
    Map<String, Object> getCurrentUserPreferences(String email);

    Map<String, Object> saveCurrentUserPreferences(String email, Map<String, Object> preferences);
}
