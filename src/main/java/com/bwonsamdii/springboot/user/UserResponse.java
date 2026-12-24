package com.bwonsamdii.springboot.user;

public record UserResponse(Long id, String email, String username) {

    static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getUsername());
    }
}
