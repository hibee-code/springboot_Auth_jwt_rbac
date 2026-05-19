package com.auth.jwt.entity;

/**
 * Application-level permissions used for fine-grained authorization.
 */
public enum Permission {
    USER_READ,
    USER_WRITE,
    USER_DELETE,
    USER_MANAGE,
    ROLE_MANAGE
}
