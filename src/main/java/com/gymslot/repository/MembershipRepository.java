package com.gymslot.repository;

import com.gymslot.model.Membership;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MembershipRepository extends MongoRepository<Membership, String> {
    Optional<Membership> findByMembershipId(String membershipId);
    boolean existsByMembershipId(String membershipId);
}
