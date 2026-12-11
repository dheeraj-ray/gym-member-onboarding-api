package com.dheeraj.gym_onboarding_api.repository;

import com.dheeraj.gym_onboarding_api.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    boolean existsByPhone(String phone);
    List<Member> findByExpiryDateBefore(LocalDate date);
}
