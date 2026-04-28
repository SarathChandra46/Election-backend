package com.springbootsql.repository;

import com.springbootsql.model.Voter;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VoterRepository extends JpaRepository<Voter, Long> {

    Optional<Voter> findByEmail(String email);

    boolean existsByEmail(String email);
}
