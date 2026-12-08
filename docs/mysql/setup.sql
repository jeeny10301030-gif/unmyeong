-- =====================================================================
-- 운명연구소 MySQL 준비 (처음 한 번만, root 계정으로 실행)
--   1) 아래 '여기에_비밀번호' 두 군데를 원하는 같은 비밀번호로 바꾼다 (이 파일은 바꾼 채로 저장·커밋하지 말 것)
--   2) MySQL Workbench 에서 root 로 접속 → 이 파일 열기 → 번개 아이콘(Execute)
-- 표(테이블)는 만들지 않는다: 서버가 처음 켜질 때 JPA 가 만들고 data.sql 이 카드·해석 문장을 넣는다.
-- =====================================================================

-- 한글·이모지까지 저장되도록 utf8mb4
CREATE DATABASE IF NOT EXISTS unmyeong
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

-- 이 앱 전용 계정 (root 를 앱에 쓰지 않는다). 이 PC 에서만 접속
CREATE USER IF NOT EXISTS 'unmyeong'@'localhost' IDENTIFIED WITH caching_sha2_password BY '여기에_비밀번호';
-- 이미 같은 이름의 계정이 있으면 위 줄은 건너뛴다 → 로그인 방식과 비밀번호를 여기서 다시 맞춘다
-- (MySQL 8.4 는 예전 방식 mysql_native_password 를 기본으로 끈다. 그 방식 계정이면
--  "Plugin 'mysql_native_password' is not loaded" 오류로 접속이 안 된다)
ALTER USER 'unmyeong'@'localhost' IDENTIFIED WITH caching_sha2_password BY '여기에_비밀번호';

-- unmyeong 데이터베이스 안에서만 모든 권한 (다른 데이터베이스는 못 건드림)
GRANT ALL PRIVILEGES ON unmyeong.* TO 'unmyeong'@'localhost';
FLUSH PRIVILEGES;

-- 확인: 아래가 보이면 준비 끝
SHOW DATABASES LIKE 'unmyeong';
SELECT user, host, plugin FROM mysql.user WHERE user = 'unmyeong';  -- plugin 이 caching_sha2_password 여야 함
