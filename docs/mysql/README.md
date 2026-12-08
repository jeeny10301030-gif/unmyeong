# MySQL 로 실행하기 (⑩)

개발할 때는 지금처럼 H2(실행 구성 **UnmyeongApplication**), 최종 확인·발표는 MySQL(실행 구성 **UnmyeongApplication (MySQL)**).
설정 파일: `application.properties`(공통) / `application-h2.properties` / `application-mysql.properties`

> 비밀번호는 **파일에 쓰지 않는다.** 환경 변수로만 넘긴다 → Git 에 올라가지 않는다.

## 1. MySQL 에 데이터베이스·계정 만들기 (처음 한 번)
1. **MySQL Workbench** 실행 → `Local instance MySQL84` 에 **root** 로 접속
2. `File → Open SQL Script…` → 프로젝트의 `docs/mysql/setup.sql`
3. 파일 안 `'여기에_비밀번호'` **두 군데**를 정한 비밀번호로 바꾼다 (같은 값)
4. 번개 아이콘(⚡ Execute) → 맨 아래 결과에 `unmyeong` 과 `caching_sha2_password` 가 보이면 끝
5. **바꾼 파일은 저장하지 말고 닫는다** (저장했다면 비밀번호를 다시 `'여기에_비밀번호'` 로 되돌릴 것)

## 2. 환경 변수 정하기
Windows 검색에서 **"계정의 환경 변수 편집"** → 위쪽 "사용자 변수"에서 **새로 만들기**:

| 변수 이름 | 값 |
|---|---|
| `DB_PASSWORD` | 1번에서 정한 비밀번호 |
| `ADMIN_PASSWORD` | 관리자 계정 비밀번호 (처음 켤 때 `admin@unmyeong.local` 관리자를 만든다) |

(PowerShell 로 정해도 되지만, 그러면 비밀번호가 명령 기록에 남는다 → 창으로 정하는 것을 추천)

## 3. 실행
1. **IntelliJ 를 완전히 끄고 다시 켠다** (켜져 있던 IntelliJ 는 새 환경 변수를 모른다)
2. 위쪽 실행 구성에서 **UnmyeongApplication (MySQL)** 선택 → ▶
3. 로그에 `The following 1 profile is active: "mysql"` → `Started UnmyeongApplication`

## 4. 확인 (Workbench, unmyeong 데이터베이스)
```sql
USE unmyeong;
SHOW TABLES;                                        -- 9개
SELECT COUNT(*) FROM tarot_card;                    -- 22
SELECT category, COUNT(*) FROM interpretation GROUP BY category;  -- 12종류, 합계 51
SELECT email, role FROM member;                     -- 관리자 1명 (ADMIN_PASSWORD 를 정했을 때)
```
그다음 `http://localhost:8080` → 가입 → 체크리스트 `docs/checklists/10-final.md` 순서대로.

## 이럴 때는
| 로그에 나온 말 | 원인 | 해결 |
|---|---|---|
| `MySQL 비밀번호가 정해지지 않았습니다` | `DB_PASSWORD` 없음, 또는 IntelliJ 를 다시 안 켬 | 2번 → IntelliJ 완전히 재시작 |
| `Access denied for user 'unmyeong'@'localhost'` | 비밀번호가 다름 | `DB_PASSWORD` 값 확인, 또는 setup.sql 다시 실행 |
| `Plugin 'mysql_native_password' is not loaded` | 예전에 만든 `unmyeong` 계정이 옛 로그인 방식 | setup.sql 다시 실행 (ALTER USER 줄이 고쳐 준다) |
| `Unknown database 'unmyeong'` | 1번을 안 함 | setup.sql 실행 |
| `Communications link failure` | MySQL 서비스가 꺼짐 | Windows "서비스"에서 `MySQL84` 시작 |
| 관리자로 로그인이 안 됨 | `ADMIN_PASSWORD` 없이 처음 켬 | 2번에서 정하고 다시 켜기 (이미 있으면 다시 만들지 않음) |

## 알아 둘 것
- **H2 에 있던 회원·기록은 MySQL 로 옮겨지지 않는다.** MySQL 에서는 새로 가입한다. 카드 22장과 해석 문장은 data.sql 이 자동으로 넣는다.
- 관리자가 올린 카드 이미지(`uploads/`)는 DB 와 상관없이 그대로 쓰인다. 다른 PC 로 옮기면 다시 올려야 한다.
- 표는 JPA(`ddl-auto=update`)가 만든다. 수업 프로젝트에는 충분하지만, 실제 서비스라면 `validate` + Flyway 같은 도구로 표 변경을 관리한다.
- MySQL 에서는 표·칸 이름을 백틱으로 감싼다(`globally_quoted_identifiers`). MySQL 8 의 키워드 `MEMBER` 와 겹치지 않게 하기 위해서다.
