package com.nordhamn.user;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OfficerRepository extends JpaRepository<Officer, Long> {

    Optional<Officer> findByEmail(String email);
}
