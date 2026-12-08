package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.List;

/** 신년운세 화면 (/fortune) */
@Getter
@Builder
public class FortunePageView {
    private final int year;
    private final String name;
    /** "丁未(정미)년" */
    private final String yearPillarText;
    /** "화·토" */
    private final String yearOhaeng;
    /** 사주 요약 칩: "일간 丙(병화)", "나와 같은 기운의 해", "비어 있던 토(土)를 채워 줌" */
    private final List<String> chips;
    private final List<FortuneSectionView> sections;
}
