package com.example.unmyeong.domain;

/** 궁합 상대와의 관계 (화면 표시용. 점수에는 영향 없음) */
public enum RelationType {
    LOVER("연인"),
    FRIEND("친구"),
    COWORKER("동료"),
    FAMILY("가족");

    private final String label;

    RelationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
