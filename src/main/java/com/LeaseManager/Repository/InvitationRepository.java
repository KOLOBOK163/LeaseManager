package com.LeaseManager.Repository;

import com.LeaseManager.Entity.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {

    Optional<Invitation> findByEmail(String email);
    Optional<Invitation> findByToken(String token);
}
