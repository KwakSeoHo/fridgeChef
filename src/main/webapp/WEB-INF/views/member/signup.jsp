<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>회원가입 | FridgeChef</title>
</head>
<body data-page="signup">
<main class="auth">
    <h1 class="auth__title">회원가입</h1>

    <form id="signupForm" class="card form" novalidate>
        <label class="form__label" for="email">이메일</label>
        <input class="form__input" type="email" id="email" name="email" autocomplete="email" required>

        <label class="form__label" for="password">비밀번호 (8자 이상)</label>
        <input class="form__input" type="password" id="password" name="password"
               autocomplete="new-password" minlength="8" required>

        <label class="form__label" for="passwordConfirm">비밀번호 확인</label>
        <input class="form__input" type="password" id="passwordConfirm" name="passwordConfirm"
               autocomplete="new-password" required>

        <label class="form__label" for="nickname">닉네임</label>
        <input class="form__input" type="text" id="nickname" name="nickname" maxlength="30" required>

        <p class="form__error" id="formError"></p>
        <button type="submit" class="btn btn--primary btn--block">가입하기</button>
    </form>

    <p class="auth__link">이미 계정이 있나요? <a href="/login">로그인</a></p>
</main>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
