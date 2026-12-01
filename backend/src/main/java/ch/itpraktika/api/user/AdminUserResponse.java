package ch.itpraktika.api.user;

public record AdminUserResponse(
        String id,
        String email,
        String role
) {
    public static AdminUserResponse from(User user) {
        return new AdminUserResponse(user.getId(), user.getEmail(), user.getRole());
    }
}
