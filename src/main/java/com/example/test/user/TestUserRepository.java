package com.example.test.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TestUserRepository
        extends JpaRepository<TestUser, Long> {

    @Query("""
        SELECT u FROM TestUser u
        WHERE u.email = :email
    """)
    Optional<TestUser> findByEmail(
            @Param("email") String email
    );
}
