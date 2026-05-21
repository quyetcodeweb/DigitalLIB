package app.com.thuvienso.service;

import app.com.thuvienso.dto.request.RegisterRequest;
import app.com.thuvienso.dto.request.ProfileUpdateRequest;
import app.com.thuvienso.entity.User;

import java.util.Optional;

public interface UserService {
    User registerUser(RegisterRequest request);

    Optional<User> getUserByUsername(String username);

    Optional<User> getUserByEmail(String email);

    User updateProfile(String username, ProfileUpdateRequest request);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
