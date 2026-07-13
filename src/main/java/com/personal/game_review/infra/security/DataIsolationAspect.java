package com.personal.game_review.infra.security;

import com.personal.game_review.domain.MyUserDetails;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.hibernate.Session;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class DataIsolationAspect {

    @PersistenceContext
    private EntityManager entityManager;

    @Before("execution(* com.personal.game_rating.controllers.PostController.myPosts(..))")
    public void activateUserFilter() {
        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth != null && auth.isAuthenticated()) {
            boolean isAdmin = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin) {
                Object principal = auth.getPrincipal();

                if (principal instanceof MyUserDetails userDetails) {

                    Session session = entityManager.unwrap(Session.class);

                    Long currentProfileId = userDetails.getUser().getProfile().getId();

                    session.enableFilter("profileFilter")
                            .setParameter("profileId", currentProfileId);
                }
            }
        }
    }
}
