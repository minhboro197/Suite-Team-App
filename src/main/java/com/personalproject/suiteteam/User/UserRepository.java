package com.personalproject.suiteteam.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface UserRepository extends JpaRepository<Users, Integer> {
    Optional<Users> findByName(String name);

    Optional<Users> findByEmail(String email);
    Boolean existsByEmail(String email);

    List<Users> findByEmailIn(Set<String> emails);
}
