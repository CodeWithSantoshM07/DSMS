package com.dsms.dto;

import com.dsms.model.Admin;
import lombok.*;

/**
 * Response object returned after a successful admin login. Password is
 * excluded from the payload.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminLoginResponse {

    private Long adminId;
    private String name;
    private String email;
    private String role;
    private String message;

    public static AdminLoginResponse from(Admin a) {
        AdminLoginResponse r = new AdminLoginResponse();
        r.setAdminId(a.getAdminId());
        r.setName(a.getName());
        r.setEmail(a.getEmail());
        r.setRole(a.getRole());
        r.setMessage("Login successful");
        return r;
    }
}
