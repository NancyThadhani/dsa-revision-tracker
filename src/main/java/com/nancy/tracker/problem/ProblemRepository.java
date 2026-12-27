package com.nancy.tracker.problem;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<Problem, Long> {

    List<Problem> findByUserIdOrderByNextRevisionOn(Long userId);

    List<Problem> findByUserIdAndNextRevisionOnLessThanEqualOrderByNextRevisionOn(Long userId, LocalDate date);

    Optional<Problem> findByIdAndUserId(Long id, Long userId);
}
