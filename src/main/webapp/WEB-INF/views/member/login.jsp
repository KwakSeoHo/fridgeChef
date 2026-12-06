<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>로그인 | FridgeChef</title>
</head>
<body data-page="login">
<main class="auth">
    <h1 class="auth__title">FridgeChef</h1>
    <p class="auth__desc">냉장고 속 재료로 10분 요리</p>

    <form id="loginForm" class="card form" novalidate>
        <label class="form__label" for="email">이메일</label>
        <input class="form__input" type="email" id="email" name="email" autocomplete="email" required>

        <label class="form__label" for="password">비밀번호</label>
        <input class="form__input" type="password" id="password" name="password"
               autocomplete="current-password" required>

        <p class="form__error" id="formError"></p>
        <button type="submit" class="btn btn--primary btn--block">로그인</button>
    </form>

    <p class="auth__link">처음이신가요? <a href="/signup">회원가입</a></p>
</main>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
