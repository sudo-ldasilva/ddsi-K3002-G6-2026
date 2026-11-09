package com.ddsi.autenticacion.domain;

/**
 * Roles que el administrador puede asignar. Viajan en el claim "roles" de los tokens
 * y los servicios de aplicación los leen como ROLE_xxx.
 */
public enum Rol {
    ADMIN,
    DONANTE,
    REPRESENTANTE
}
