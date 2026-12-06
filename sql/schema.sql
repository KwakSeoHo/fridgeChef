-- FridgeChef Oracle DDL (Oracle Database 23ai Free / 21c XE / 19c 이상)
-- 문자열 컬럼은 'CHAR' 단위: 한글(1글자 3바이트)도 지정한 글자 수만큼 저장된다.
-- 실행: 애플리케이션용 계정으로 접속한 뒤 이 파일을 실행하세요.
--   예) sqlplus fridgechef/비밀번호@localhost:1521/FREEPDB1 @sql/schema.sql

-- ===== 회원 =====
CREATE TABLE member (
    id              NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email           VARCHAR2(100 CHAR) NOT NULL,
    password        VARCHAR2(100 CHAR),                          -- 소셜 로그인 회원은 비밀번호 없음
    nickname        VARCHAR2(30 CHAR)  NOT NULL,
    login_provider  VARCHAR2(20)   DEFAULT 'EMAIL' NOT NULL, -- EMAIL / KAKAO / GOOGLE
    provider_id     VARCHAR2(100 CHAR),                          -- 소셜 로그인 시 제공자의 회원 식별값
    created_at      TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT uk_member_provider_email UNIQUE (login_provider, email),
    CONSTRAINT ck_member_login_provider CHECK (login_provider IN ('EMAIL', 'KAKAO', 'GOOGLE'))
);

-- ===== 식재료 =====
CREATE TABLE ingredient (
    id                NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id         NUMBER         NOT NULL,
    name              VARCHAR2(50 CHAR) NOT NULL,
    quantity          VARCHAR2(30 CHAR),                           -- 예: 3개, 200g, 반 봉지
    storage_location  VARCHAR2(20)   NOT NULL,                -- FRIDGE / FREEZER / ROOM
    expiry_date       DATE           NOT NULL,
    status            VARCHAR2(20)   DEFAULT 'ACTIVE' NOT NULL, -- ACTIVE / CONSUMED
    consumed_at       TIMESTAMP,
    created_at        TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at        TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_ingredient_member FOREIGN KEY (member_id) REFERENCES member (id) ON DELETE CASCADE,
    CONSTRAINT ck_ingredient_storage CHECK (storage_location IN ('FRIDGE', 'FREEZER', 'ROOM')),
    CONSTRAINT ck_ingredient_status CHECK (status IN ('ACTIVE', 'CONSUMED'))
);

-- 내 냉장고 목록 조회(회원별 + 상태 + 유통기한 순)용 인덱스
CREATE INDEX idx_ingredient_member_status ON ingredient (member_id, status, expiry_date);

-- ===== 레시피 추천 호출 기록 (AI 토큰 사용량, 하루 호출 횟수 제한에 사용) =====
CREATE TABLE recipe_request_log (
    id             NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id      NUMBER        NOT NULL,
    status         VARCHAR2(20)  NOT NULL,                  -- REQUESTED / SUCCESS / FAILED
    input_tokens   NUMBER        DEFAULT 0 NOT NULL,
    output_tokens  NUMBER        DEFAULT 0 NOT NULL,
    created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_recipe_log_member FOREIGN KEY (member_id) REFERENCES member (id) ON DELETE CASCADE,
    CONSTRAINT ck_recipe_log_status CHECK (status IN ('REQUESTED', 'SUCCESS', 'FAILED'))
);

-- 회원별 하루 호출 횟수 / 전체 하루 호출 횟수 조회용 인덱스
CREATE INDEX idx_recipe_log_member_created ON recipe_request_log (member_id, created_at);
CREATE INDEX idx_recipe_log_created ON recipe_request_log (created_at);
