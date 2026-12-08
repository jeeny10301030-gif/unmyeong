package com.example.unmyeong.repository;

import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);

    Optional<Member> findByEmail(String email);

    /** 사주가 아직 계산되지 않은 회원 (사주 기능 추가 전에 가입한 회원) */
    List<Member> findByDayPillarIsNull();

    /** 관리자 회원 목록: 이름 또는 이메일에 검색어가 들어간 회원 */
    Page<Member> findByNameContainingOrEmailContaining(String name, String email, Pageable pageable);

    long countByRole(Role role);
}
