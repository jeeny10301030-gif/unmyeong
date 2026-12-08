# 무료 배포 방법 (Render + TiDB Cloud)

- **서버**: Render 무료 웹 서비스 (Dockerfile 로 빌드)
- **DB**: TiDB Cloud Starter (무료, MySQL 호환) → 우리 `mysql` 프로필을 그대로 쓴다
- 비밀번호·API 키는 **각 사이트의 환경 변수 화면에만** 넣는다. 파일·채팅에 쓰지 않는다.

## 알아 둘 제한 (무료라서)
| 제한 | 영향 | 대처 |
|---|---|---|
| 15분 동안 접속이 없으면 서버가 잠든다 | 처음 열 때 1분쯤 걸린다 | 발표 5분 전에 한 번 열어 둔다 |
| 디스크가 재시작 때 지워진다 | 관리자가 올린 카드 이미지가 사라진다 | 발표용은 기본 이미지로 충분 |
| 로그인 세션이 서버 메모리에 있다 | 서버가 잠들었다 깨면 다시 로그인 | — |
| TiDB 는 MySQL 과 거의 같지만 100% 같지는 않다 | 처음 켤 때 로그 확인 | 아래 "문제가 생기면" |

---

## 1. TiDB Cloud — DB 만들기 (직접)
1. https://tidbcloud.com 가입 → **Starter** 클러스터 만들기 (지역은 가까운 곳, 예: Tokyo)
2. 클러스터 → **Connect** → 비밀번호 만들기 (화면에만 표시, 따로 보관)
3. **SQL Editor** 에서 실행: `CREATE DATABASE unmyeong;`
4. Connect 화면의 **Host**, **Port(4000)**, **User**(`xxxx.root` 모양)를 적어 둔다

## 2. GitHub — 코드 올리기
Render 는 GitHub 저장소에서 코드를 가져온다. `.gitignore` 에 `data/`(H2 DB)·`uploads/`·`build/` 가 이미 빠져 있다.
```
git init
git add .
git commit -m "배포 준비"
```
GitHub 에서 빈 저장소를 만든 뒤 화면에 나오는 `git remote add origin ...`, `git push -u origin main` 을 실행한다.

## 3. Render — 서버 만들기 (직접)
1. https://render.com 가입 (GitHub 계정으로) → **New → Web Service** → 위 저장소 선택
2. **Language: Docker** (Dockerfile 을 알아서 찾는다), **Instance Type: Free**
3. **Environment Variables** 에 아래를 넣는다

| 이름 | 값 |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `mysql` |
| `DB_URL` | `jdbc:mysql://<Host>:4000/unmyeong?sslMode=VERIFY_IDENTITY&serverTimezone=Asia/Seoul&characterEncoding=UTF-8` |
| `DB_USERNAME` | TiDB 의 User (`xxxx.root`) |
| `DB_PASSWORD` | TiDB 비밀번호 |
| `ADMIN_EMAIL` | 관리자 로그인 이메일 |
| `ADMIN_PASSWORD` | 관리자 비밀번호 (처음 켤 때 관리자 계정을 만든다) |
| `ANTHROPIC_API_KEY` | (선택) 신년운세 AI 용. 없으면 신년운세만 "다시 시도"가 뜬다 |

4. **Create Web Service** → 빌드 5~10분 → 로그에 `Started UnmyeongApplication` 이 나오면
   `https://<이름>.onrender.com` 으로 접속

`PORT` 는 Render 가 알아서 넣는다 (`server.port=${PORT:8080}`). TiDB 는 TLS 접속이 필수라 `sslMode=VERIFY_IDENTITY` 를 꼭 붙인다.

## 문제가 생기면 (Render 의 Logs 화면)
- `MySQL 비밀번호가 정해지지 않았습니다` → `DB_PASSWORD` 빠짐
- `Access denied` → User 가 `xxxx.root` 전체인지, 비밀번호 확인
- `Unknown database 'unmyeong'` → 1-3 의 `CREATE DATABASE` 안 함
- `SSL` / `secure transport` → `DB_URL` 에 `sslMode=VERIFY_IDENTITY` 빠짐
- `OutOfMemoryError` / 계속 재시작 → 무료 서버 메모리 부족. Dockerfile 의 `MaxRAMPercentage` 를 60 으로 낮춰 본다

## 이번에 바뀐 파일
- `Dockerfile`, `.dockerignore` (새로 만듦)
- `application.properties`: `server.port=${PORT:8080}`, `server.forward-headers-strategy=framework`
  (Render 앞단이 HTTPS 를 처리하므로 프록시 헤더를 믿게 함. 로컬 실행에는 영향 없음)

## 확인한 것 / 못 한 것
- 확인: jar 빌드, `PORT=8095` 로 실행 시 그 포트로 켜짐, 메모리 350MB 제한에서 정상 시작(약 12초), 로그인 화면 200, 비로그인 접근 → `/login` 으로 이동
- 못 함: 이 PC 에 Docker 가 없어 이미지 빌드는 Render 에서 처음 확인된다. TiDB 실제 접속도 계정을 만든 뒤에 확인된다.
