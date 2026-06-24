package com.semiconductor.backend.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.NotificationRepository;
import com.semiconductor.backend.repository.UserRepository;
import com.semiconductor.backend.entity.Notification;
import com.semiconductor.backend.dto.response.RealtimeEventResponseDto;

@Service
@Transactional
public class ManufacturerNotificationDispatcher {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final RealtimeSocketRegistry realtimeSocketRegistry;

    public ManufacturerNotificationDispatcher(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            RealtimeSocketRegistry realtimeSocketRegistry) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.realtimeSocketRegistry = realtimeSocketRegistry;
    }

    public void notifyUser(
            User user,
            String title,
            String description,
            String type) {

        if (user == null || user.getUserId() == null) {
            return;
        }

        create(user, title, description, type);
    }

    public void notifyManufacturerRoles(
            UUID companyId,
            List<String> roleKeywords,
            String title,
            String description,
            String type) {

        if (companyId == null) {
            return;
        }

        userRepository.findByCompany_CompanyIdAndStatus(companyId, UserStatus.ACTIVE)
                .stream()
                .filter(user -> matchesRole(user, roleKeywords))
                .forEach(user -> create(user, title, description, type));
    }

    public void notifyManufacturerCompany(
            UUID companyId,
            String title,
            String description,
            String type) {

        notifyManufacturerRoles(companyId, List.of(), title, description, type);
    }

    public void notifyCompanyUsers(
            UUID companyId,
            String title,
            String description,
            String type) {

        if (companyId == null) {
            return;
        }

        userRepository.findByCompany_CompanyIdAndStatus(companyId, UserStatus.ACTIVE)
                .forEach(user -> create(user, title, description, type));
    }

    private boolean matchesRole(User user, List<String> roleKeywords) {
        if (roleKeywords == null || roleKeywords.isEmpty()) {
            return true;
        }

        String roleName = user.getRole() != null && user.getRole().getRoleName() != null
                ? user.getRole().getRoleName()
                : "";
        String departmentName = user.getDepartment() != null && user.getDepartment().getDepartmentName() != null
                ? user.getDepartment().getDepartmentName()
                : "";
        String searchable = (roleName + " " + departmentName).toUpperCase();

        return roleKeywords.stream()
                .map(keyword -> keyword == null ? "" : keyword.toUpperCase())
                .anyMatch(searchable::contains);
    }

    private void create(
            User user,
            String title,
            String description,
            String type) {

        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setDescription(description);
        notification.setNotificationType(type);
        notification.setIsRead(false);
        Notification saved = notificationRepository.save(notification);

        RealtimeEventResponseDto event = new RealtimeEventResponseDto();
        event.setEventType("notification");
        event.setUserId(user.getUserId());
        event.setNotificationId(saved.getNotificationId());
        event.setTitle(saved.getTitle());
        event.setDescription(saved.getDescription());
        event.setCreatedAt(saved.getCreatedAt());
        realtimeSocketRegistry.publishToUser(user.getUserId(), event);
    }
}
