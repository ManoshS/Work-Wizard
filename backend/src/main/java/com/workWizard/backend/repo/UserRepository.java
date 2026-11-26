package com.workWizard.backend.repo;

import com.workWizard.backend.domain.Role;
import com.workWizard.backend.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByRole(Role role);
    boolean existsByEmail(String email);

    @Query("""
        select u from User u
        where (:q is null or lower(u.username) like lower(concat('%', cast(:q as string), '%'))
                           or lower(u.email) like lower(concat('%', cast(:q as string), '%')))
          and (:role is null or u.role = :role)
        """)
    List<User> search(@Param("q") String q, @Param("role") Role role);
}
