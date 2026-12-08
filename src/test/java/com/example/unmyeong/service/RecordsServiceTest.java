package com.example.unmyeong.service;

import com.example.unmyeong.domain.HitResult;
import com.example.unmyeong.domain.Member;
import com.example.unmyeong.domain.TarotCard;
import com.example.unmyeong.domain.TarotDraw;
import com.example.unmyeong.dto.RecordsPageView;
import com.example.unmyeong.exception.HitCheckNotAllowedException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

/** 규칙 3: 적중 체크는 다음 날 0시부터, 변경 가능 / 적중률 = 맞았다 ÷ 체크한 수 */
class RecordsServiceTest {

    private static TarotDraw drawnAt(String dateTime) {
        return TarotDraw.create(mock(Member.class), mock(TarotCard.class), false, LocalDateTime.parse(dateTime));
    }

    @Test
    void 뽑은_당일에는_체크할_수_없다() {
        TarotDraw draw = drawnAt("2026-11-26T09:00:00");

        assertThatThrownBy(() -> draw.check(HitResult.HIT, LocalDateTime.parse("2026-11-26T23:59:59")))
                .isInstanceOf(HitCheckNotAllowedException.class)
                .hasMessageContaining("다음 날 0시부터");
        assertThat(draw.getHitResult()).isNull();
    }

    @Test
    void 다음_날_0시부터_체크하고_바꿀_수_있다() {
        TarotDraw draw = drawnAt("2026-11-26T09:00:00");

        draw.check(HitResult.MISS, LocalDateTime.parse("2026-11-27T00:00:00"));
        assertThat(draw.getHitResult()).isEqualTo(HitResult.MISS);

        draw.check(HitResult.HIT, LocalDateTime.parse("2026-12-10T12:00:00")); // 며칠 뒤에 바꿔도 된다
        assertThat(draw.getHitResult()).isEqualTo(HitResult.HIT);
    }

    @Test
    void 적중률은_맞았다_나누기_체크한_수_보통은_분모에만() {
        List<TarotDraw> draws = List.of(
                checked(HitResult.HIT), checked(HitResult.HIT), checked(HitResult.HIT),
                checked(HitResult.SO_SO), checked(HitResult.MISS),
                drawnAt("2026-11-20T09:00:00")); // 체크 안 한 카드는 계산에서 빠진다

        RecordsPageView.HitRate rate = RecordsService.hitRate(YearMonth.of(2026, 11), draws);

        assertThat(rate.getCheckedCount()).isEqualTo(5);
        assertThat(rate.getRateText()).isEqualTo("60%"); // 3 ÷ 5
        assertThat(rate.getHit()).isEqualTo(3);
        assertThat(rate.getSoSo()).isEqualTo(1);
        assertThat(rate.getMiss()).isEqualTo(1);
        assertThat(rate.getMonthLabel()).isEqualTo("11월");
    }

    @Test
    void 체크한_카드가_없으면_적중률은_빈칸() {
        RecordsPageView.HitRate rate = RecordsService.hitRate(YearMonth.of(2026, 11), List.of(drawnAt("2026-11-20T09:00:00")));

        assertThat(rate.getRateText()).isEqualTo("-");
        assertThat(rate.getHasChecked()).isFalse();
    }

    private static TarotDraw checked(HitResult result) {
        TarotDraw d = drawnAt("2026-11-10T09:00:00");
        d.check(result, LocalDateTime.parse("2026-11-11T09:00:00"));
        return d;
    }
}
