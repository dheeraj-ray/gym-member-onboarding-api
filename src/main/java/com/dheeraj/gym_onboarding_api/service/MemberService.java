package com.dheeraj.gym_onboarding_api.service;

import com.dheeraj.gym_onboarding_api.entity.Member;
import com.dheeraj.gym_onboarding_api.repository.MemberRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Member onboardMember(Member member) {
        if (memberRepository.existsByPhone(member.getPhone())) {
            throw new RuntimeException("Member with this phone number already exists!");
        }

        applyPlanDetails(member, member.getPlanType(), LocalDate.now());
        Member savedMember = memberRepository.save(member);

        System.out.println("=========================================");
        System.out.println(" TRAINER ALERT DISPATCHED!");
        System.out.println("To: " + savedMember.getAssignedTrainer());
        System.out.println("New Member: " + savedMember.getFullName() + " | Plan: " + savedMember.getPlanType());
        System.out.println("Valid Till: " + savedMember.getExpiryDate());
        System.out.println("=========================================");

        return savedMember;
    }

    public Member renewOrUpgradePlan(Long memberId, String newPlanType) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("Member not found with ID: " + memberId));

        LocalDate baseDate = member.getExpiryDate().isAfter(LocalDate.now())
                ? member.getExpiryDate()
                : LocalDate.now();

        applyPlanDetails(member, newPlanType, baseDate);
        Member updatedMember = memberRepository.save(member);

        System.out.println("🔄 [PLAN RENEWED] " + updatedMember.getFullName() +
                " upgraded/renewed to " + updatedMember.getPlanType() +
                " | New Expiry: " + updatedMember.getExpiryDate());

        return updatedMember;
    }

    private void applyPlanDetails(Member member, String planInput, LocalDate startDate) {
        String plan = (planInput == null ? "BASIC" : planInput.toUpperCase());
        member.setPlanType(plan);
        if (member.getJoinDate() == null) {
            member.setJoinDate(LocalDate.now());
        }
        member.setStatus("ACTIVE");

        switch (plan) {
            case "VIP" -> {
                member.setFeePaid(1500.0);
                member.setExpiryDate(startDate.plusMonths(3));
                member.setAssignedTrainer("Coach Vikram (Head Transformation Specialist)");
            }
            case "PRO" -> {
                member.setFeePaid(2000.0);
                member.setExpiryDate(startDate.plusMonths(1));
                member.setAssignedTrainer("Coach Aarav (Strength & Conditioning)");
            }
            default -> {
                member.setPlanType("BASIC");
                member.setFeePaid(800.0);
                member.setExpiryDate(startDate.plusMonths(1));
                member.setAssignedTrainer("Coach Rohit (General Floor Trainer)");
            }
        }
    }

    public List<Member> getAllMembers() {
        return memberRepository.findAll();
    }

    public List<Member> getExpiringSoonMembers() {
        return memberRepository.findByExpiryDateBefore(LocalDate.now().plusDays(7));
    }

    // Background Cron Job: Har 60 second mein expiry scan karega (Prod mein daily 8:00 AM cron lagta hai)
    @Scheduled(fixedRate = 60000)
    public void scanExpiringMembershipsAndAlertTrainers() {
        List<Member> expiringMembers = memberRepository.findByExpiryDateBefore(LocalDate.now().plusDays(7));
        if (expiringMembers.isEmpty()) {
            System.out.println("[AUTO-SCHEDULER] Checked memberships: All active members are safe.");
            return;
        }
        for (Member m : expiringMembers) {
            m.setStatus("EXPIRING_SOON");
            memberRepository.save(m);
            System.out.println(" [RENEWAL ALERT] Trainer " + m.getAssignedTrainer() +
                    " -> Member " + m.getFullName() + " (" + m.getPhone() + ") expires on " + m.getExpiryDate());
        }
    }
    public void deleteMember(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new RuntimeException("Member not found with ID: " + memberId);
        }
        memberRepository.deleteById(memberId);
        System.out.println("🗑 [MEMBER DELETED] Member with ID " + memberId + " removed from database.");
    }
}