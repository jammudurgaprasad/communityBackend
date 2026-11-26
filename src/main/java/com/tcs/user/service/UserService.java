package com.tcs.user.service;

import com.tcs.common.Role;
import com.tcs.exception.exception.BadRequestException;
import com.tcs.exception.exception.ConflictException;
import com.tcs.security.PasswordUtil;
import com.tcs.user.dto.ChangePasswordRequest;
import com.tcs.user.dto.UserRegisterRequest;
import com.tcs.user.dto.UserResponse;
import com.tcs.user.dto.UserUpdateRequest;
import com.tcs.user.entity.User;
import com.tcs.user.exception.UserNotFoundException;
import com.tcs.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse registerUser(UserRegisterRequest req) {
        return registerUser(req, null);
    }

    public UserResponse registerUser(UserRegisterRequest req, MultipartFile profilePic) {
        if (req.getEmail_id() == null || req.getEmail_id().isBlank()) {
            throw new BadRequestException("Email address is required");
        }
        if (userRepository.findByEmailId(req.getEmail_id()).isPresent()) {
            throw new ConflictException("An account with this email address already exists");
        }

        User user = new User();
        user.setFirstName(req.getFirst_name());
        user.setLastName(req.getLast_name());
        user.setEmailId(req.getEmail_id().trim().toLowerCase());
        user.setPhoneNumber(req.getPhone_number());
        user.setPassword(PasswordUtil.hashPassword(req.getPassword()));
        user.setAddress(req.getAddress());
        user.setCity(req.getCity());
        user.setState(req.getState());
        user.setPincode(req.getPincode());
        user.setRole(Role.CITIZEN);
        user.setAccountStatus("ACTIVE");

        if (profilePic != null && !profilePic.isEmpty()) {
            try {
                user.setProfilePicData(profilePic.getBytes());
                user.setProfilePicMimeType(profilePic.getContentType());
            } catch (IOException e) {
                throw new BadRequestException("Could not read the uploaded profile picture");
            }
        }

        user = userRepository.save(user);
        return toResponse(user);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return toResponse(user);
    }

    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmailId(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return toResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse updateProfile(Long id, UserUpdateRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (req.getFirst_name() != null) user.setFirstName(req.getFirst_name());
        if (req.getLast_name() != null) user.setLastName(req.getLast_name());
        if (req.getPhone_number() != null) user.setPhoneNumber(req.getPhone_number());
        if (req.getAddress() != null) user.setAddress(req.getAddress());
        if (req.getCity() != null) user.setCity(req.getCity());
        if (req.getState() != null) user.setState(req.getState());
        if (req.getPincode() != null) user.setPincode(req.getPincode());
        if (req.getBio() != null) user.setBio(req.getBio());
        if (req.getInterests() != null) user.setInterests(req.getInterests());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        return toResponse(user);
    }

    public void changePassword(Long id, ChangePasswordRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (!PasswordUtil.checkPassword(req.getOld_password(), user.getPassword())) {
            throw new BadRequestException("The current password is incorrect");
        }
        if (req.getNew_password() == null || req.getNew_password().length() < 8) {
            throw new BadRequestException("The new password must be at least 8 characters long");
        }
        user.setPassword(PasswordUtil.hashPassword(req.getNew_password()));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    public UserResponse uploadProfilePicture(Long id, MultipartFile file) throws IOException {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file cannot be empty");
        }
        if (file.getSize() > 5L * 1024 * 1024) {
            throw new BadRequestException("Profile picture must be 5 MB or smaller");
        }

        user.setProfilePicData(file.getBytes());
        user.setProfilePicMimeType(file.getContentType());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        return toResponse(user);
    }

    public byte[] getProfilePicData(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return user.getProfilePicData();
    }

    public String getProfilePicMimeType(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        return user.getProfilePicMimeType();
    }

    public void setRole(Long id, String role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        user.setRole(role);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    public UserResponse updateAccountStatus(Long id, String status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        user.setAccountStatus(status != null ? status.toUpperCase() : "ACTIVE");
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        return toResponse(user);
    }

    public void deleteUser(Long id) {
        userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        userRepository.deleteById(id);
    }

    public UserResponse toResponse(User user) {
        UserResponse resp = new UserResponse();
        resp.setId(user.getId());
        resp.setFirst_name(user.getFirstName());
        resp.setLast_name(user.getLastName());
        resp.setEmail_id(user.getEmailId());
        resp.setPhone_number(user.getPhoneNumber());
        resp.setAddress(user.getAddress());
        resp.setCity(user.getCity());
        resp.setState(user.getState());
        resp.setPincode(user.getPincode());
        if (user.getProfilePicData() != null && user.getProfilePicData().length > 0) {
            resp.setProfile_pic("/api/users/" + user.getId() + "/profile-pic");
        }
        resp.setRole(user.getRole());
        resp.setAccount_status(user.getAccountStatus());
        resp.setBio(user.getBio());
        resp.setInterests(user.getInterests());
        resp.setCreated_at(user.getCreatedAt());
        resp.setUpdated_at(user.getUpdatedAt());
        return resp;
    }
}
