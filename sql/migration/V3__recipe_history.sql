-- 이미 테이블을 만든 DB에 레시피 추천 기록 테이블만 추가합니다. (기존 데이터는 그대로 유지)
-- 실행: sqlplus 계정/비밀번호@localhost:1521/FREEPDB1 @sql/migration/V3__recipe_history.sql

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
