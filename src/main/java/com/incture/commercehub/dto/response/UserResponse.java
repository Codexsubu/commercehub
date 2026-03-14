package com.incture.commercehub.dto.response;

import com.incture.commercehub.entity.Role;
import lombok.Data;

@Data
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
}