package com.ug.library.dto;

import com.ug.library.entity.Role;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private Role role;
    private Integer maxLoans;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
