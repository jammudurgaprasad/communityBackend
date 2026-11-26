package com.tcs.user.controller;

import com.tcs.common.ApiResponse;
import com.tcs.exception.exception.UnauthorizedException;
import com.tcs.security.CurrentUser;
import com.tcs.user.dto.ChangePasswordRequest;
import com.tcs.user.dto.UserResponse;
import com.tcs.user.dto.UserUpdateRequest;
import com.tcs.user.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {
        return ResponseEntity.ok(ApiResponse.ok("User profile", userService.getUserById(currentId())));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(@RequestBody UserUpdateRequest req) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated", userService.updateProfile(currentId(), req)));
    }

    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@RequestBody ChangePasswordRequest req) {
        userService.changePassword(currentId(), req);
        return ResponseEntity.ok(ApiResponse.ok("Password changed successfully", null));
    }

    @PostMapping("/me/profile-pic")
    public ResponseEntity<ApiResponse<UserResponse>> uploadProfilePic(@RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok("Profile picture uploaded", userService.uploadProfilePicture(currentId(), file)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("User details", userService.getUserById(id)));
    }

    @GetMapping("/{id}/profile-pic")
    public ResponseEntity<byte[]> getProfilePic(@PathVariable Long id) {
        byte[] data = userService.getProfilePicData(id);
        if (data == null || data.length == 0) {
            return ResponseEntity.notFound().build();
        }
        String mime = userService.getProfilePicMimeType(id);
        MediaType mediaType = mime != null ? MediaType.parseMediaType(mime) : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, mediaType.toString())
                .header(HttpHeaders.CACHE_CONTROL, "max-age=3600")
                .body(data);
    }

    private Long currentId() {
        Long id = CurrentUser.getId();
        if (id == null) {
            throw new UnauthorizedException("Authentication is required");
        }
        return id;
    }
}
