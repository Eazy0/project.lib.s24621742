package Service;

import Exception.AuthenticationException;
import Exception.AccessDeniedException;

public abstract class BaseService {

    protected AuthService auth;

    public BaseService(AuthService auth) {
        this.auth = auth;
    }

    protected void requireLogin() {
        if (!auth.isLoggedIn()) {
            throw new AuthenticationException("You must be logged in.");
        }
    }

    protected void requireAdmin() {
        if (!auth.isAdmin()) {
            throw new AccessDeniedException("Admin rights required.");
        }
    }
}
