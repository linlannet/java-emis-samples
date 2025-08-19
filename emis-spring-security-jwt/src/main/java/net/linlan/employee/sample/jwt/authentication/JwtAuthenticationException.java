package net.linlan.employee.sample.jwt.authentication;

import org.springframework.security.core.AuthenticationException;


public class JwtAuthenticationException extends AuthenticationException {
    /**
     * Constructs an {@code AuthenticationException} with the specified message and no
     * root cause.
     *
     * @param msg the detail message
     */
    public JwtAuthenticationException(String msg) {
        super(msg);
    }

    /**
     * Constructs an {@code AuthenticationException} with the specified message and root
     * cause.
     *
     * @param msg   the detail message
     * @param cause the root cause
     */
    public JwtAuthenticationException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
