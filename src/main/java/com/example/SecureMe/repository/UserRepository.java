package com.example.SecureMe.repository;

import com.example.SecureMe.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email); //optional: a generic dt that may or may not hold a non-null value,
    // we can use User as the return type but Optional promotes null-safety and reduces NPE

    void delete(User user);
}