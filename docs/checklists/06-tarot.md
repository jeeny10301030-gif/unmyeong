# ⑥ 오늘의 타로 테스트 체크리스트

시작 전: IntelliJ에서 서버 ■ 정지 → ▶ 다시 실행 (`tarot_card`, `tarot_draw` 표 생성 + 카드 22장 등록)

## 정한 규칙
| 항목 | 규칙 |
|---|---|
| 카드 | 메이저 아르카나 22장 (`data.sql`, 그 번호 카드가 없을 때만 넣음 → 관리자 수정 내용이 재시작 때 지워지지 않음) |
| 하루 1회 | (회원, 날짜) 한 번. 날짜는 한국 시간 0시에 바뀜. DB UNIQUE 제약으로도 막음 |
| 카드 결정 | 서버가 무작위로 카드·방향을 정함. 화면에서 누른 위치는 결과와 무관 (섞인 덱에서 한 장 뽑기와 같음) |
| 역방향 | 카드 그림을 `transform: rotate(180deg)`로 뒤집고 역방향 해석을 보여 줌 |
| 한 줄 메시지 | 해석의 첫 문장. 나머지는 자세한 해석 (관리자가 해석을 쓸 때 첫 문장을 짧게) |
| 저장 | 뽑는 즉시 기록에 자동 저장 |

DB 확인:
```sql
SELECT d.id, d.member_id, d.draw_date, d.drawn_at, c.card_number, c.name, d.is_reversed
FROM tarot_draw d JOIN tarot_card c ON c.id = d.card_id ORDER BY d.id DESC;

SELECT card_number, name, keywords FROM tarot_card ORDER BY card_number;
```

## 정상
- [ ] 카드 22장이 등록됨 (`SELECT COUNT(*) FROM tarot_card` → 22). 서버를 다시 켜도 22장 그대로
- [ ] 오늘 처음 `/tarot` → 진행 단계 ①이 초록, 뒷면 카드 22장, 버튼은 점선 "카드를 먼저 골라 주세요"(누를 수 없음)
- [ ] 카드 하나 클릭 → 그 카드가 올라오고 ②가 초록, 제목 "이 카드로 할까요?", 버튼 "이 카드로 정하기"
- [ ] 다른 카드 클릭 → 선택이 옮겨감
- [ ] "이 카드로 정하기" → ③ 결과: "오늘의 카드가 기록에 자동 저장됐어요", 카드 이름·정/역방향·한 줄 메시지·키워드 3개·해석
- [ ] 역방향이면 카드 그림이 뒤집혀 있고 "역방향" 표시가 경고색(#A5533A)
- [ ] DB에 오늘 날짜로 한 줄 생김
- [ ] 새로고침(F5) 또는 다시 `/tarot` → ④ "오늘의 카드는 이미 뽑았어요 · 날짜 시각", 고르기 화면 없이 같은 카드
- [ ] 메인 "오늘의 타로"에 같은 카드·정/역방향·한 줄 메시지, "해석 자세히 보기 →"
- [ ] "결과 링크 복사" → `/tarot/숫자` 주소가 복사되고, 열면 같은 결과
- [ ] "기록에서 보기" → `/records` (⑦ 단계에서 연결)

## 하루 1회 (규칙 2)
- [ ] 같은 날 뽑은 뒤, 개발자도구 Console에서 아래를 실행해 다시 전송 → 새로 뽑히지 않고 같은 카드, DB 줄 수 그대로
  ```js
  fetch('/tarot', {method: 'POST', headers: {'Content-Type': 'application/x-www-form-urlencoded'}, body: '_csrf=' + document.querySelector('input[name=_csrf]').value})
  ```
- [ ] 다음 날 0시가 지나면 다시 ① 고르기 화면 (또는 DB에서 `draw_date`를 어제로 바꿔 확인: `UPDATE tarot_draw SET draw_date = DATEADD('DAY', -1, draw_date) WHERE id = ?`)

## 권한·예외
- [ ] 다른 계정(시크릿 창)으로 내 `/tarot/숫자` → 404 안내 화면
- [ ] 비로그인으로 `/tarot` → 로그인 화면 → 로그인 후 `/tarot`로 복귀
- [ ] `_csrf` 없이 POST → 403

## 자동 테스트
- [ ] 전체 테스트 29개 통과 (`TarotServiceTest` 4개: 첫 뽑기 저장, 같은 날 재뽑기 막기, 자정 지나면 다시 뽑기, 한 줄 메시지 나누기)

## 추가: 카드 기본 그림 (1909년 라이더-웨이트-스미스 원본, 퍼블릭 도메인)
파일: `src/main/resources/static/images/tarot/major-00.jpg` ~ `major-21.jpg`, 출처는 `docs/tarot-images.md`
- [ ] 오늘의 타로 결과에 그 카드의 원본 그림 (아래 영어 카드 이름이 잘리지 않음)
- [ ] 역방향이면 그림도 위아래가 뒤집혀 보임
- [ ] 메인 "오늘의 타로" 칸에도 같은 그림
- [ ] 관리자가 이미지를 올린 카드는 올린 이미지가 먼저 보임 → "올린 이미지를 지우고 기본 그림(1909년 원본)으로" 체크 후 저장 → 다시 원본 그림
- [ ] 관리자가 새로 추가한 22번 이후 카드는 번호·문양 그림 (기본 그림 없음)
- [ ] 로그아웃 상태에서도 `/images/tarot/major-00.jpg` 주소가 열림 (정적 리소스는 공개)

## 추가: 결과 보충 (카드 이야기 · 연애·학업·금전 · 오늘의 조언 · 나의 기록) — 규칙 14
문장: data.sql `TAROT_STORY`(카드 번호) / `TAROT_LOVE`·`TAROT_STUDY`·`TAROT_MONEY`·`TAROT_ADVICE`(번호_U 정방향, 번호_R 역방향)

DB 확인:
```sql
SELECT category, COUNT(*) FROM interpretation WHERE category LIKE 'TAROT_%' GROUP BY category;  -- STORY 22, 나머지 각 44
SELECT draw_date, is_reversed, hit_result FROM tarot_draw WHERE member_id = ? AND card_id = ? ORDER BY draw_date DESC;
```
- [ ] 결과 화면 해석 아래에 "카드 이야기"(그림 속 상징), 연애·학업·금전 3칸, 먹색 "오늘의 조언", 맨 아래 기록 한 줄
- [ ] 같은 카드라도 정방향과 역방향의 연애·학업·금전·조언 문장이 다르다
- [ ] 처음 뽑은 카드 → "처음 만난 카드예요"
- [ ] 예전에 뽑은 카드 → "이 카드는 이번이 n번째예요 · 지난번 ○월 ○일 · 정/역방향 · 적중 체크: 맞았다/보통/틀렸다/체크 안 함" (위 SQL 과 같다)
- [ ] 기록 화면에서 지난 결과(`/tarot/{id}`)를 열면 그날 기준으로 센다 (그 뒤에 뽑은 것은 세지 않음)
- [ ] 메인 "오늘의 타로" 칸: 한 줄 메시지 아래 키워드 칩, "오늘의 조언", "연애·학업·금전 해석 보기 →"
- [ ] 관리자가 추가한 22번 이후 카드를 뽑으면 카드 이야기·주제·조언 구역은 보이지 않고, 기본 해석과 기록만 보인다
- [ ] 휴대폰 폭(375px)에서 연애·학업·금전이 한 줄에 하나씩, 가로 스크롤 없음
