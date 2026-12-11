package com.dheeraj.gym_onboarding_api.controller;

import com.dheeraj.gym_onboarding_api.entity.Member;
import com.dheeraj.gym_onboarding_api.service.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/signup")
    public ResponseEntity<Member> registerMember(@RequestBody Member member) {
        Member created = memberService.onboardMember(member);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/renew")
    public ResponseEntity<Member> renewMemberPlan(@PathVariable Long id, @RequestParam String planType) {
        return ResponseEntity.ok(memberService.renewOrUpgradePlan(id, planType));
    }

    @GetMapping
    public ResponseEntity<List<Member>> getAllMembers() {
        return ResponseEntity.ok(memberService.getAllMembers());
    }

    @GetMapping("/expiring-soon")
    public ResponseEntity<List<Member>> getExpiringMembers() {
        return ResponseEntity.ok(memberService.getExpiringSoonMembers());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ResponseEntity.ok("Member deleted successfully!");
    }
}
