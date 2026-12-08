package com.example.unmyeong.dto;

import lombok.Builder;
import lombok.Value;

import java.util.List;

/** 그룹 화면 값 (선택한 그룹 하나 + 왼쪽 내 그룹 목록) */
@Value
@Builder
public class GroupPageView {
    List<GroupLink> groups;       // 왼쪽 내 그룹 목록
    Long id;
    String name;
    String inviteCode;
    String ownerName;
    Integer memberCount;
    List<Avatar> avatars;
    List<String> headers;         // 궁합표 열 이름
    List<MatrixRow> rows;
    Boolean hasPairs;             // 멤버 2명 이상
    List<OhaengShare> ohaeng;     // 그룹 오행 막대
    String strongest;             // 가장 강한 기운 · 목 木
    String weakest;               // 가장 부족한 기운 · 금 金 (고르면 null)
    String ohaengSummary;         // 실행력(목)은 넘치지만 마무리(금)가 약한 모임
    String summary;               // 그룹 총평
    Integer averageScore;
    Boolean saved;                // 내 기록에 저장했는가

    @Value
    public static class GroupLink {
        Long id;
        String name;
        Integer memberCount;
        Boolean selected;
    }

    @Value
    public static class Avatar {
        String initial;           // 이름 첫 글자
        String name;
        String style;             // 배경·글자색 (돌아가며)
        Boolean first;            // 첫 번째는 왼쪽 겹침 없음
    }

    @Value
    public static class MatrixRow {
        String name;
        Boolean last;             // 마지막 줄은 아래 선 없음
        List<Cell> cells;
    }

    @Value
    @Builder
    public static class Cell {
        Boolean self;             // 자기 자신 (—)
        Boolean lower;            // 아래쪽 칸 (비움, 같은 쌍을 두 번 보여 주지 않음)
        Boolean score;            // 위쪽 칸 (점수)
        Integer value;
        String chipStyle;         // 잘 맞음 / 보통 / 노력 필요 색
        String tierLabel;         // 화면 읽기 프로그램용
        Boolean best;             // 찰떡궁합 (최고점 한 쌍)
        Boolean worst;            // 주의할 짝 (최저점 한 쌍)
        String url;               // 두 사람 풀이 화면
        Boolean lastRow;
    }

    @Value
    public static class OhaengShare {
        String label;             // 목 木
        Integer count;
        String color;
    }
}
