-- =====================================================================
-- 서버가 켜질 때 data.sql 보다 먼저 실행된다 (JPA 가 표를 만든 다음).
--
-- interpretation(해석 문장) 표는 data.sql 로만 채우고, 다른 표가 이 표를 참조하지 않는다.
-- Hibernate 는 이 표를 처음 만들 때 category 칸에 "그때 있던 종류만 허용"하는 CHECK 제약을 붙이는데,
-- ddl-auto=update 는 이 제약을 고쳐 주지 않는다. 그래서 InterpretationCategory 에 종류를 새로 추가하면
-- 기존 DB(H2 파일, MySQL)에서 data.sql 이 CHECK 위반으로 실패한다.
-- → 이 표만 매번 CHECK 없이 다시 만든다 (내용은 바로 다음 data.sql 이 다시 넣는다).
-- H2(MODE=MySQL)와 MySQL 8 이 모두 받는 문법으로 쓴다.
-- =====================================================================
DROP TABLE IF EXISTS interpretation;

CREATE TABLE interpretation (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    category VARCHAR(30)  NOT NULL,
    code     VARCHAR(20)  NOT NULL,
    content  VARCHAR(500) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_interpretation_category_code UNIQUE (category, code)
);
