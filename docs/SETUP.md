# FridgeChef 실행 방법

## 준비물
- JDK 21, Maven 3.9 이상
- Oracle Database (무료: Oracle Database 23ai Free 권장)
- Claude API 키 (https://console.anthropic.com 에서 발급)

## 1. DB 테이블 만들기
애플리케이션용 Oracle 계정으로 접속해서 `sql/schema.sql` 을 실행합니다.

```bash
sqlplus 계정/비밀번호@localhost:1521/FREEPDB1 @sql/schema.sql
```

다시 만들고 싶으면 `sql/drop.sql` 실행 후 `sql/schema.sql` 을 다시 실행합니다. (데이터가 모두 지워집니다)

## 2. 비밀 정보 설정 (둘 중 하나)

**방법 A. application-local.yml (추천)**

```bash
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
```

복사한 파일에 DB 주소, 계정, 비밀번호, Claude API 키를 넣습니다.
이 파일은 `.gitignore` 에 등록되어 있어 커밋되지 않습니다.

**방법 B. 환경변수**

| 환경변수 | 설명 | 예시 |
|---|---|---|
| `DB_URL` | Oracle JDBC 주소 | `jdbc:oracle:thin:@localhost:1521/FREEPDB1` |
| `DB_USERNAME` | DB 계정 | `fridgechef` |
| `DB_PASSWORD` | DB 비밀번호 | |
| `ANTHROPIC_API_KEY` | Claude API 키 | `sk-ant-...` |
| `CLAUDE_MODEL` | (선택) 사용할 모델. 기본값 `claude-haiku-5-5` | |
| `COOKIE_SECURE` | (선택) HTTPS로 배포하면 `true`. 기본값 `false` | |
| `SPRING_PROFILES_ACTIVE` | (선택) 기본값 `local` | |
| `PORT` | (선택) 기본값 `8080` | |

## 3. 실행

```bash
mvn spring-boot:run
```

브라우저에서 http://localhost:8080 접속 → 회원가입 → 로그인 → 재료 등록 → 레시피 추천

배포용 WAR 파일 만들기: `mvn package` → `target/fridgechef-0.0.1-SNAPSHOT.war`
(`java -jar target/fridgechef-0.0.1-SNAPSHOT.war` 로도 실행할 수 있습니다)

## REST API 목록
모든 API는 `{ "success": true/false, "message": "...", "data": ... }` 형식으로 응답합니다.
로그인이 필요한 API를 로그인 없이 호출하면 401 을 반환합니다.

| 메서드 | 주소 | 설명 |
|---|---|---|
| POST | `/api/members/signup` | 회원가입 `{ email, password, nickname }` |
| POST | `/api/members/login` | 로그인 `{ email, password }` (세션 생성) |
| POST | `/api/members/logout` | 로그아웃 |
| GET | `/api/members/me` | 내 정보 |
| GET | `/api/ingredients` | 내 식재료 목록 (유통기한 빠른 순, D-Day 포함) |
| GET | `/api/ingredients/{id}` | 식재료 1개 조회 |
| POST | `/api/ingredients` | 식재료 등록 `{ name, quantity, storageLocation, expiryDate }` |
| PUT | `/api/ingredients/{id}` | 식재료 수정 |
| PATCH | `/api/ingredients/{id}/consume` | 소비 완료 처리 |
| DELETE | `/api/ingredients/{id}` | 삭제 |
| POST | `/api/recipes/recommend` | AI 레시피 추천 (5~10분, 1인분, 3개). 지난번과 재료가 같으면 저장된 추천을 돌려줌 (`reused: true`) |
| POST | `/api/recipes/recommend?refresh=true` | 다른 레시피 받기: 같은 재료로 받았던 레시피를 빼고 새로 추천 |
| GET | `/api/recipes/history` | 지난 추천 목록 (최근 50개) |
| GET | `/api/recipes/history/{id}` | 지난 추천 상세 |
| DELETE | `/api/recipes/history/{id}` | 추천 기록 삭제 |
| GET | `/api/recipes/favorites` | 즐겨찾기한 레시피 목록 |
| PATCH | `/api/recipes/items/{id}/favorite` | 레시피 즐겨찾기 `{ favorite: true/false }` |
| GET | `/api/shopping-items` | 내 장보기 목록 (안 산 항목 먼저) |
| POST | `/api/shopping-items` | 장보기 목록에 추가 `{ name, quantity }` (같은 이름의 안 산 항목이 있으면 409) |
| GET | `/api/shopping-items/from-recipe/{recipeItemId}` | 레시피 재료 + 냉장고에 있는지(`inFridge`), 이미 목록에 있는지(`inList`) |
| POST | `/api/shopping-items/from-recipe` | 레시피 재료 담기 `{ recipeItemId, ingredients: [...] }` (이미 있는 재료는 건너뜀) |
| PATCH | `/api/shopping-items/{id}/check` | 체크/해제 `{ checked: true/false }` |
| DELETE | `/api/shopping-items/{id}` | 항목 삭제 |
| DELETE | `/api/shopping-items/checked` | 체크한 항목 모두 삭제 |
| POST | `/api/shopping-items/move-to-fridge` | 냉장고에 넣기 `{ items: [{ id, name, quantity, storageLocation, expiryDate }] }` → 식재료로 등록하고 장보기 목록에서 삭제 (한 트랜잭션) |

`storageLocation`: `FRIDGE`(냉장) / `FREEZER`(냉동) / `ROOM`(실온)
`expiryStatus`: `EXPIRED`(만료, 회색) / `URGENT`(D-3 이내, 빨강) / `WARNING`(D-7 이내, 노랑) / `SAFE`(초록)
임박 기준 일수는 `ExpiryPolicy` 상수 클래스에서 바꿀 수 있습니다.

## 보안 관련 설정
- 비밀번호: BCrypt 해시 저장, 72바이트(BCrypt 한도) 초과 시 가입 거부
- 세션: 로그인 시 세션 재발급, 쿠키 `HttpOnly` + `SameSite=Lax` (+ HTTPS 배포 시 `COOKIE_SECURE=true`)
- 데이터 접근: 모든 식재료 쿼리에 `member_id` 조건 → 다른 회원의 재료는 조회/수정/삭제 불가
- SQL: MyBatis `#{}` 바인딩만 사용 (`${}` 사용 금지)
- 화면: 사용자 입력과 AI 응답은 `escapeHtml` 후 출력, jQuery CDN은 `integrity`로 변조 검사
- 응답 헤더: `X-Frame-Options`, `X-Content-Type-Options`, `Referrer-Policy` (`SecurityHeaderFilter`)
- 레시피 추천: 회원별 10초에 1번 (`RecipePolicy`), 서버 메모리 기준
- 재료 등록: 회원당 보관 중인 재료 최대 200개 (`IngredientPolicy`)
- 장보기 목록: 회원당 최대 100개 (`ShoppingPolicy`), 모든 쿼리에 `member_id` 조건, 레시피에서 담을 때 본인 추천인지 확인

## AI 토큰 비용 방지
기준값은 모두 `RecipePolicy` 상수에 있습니다.
- 프롬프트에는 유통기한이 남은 재료를 임박한 순으로 최대 30개까지만 보냄
- 응답 최대 토큰(max_tokens) 4,000
- 회원당 하루 20번, 서비스 전체 하루 1,000번까지 추천 가능 (`recipe_request_log` 테이블 기준)
- Claude API 대기 시간 60초, 실패 시 재시도 1번
- 호출마다 `recipe_request_log`에 입력/출력 토큰 수를 기록 → 사용량 확인용
- 코드와 별개로 Anthropic Console에서 월 사용 한도(spend limit)를 꼭 설정하세요

- 지난번과 같은 재료 조합(재료 이름 기준)으로 추천을 누르면 Claude를 호출하지 않고 저장된 추천을 보여줌 (비용 0, 하루 횟수 차감 없음)

## DB 변경 이력 (이미 테이블을 만든 경우)
데이터를 지우지 않고 아래 스크립트 중 아직 실행하지 않은 것만 순서대로 실행하면 됩니다.
- `sql/migration/V2__recipe_request_log.sql`: 레시피 호출 기록
- `sql/migration/V3__recipe_history.sql`: 레시피 추천 기록, 즐겨찾기
- `sql/migration/V4__shopping_item.sql`: 장보기 목록
- 이미 DB를 만들었다면 `sql/drop.sql` → `sql/schema.sql` 순서로 다시 실행해야 문자열 컬럼이 글자(CHAR) 단위로 바뀝니다

## 폴더 구조

```
src/main/java/com/fridgechef
├── common       공통 응답(ApiResponse), 전역 예외 처리, 상수, 로그인 체크 인터셉터
├── member       회원가입/로그인 (Controller → Service → Mapper)
├── ingredient   식재료 CRUD, D-Day 계산
├── recipe       Claude API 레시피 추천
├── shopping     장보기 목록, 냉장고에 넣기
└── view         JSP 화면 컨트롤러 (데이터는 화면에서 REST API로 조회)
src/main/resources
├── mapper       MyBatis XML
└── static       css/style.css, js/api.js(서버 통신), js/app.js(화면 처리)
src/main/webapp/WEB-INF/views   JSP
sql              Oracle DDL
```
