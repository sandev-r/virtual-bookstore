package com.sandev.virtualbookstoreapp.user.entity;

import com.sandev.virtualbookstoreapp.common.Permission;
import lombok.Getter;

import java.util.List;

@Getter
public enum RoleName {
    ROLE_USER(List.of(Permission.BOOK_READ, Permission.BOOK_WRITE, Permission.BOOK_DELETE, Permission.USER_MANAGE)),
    ROLE_ADMIN(List.of(Permission.BOOK_READ, Permission.BOOK_WRITE));

    private final List<Permission> permissions;
    RoleName(List<Permission> permissions) {
        this.permissions = permissions;
    }
}