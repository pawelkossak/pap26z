package pl.edu.pw.mealplanner.auth.dto;

import pl.edu.pw.mealplanner.user.User;

public record UserResponse (Long id, String email, String username, String role){
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getRole()
        );
    }
}
