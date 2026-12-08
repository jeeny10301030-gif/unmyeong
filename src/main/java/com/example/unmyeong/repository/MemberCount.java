package com.example.unmyeong.repository;

/**
 * 회원별 개수 (관리자 회원 목록: 타로·궁합·그룹 수).
 * 한 페이지 회원들의 개수를 쿼리 한 번으로 모아 온다 (회원마다 따로 세면 N+1 쿼리).
 */
public interface MemberCount {
    Long getMemberId();

    long getCnt();
}
