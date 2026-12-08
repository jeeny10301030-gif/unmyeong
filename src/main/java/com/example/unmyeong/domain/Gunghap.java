package com.example.unmyeong.domain;

import com.example.unmyeong.domain.saju.Pillar;
import com.example.unmyeong.domain.saju.PillarConverter;
import com.example.unmyeong.domain.saju.Saju;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 궁합 결과 (1:1 궁합, 상대는 직접 입력 → 비회원도 가능).
 * 계산할 때 자동 저장되어 /gunghap/{id} 로 다시 열 수 있다.
 * 내 기록(/records)에는 savedToRecords = true 인 것만 나온다 ("기록에 저장" 버튼).
 *
 * 두 사람의 사주를 계산 당시 값으로 함께 저장한다 → 나중에 내 정보를 바꿔도 지난 결과는 그대로.
 * 해석 문장은 저장하지 않고 화면에 보여 줄 때 관계 종류로 interpretation 표에서 찾는다.
 */
@Entity
@Table(name = "gunghap", indexes = @Index(name = "idx_gunghap_member_created", columnList = "member_id, created_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Gunghap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 궁합을 본 회원 (결과를 볼 수 있는 사람) */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(nullable = false, length = 10)
    private RelationType relation;

    // ===== 상대 입력값 =====

    @Column(name = "partner_name", nullable = false, length = 20)
    private String partnerName;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(name = "partner_gender", nullable = false, length = 10)
    private Gender partnerGender;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(name = "partner_calendar_type", nullable = false, length = 10)
    private CalendarType partnerCalendarType;

    /** 입력한 그대로 "YYYY-MM-DD" (음력 2월 30일처럼 날짜 타입에 담을 수 없는 값도 있어서 문자열) */
    @Column(name = "partner_birth_text", nullable = false, length = 10)
    private String partnerBirthText;

    @Column(name = "partner_solar_birth_date", nullable = false)
    private LocalDate partnerSolarBirthDate;

    /** null = 모름 */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR) // DB ENUM 타입 대신 글자 칸: 값을 추가해도 기존 DB와 충돌하지 않게
    @Column(name = "partner_birth_time", length = 10)
    private Sijin partnerBirthTime;

    // ===== 계산 당시 두 사람의 사주 =====

    @Convert(converter = PillarConverter.class) @Column(name = "my_year", nullable = false, length = 2) private Pillar myYear;
    @Convert(converter = PillarConverter.class) @Column(name = "my_month", nullable = false, length = 2) private Pillar myMonth;
    @Convert(converter = PillarConverter.class) @Column(name = "my_day", nullable = false, length = 2) private Pillar myDay;
    @Convert(converter = PillarConverter.class) @Column(name = "my_hour", length = 2) private Pillar myHour;

    @Convert(converter = PillarConverter.class) @Column(name = "partner_year", nullable = false, length = 2) private Pillar partnerYear;
    @Convert(converter = PillarConverter.class) @Column(name = "partner_month", nullable = false, length = 2) private Pillar partnerMonth;
    @Convert(converter = PillarConverter.class) @Column(name = "partner_day", nullable = false, length = 2) private Pillar partnerDay;
    @Convert(converter = PillarConverter.class) @Column(name = "partner_hour", length = 2) private Pillar partnerHour;

    // ===== 점수 =====

    @Column(name = "day_master_score", nullable = false) private int dayMasterScore;
    @Column(name = "ohaeng_score", nullable = false) private int ohaengScore;
    @Column(name = "branch_score", nullable = false) private int branchScore;
    @Column(name = "total_score", nullable = false) private int totalScore;

    /** "기록에 저장"을 눌렀는가 */
    @Column(name = "saved_to_records", nullable = false)
    private boolean savedToRecords;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public static Gunghap create(Member member, RelationType relation,
                                 String partnerName, Gender partnerGender, CalendarType partnerCalendarType,
                                 String partnerBirthText, LocalDate partnerSolarBirthDate, Sijin partnerBirthTime,
                                 Saju mySaju, Saju partnerSaju,
                                 int dayMasterScore, int ohaengScore, int branchScore) {
        Gunghap g = new Gunghap();
        g.member = member;
        g.relation = relation;
        g.partnerName = partnerName;
        g.partnerGender = partnerGender;
        g.partnerCalendarType = partnerCalendarType;
        g.partnerBirthText = partnerBirthText;
        g.partnerSolarBirthDate = partnerSolarBirthDate;
        g.partnerBirthTime = partnerBirthTime;
        g.myYear = mySaju.year();
        g.myMonth = mySaju.month();
        g.myDay = mySaju.day();
        g.myHour = mySaju.hour();
        g.partnerYear = partnerSaju.year();
        g.partnerMonth = partnerSaju.month();
        g.partnerDay = partnerSaju.day();
        g.partnerHour = partnerSaju.hour();
        g.dayMasterScore = dayMasterScore;
        g.ohaengScore = ohaengScore;
        g.branchScore = branchScore;
        g.totalScore = dayMasterScore + ohaengScore + branchScore;
        g.savedToRecords = false;
        return g;
    }

    public Saju getMySaju() {
        return new Saju(myYear, myMonth, myDay, myHour);
    }

    public Saju getPartnerSaju() {
        return new Saju(partnerYear, partnerMonth, partnerDay, partnerHour);
    }

    /** 내 기록에 남기기 (여러 번 눌러도 같다) */
    public void saveToRecords() {
        this.savedToRecords = true;
    }

    /** 내 기록에서 빼기 (결과 자체는 남아 있어 /gunghap/{id} 로 다시 볼 수 있다) */
    public void removeFromRecords() {
        this.savedToRecords = false;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
