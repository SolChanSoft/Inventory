package javastart.inventory.dto;

import javastart.inventory.domain.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {

    private String displayName;

    private Role role;

    private boolean active;
}