package com.example.unmyeong.service;

import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.saju.Saju;
import com.example.unmyeong.dto.SignupRequest;
import com.example.unmyeong.exception.DuplicateEmailException;
import com.example.unmyeong.repository.MemberRepository;
import com.example.unmyeong.service.saju.InvalidLunarDateException;
import com.example.unmyeong.service.saju.SajuCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final SajuCalculator sajuCalculator;

    /**
     * 회원 가입. 성공하면 새 회원 ID를 돌려준다.
     * @throws DuplicateEmailException 이미 가입된 이메일
     * @throws InvalidLunarDateException 음력에 없는 날짜
     */
    @Transactional
    public Long signup(SignupRequest request) {
        String email = request.normalizedEmail();

        // 1차 검사: 친절한 오류 메시지를 위해 미리 확인
        if (memberRepository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }

        // 사주 계산 (음력에 없는 날짜면 여기서 예외 → 저장하지 않음)
        LocalDate solarBirthDate = sajuCalculator.toSolar(request.getBirthDate(), request.getCalendarType());
        Saju saju = sajuCalculator.calculate(request.getBirthDate(), request.getCalendarType(), request.resolvedBirthTime());

        Member member = Member.create(
                email,
                passwordEncoder.encode(request.getPassword()),
                request.getName().trim(),
                request.getGender(),
                request.getCalendarType(),
                request.getBirthDate(),
                request.resolvedBirthTime());
        member.applySaju(solarBirthDate, saju);

        try {
            // 2차 검사: 거의 동시에 같은 이메일로 두 번 가입하면 1차 검사를 둘 다 통과할 수 있다.
            // 그때는 DB의 UNIQUE 제약(uk_member_email)이 막아 주므로 같은 예외로 바꿔 준다.
            return memberRepository.saveAndFlush(member).getId();
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateEmailException();
        }
    }

    /**
     * 사주가 비어 있는 회원을 계산해서 채운다 (서버 시작 시 SajuBackfillRunner가 호출).
     * @return 채운 회원 수
     */
    @Transactional
    public int fillMissingSaju() {
        int filled = 0;
        for (Member member : memberRepository.findByDayPillarIsNull()) {
            try {
                LocalDate solar = sajuCalculator.toSolar(member.getBirthDate(), member.getCalendarType());
                member.applySaju(solar, sajuCalculator.calculate(member.getBirthDate(), member.getCalendarType(), member.getBirthTime()));
                filled++;
            } catch (InvalidLunarDateException e) {
                // 잘못 저장된 옛 데이터 한 명 때문에 서버가 안 뜨면 안 되므로 건너뛴다
                log.warn("회원 {}의 생년월일이 음력에 없는 날짜라 사주를 계산하지 못했습니다: {}", member.getId(), member.getBirthDate());
            }
        }
        return filled; // 변경 감지(dirty checking)로 트랜잭션이 끝날 때 UPDATE 된다
    }
}
