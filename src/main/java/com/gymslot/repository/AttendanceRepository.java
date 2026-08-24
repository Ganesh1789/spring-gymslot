package com.gymslot.repository;

import com.gymslot.model.Attendance;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends MongoRepository<Attendance, String> {
    List<Attendance> findByDateOrderByCheckInTimeDesc(LocalDate date);
    List<Attendance> findAllByOrderByCheckInTimeDesc();
    List<Attendance> findByUserIdOrderByCheckInTimeDesc(String userId);
    List<Attendance> findByMembershipIdOrderByCheckInTimeDesc(String membershipId);
    boolean existsByUserIdAndDate(String userId, LocalDate date);
    long countByDate(LocalDate date);
    long countByUserId(String userId);
    long countByMembershipId(String membershipId);
}
