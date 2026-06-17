package com.epam.edp.demo.dto.admin;

import java.util.ArrayList;
import java.util.List;

import com.epam.edp.demo.dto.PagedResponse;

public class AdminUserPageResponseDTO extends PagedResponse {
    private List<AdminUserListItemDTO> users;

    public AdminUserPageResponseDTO(
            int page,
            int pageSize,
            int totalPages,
            int totalItems,
            List<AdminUserListItemDTO> users) {
        super(page, pageSize, totalPages, totalItems);
        this.users = users == null ? null : new ArrayList<>(users);
    }

    public List<AdminUserListItemDTO> getUsers() {
        return users == null ? null : new ArrayList<>(users);
    }

    public void setUsers(List<AdminUserListItemDTO> users) {
        this.users = users == null ? null : new ArrayList<>(users);
    }
}

