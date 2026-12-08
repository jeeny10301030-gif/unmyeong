# ⑩ MySQL 최종 점검 체크리스트

준비: `docs/mysql/README.md` 1~3번 (DB·계정 만들기 → 환경 변수 → IntelliJ 재시작 → **UnmyeongApplication (MySQL)** ▶)
기능별 자세한 항목은 01~09 체크리스트. 여기서는 MySQL 에서 **처음부터 끝까지 한 번** 돌려 본다.

## 서버
- [ ] 로그에 `The following 1 profile is active: "mysql"`, `Started UnmyeongApplication`
- [ ] Workbench: 표 9개, `tarot_card` 22장, `interpretation` 51줄, 관리자 1명
- [ ] 서버를 껐다 켜도 카드·해석이 늘어나지 않음 (22장, 51줄 그대로)

## 한 바퀴 (계정 A)
- [ ] 가입 (한글 이름, 음력, 태어난 시) → 자동 로그인 → 메인에 원국·오행·일진
- [ ] Workbench `SELECT name, year_pillar, month_pillar, day_pillar, hour_pillar FROM member;` → **한글·한자가 깨지지 않음**
- [ ] 궁합: 상대 입력 → 결과 → 기록에 저장
- [ ] 타로: 카드 고르기 → 결과 → 새로고침해도 같은 카드
- [ ] 기록: 타로·궁합이 보임. 오늘 카드는 "내일 0시부터"
- [ ] (어제 카드 만들기) Workbench:
  ```sql
  UPDATE tarot_draw SET draw_date = DATE_SUB(draw_date, INTERVAL 1 DAY), drawn_at = DATE_SUB(drawn_at, INTERVAL 1 DAY) WHERE id = 1;
  ```
  → 기록에서 적중 체크 → 적중률 표시
- [ ] 그룹 만들기 → 초대 코드 복사

## 계정 B (시크릿 창)
- [ ] 가입 → 메인 아래 초대 코드로 참여 → 궁합표에 A×B 점수
- [ ] Workbench `SELECT * FROM member_pair_score;` → 1줄, `member_low_id < member_high_id`
- [ ] A의 궁합·타로 결과 주소를 B가 열면 404

## 관리자
- [ ] `admin@unmyeong.local` + `ADMIN_PASSWORD` 로 로그인 → 관리자 페이지
- [ ] 카드 해석·키워드 수정, 이미지 올리기 → 저장 안내 → Workbench 에서 바뀐 값 확인
- [ ] 일반 회원(A)으로 `/admin/tarot` → 403

## 보안·설정
- [ ] `DB_PASSWORD` 를 지우고(또는 이름을 바꾸고) IntelliJ 재시작 후 MySQL 실행 → "MySQL 비밀번호가 정해지지 않았습니다"로 멈춤 → 다시 되돌리기
- [ ] Git 에 올라갈 파일에 실제 비밀번호가 없음: `docs/mysql/setup.sql` 은 `'여기에_비밀번호'` 그대로, `.run/*.xml` 에 비밀번호 없음
- [ ] `/h2-console` 은 MySQL 실행에서는 열리지 않음

## H2 로 돌아가기
- [ ] 실행 구성 **UnmyeongApplication** → 예전 H2 데이터 그대로, 관리자 비밀번호는 개발용 값
