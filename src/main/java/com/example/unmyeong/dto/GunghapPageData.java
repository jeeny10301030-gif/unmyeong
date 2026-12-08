package com.example.unmyeong.dto;

/**
 * 저장된 궁합 결과 화면 한 장에 필요한 것
 *
 * @param result 결과
 * @param form   입력칸에 다시 채워 둘 상대 정보
 * @param myCard 계산 당시 내 사주
 */
public record GunghapPageData(GunghapResultView result, GunghapRequest form, MySajuCardView myCard) {
}
