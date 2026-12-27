package org.example.commonwealth.service.auth;

import lombok.RequiredArgsConstructor;
import org.example.commonwealth.entity.Issue;
import org.example.commonwealth.entity.User;
import org.example.commonwealth.entity.enums.UserRole;
import org.example.commonwealth.entity.interfaces.Ownable;
import org.example.commonwealth.entity.interfaces.Receivable;
import org.example.commonwealth.exception.UnauthorizedException;
import org.example.commonwealth.repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component("securityService")
@RequiredArgsConstructor
public class SecurityService {

    public void validateOwnershipByResource(User currentUser, Ownable resource) {
        if (isAdmin(currentUser)) return;
        if (resource instanceof Ownable ownable) {
            if (ownable.getOwner() != null && ownable.getOwner().getId().equals(currentUser.getId())) return;
        }
        if (resource instanceof Receivable receivable) {
            if (receivable.getRecipient() != null && receivable.getRecipient().getId().equals(currentUser.getId())) return;
        }
        throw new UnauthorizedException("sys.access_denied");
    }

    public void validateOwnership(User currentUser, Long ownerId) {
        if (isAdmin(currentUser)) return;
        if (!currentUser.getId().equals(ownerId)) {
            throw new UnauthorizedException("sys.access_denied");
        }
    }

    // helpers

    public boolean isAdmin(User user) {
        return user.getRoles().contains(UserRole.ROLE_ADMIN);
    }

    public void isEmpty(Optional<User> user) {
        if (user.isEmpty()) {
            throw new UnauthorizedException("sys.access_denied");
        }
    }

}