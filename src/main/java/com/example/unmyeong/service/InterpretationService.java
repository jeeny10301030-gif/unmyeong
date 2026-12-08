package com.example.unmyeong.service;

import com.example.unmyeong.domain.Interpretation;
import com.example.unmyeong.domain.InterpretationCategory;
import com.example.unmyeong.repository.InterpretationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** data.sql로 넣은 해석 문장 찾기 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InterpretationService {

    private final InterpretationRepository interpretationRepository;

    /** 문장이 등록되지 않았으면 빈 글자 (화면이 깨지지 않게) */
    public String text(InterpretationCategory category, String code) {
        return interpretationRepository.findByCategoryAndCode(category, code)
                .map(Interpretation::getContent)
                .orElse("");
    }
}
