package com.tcs.auth.service;

import com.tcs.auth.dto.LoginRequest;
import com.tcs.auth.dto.LoginResponse;
import com.tcs.auth.exception.AuthException;
import com.tcs.common.Role;
import com.tcs.organization.dto.OrganizationRegisterRequest;
import com.tcs.organization.dto.OrganizationResponse;
import com.tcs.organization.entity.Organization;
import com.tcs.organization.repository.OrganizationRepository;
import com.tcs.notification.service.NotificationService;
import com.tcs.organization.service.OrganizationService;
import com.tcs.security.JwtUtil;
import com.tcs.security.PasswordUtil;
import com.tcs.user.dto.UserRegisterRequest;
import com.tcs.user.dto.UserResponse;
import com.tcs.user.entity.User;
import com.tcs.user.repository.UserRepository;
import com.tcs.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final UserService userService;
    private final OrganizationService organizationService;
    private final JwtUtil jwtUtil;
    private final NotificationService notificationService;

    public AuthService(UserRepository userRepository,
                       OrganizationRepository organizationRepository,
                       UserService userService,
                       OrganizationService organizationService,
                       JwtUtil jwtUtil,
                       NotificationService notificationService) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.userService = userService;
        this.organizationService = organizationService;
        this.jwtUtil = jwtUtil;
        this.notificationService = notificationService;
    }

    public LoginResponse login(LoginRequest req) {
        String email = req.getEmail() != null ? req.getEmail().trim() : "";
        String password = req.getPassword() != null ? req.getPassword() : "";
        if (email.isEmpty() || password.isEmpty()) {
            throw new AuthException("Email and password are required");
        }

        Optional<User> userOpt = userRepository.findByEmailId(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (!PasswordUtil.checkPassword(password, user.getPassword())) {
                throw new AuthException("Invalid email or password");
            }
            if ("SUSPENDED".equalsIgnoreCase(user.getAccountStatus())) {
                throw new AuthException("This account has been suspended. Please contact the administrator.");
            }
            String role = user.getRole() != null ? user.getRole().toUpperCase() : Role.CITIZEN;
            String name = ((user.getFirstName() == null ? "" : user.getFirstName()) + " " +
                    (user.getLastName() == null ? "" : user.getLastName())).trim();
            String token = jwtUtil.generateToken(user.getId(), user.getEmailId(), role);
            String picture = (user.getProfilePicData() != null && user.getProfilePicData().length > 0)
                    ? "/api/users/" + user.getId() + "/profile-pic" : null;
            notificationService.sendNotification(user.getId(), "Welcome to Gatherly",
                    "Welcome back, " + (name.isEmpty() ? "user" : name) + "! Explore events and services in your community.",
                    "WELCOME", "/citizen/dashboard");
            return new LoginResponse(token, user.getId(), name, user.getEmailId(), role, picture);
        }

        Optional<Organization> orgOpt = organizationRepository.findByEmailId(email);
        if (orgOpt.isPresent()) {
            Organization organization = orgOpt.get();
            if (!PasswordUtil.checkPassword(password, organization.getPassword())) {
                throw new AuthException("Invalid email or password");
            }
            if (!"VERIFIED".equalsIgnoreCase(organization.getVerificationStatus())) {
                throw new AuthException("Your organization account is " + organization.getVerificationStatus()
                        + ". An administrator must verify it before you can sign in.");
            }
            String token = jwtUtil.generateToken(organization.getId(), organization.getEmailId(), Role.ORGANIZATION);
            String picture = (organization.getProfilePicData() != null && organization.getProfilePicData().length > 0)
                    ? "/api/organizations/" + organization.getId() + "/profile-pic" : null;
            notificationService.sendNotification(organization.getId(), "Welcome to Gatherly",
                    "Welcome back, " + organization.getOrganizationName() + "! Manage your events and community engagement.",
                    "WELCOME", "/organization/dashboard");
            return new LoginResponse(token, organization.getId(), organization.getOrganizationName(),
                    organization.getEmailId(), Role.ORGANIZATION, picture);
        }

        throw new AuthException("Invalid email or password");
    }

    public UserResponse registerCitizen(UserRegisterRequest req, MultipartFile profilePic) {
        UserResponse user = userService.registerUser(req, profilePic);
        if (user != null && user.getId() != null) {
            notificationService.sendNotification(user.getId(), "Welcome to Gatherly",
                    "Welcome to Gatherly, " + (user.getFirst_name() == null ? "there" : user.getFirst_name()) + "! Your account has been created successfully.",
                    "WELCOME", "/citizen/dashboard");
        }
        return user;
    }

    public OrganizationResponse registerOrganization(OrganizationRegisterRequest req,
                                                     MultipartFile profilePic,
                                                     MultipartFile supportingDoc) {
        return organizationService.registerOrganization(req, profilePic, supportingDoc);
    }

    public Map<String, Object> currentSession(Long id, String role) {
        if (id == null || role == null) {
            throw new AuthException("Not authenticated");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("role", role);
        if (Role.ORGANIZATION.equalsIgnoreCase(role)) {
            result.put("organization", organizationService.getMyOrganization());
        } else {
            result.put("user", userService.getUserById(id));
        }
        return result;
    }
}
