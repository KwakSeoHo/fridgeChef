-- 이미 테이블을 만든 DB에 장보기 목록 테이블만 추가합니다. (기존 데이터는 그대로 유지)
-- 실행: sqlplus 계정/비밀번호@localhost:1521/FREEPDB1 @sql/migration/V4__shopping_item.sql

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
