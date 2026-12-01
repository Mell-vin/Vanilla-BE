package za.co.turacomarket.identity.internal;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByAuthSubject(String authSubject);

    @Modifying
    @Query(value = "INSERT INTO app_user (auth_subject, email) VALUES (:subject, :email) ON CONFLICT DO NOTHING",
            nativeQuery = true)
    void insertIfAbsent(@Param("subject") String subject, @Param("email") String email);

    @Query("""
            select count(u) > 0 from AppUser u
            where u.authSubject = :subject and u.role = 'ADMIN' and u.disabledAt is null
            """)
    boolean isAdmin(@Param("subject") String subject);
}
