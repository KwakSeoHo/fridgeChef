-- 이미 schema.sql로 테이블을 만든 DB에 레시피 호출 기록 테이블만 추가합니다. (기존 데이터는 그대로 유지)
-- 실행: sqlplus 계정/비밀번호@localhost:1521/FREEPDB1 @sql/migration/V2__recipe_request_log.sql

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
