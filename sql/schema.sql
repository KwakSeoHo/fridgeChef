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

-- ===== 레시피 추천 기록 (지난 추천 다시 보기, 같은 재료 재사용에 사용) =====
CREATE TABLE recipe_recommendation (
    id                NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id         NUMBER        NOT NULL,
    ingredient_key    VARCHAR2(64)  NOT NULL,                 -- 추천에 쓴 재료 이름 조합의 SHA-256 값
    used_ingredients  CLOB          NOT NULL,                 -- 추천에 쓴 재료 이름 (예: 계란, 두부, 대파)
    created_at        TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_recommendation_member FOREIGN KEY (member_id) REFERENCES member (id) ON DELETE CASCADE
);

CREATE INDEX idx_recommendation_member ON recipe_recommendation (member_id, created_at);
CREATE INDEX idx_recommendation_key ON recipe_recommendation (member_id, ingredient_key, created_at);

-- 추천 1번에 들어 있는 레시피 (보통 3개)
CREATE TABLE recipe_item (
    id                 NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recommendation_id  NUMBER         NOT NULL,
    sort_order         NUMBER(2)      NOT NULL,
    name               VARCHAR2(100 CHAR) NOT NULL,
    cooking_minutes    NUMBER(3)      NOT NULL,
    ingredients        CLOB           NOT NULL,               -- 재료 목록 (한 줄에 하나)
    steps              CLOB           NOT NULL,               -- 조리 순서 (한 줄에 하나)
    favorite           NUMBER(1)      DEFAULT 0 NOT NULL,     -- 즐겨찾기 1, 아니면 0
    CONSTRAINT fk_recipe_item_recommendation FOREIGN KEY (recommendation_id)
        REFERENCES recipe_recommendation (id) ON DELETE CASCADE,
    CONSTRAINT ck_recipe_item_favorite CHECK (favorite IN (0, 1))
);

CREATE INDEX idx_recipe_item_recommendation ON recipe_item (recommendation_id, sort_order);

-- ===== 장보기 목록 (냉장고에 넣으면 이 테이블에서는 삭제된다) =====
CREATE TABLE shopping_item (
    id              NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id       NUMBER         NOT NULL,
    name            VARCHAR2(50 CHAR) NOT NULL,                  -- 식재료 이름과 같은 길이
    quantity        VARCHAR2(30 CHAR),
    checked         NUMBER(1)      DEFAULT 0 NOT NULL,           -- 산 것(체크) 1, 아니면 0
    source          VARCHAR2(20)   DEFAULT 'MANUAL' NOT NULL,    -- MANUAL(직접 추가) / RECIPE(레시피에서 담기)
    recipe_item_id  NUMBER,                                      -- 레시피에서 담았을 때 그 레시피
    created_at      TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
    updated_at      TIMESTAMP      DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT fk_shopping_member FOREIGN KEY (member_id) REFERENCES member (id) ON DELETE CASCADE,
    CONSTRAINT fk_shopping_recipe_item FOREIGN KEY (recipe_item_id) REFERENCES recipe_item (id) ON DELETE SET NULL,
    CONSTRAINT ck_shopping_checked CHECK (checked IN (0, 1)),
    CONSTRAINT ck_shopping_source CHECK (source IN ('MANUAL', 'RECIPE'))
);

-- 내 장보기 목록 조회(회원별, 안 산 것 먼저)용 인덱스
CREATE INDEX idx_shopping_member ON shopping_item (member_id, checked, id);
-- 레시피 기록을 지울 때 recipe_item_id를 NULL로 바꾸는 작업용 인덱스
CREATE INDEX idx_shopping_recipe_item ON shopping_item (recipe_item_id);
