package model;

import enums.Role;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    private Long id;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private String address;
    private String phone;
    private Role role;
    private boolean isLoggedIn;
}