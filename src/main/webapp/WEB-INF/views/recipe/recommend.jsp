<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>레시피 추천 | FridgeChef</title>
</head>
<body data-page="recipes">
<%@ include file="../common/header.jspf" %>
<main class="container">
    <section class="page-title">
        <h1>10분 레시피 추천</h1>
        <a class="btn btn--ghost btn--small" href="/recipes/history">지난 추천</a>
    </section>
    <p class="page-desc">유통기한이 임박한 재료부터 활용한 1인분 레시피를 AI가 추천해드려요.</p>

    <button type="button" class="btn btn--primary btn--block" id="recommendButton" data-refresh="false">레시피 추천받기</button>

    <div class="loading" id="loading" hidden>
        <span class="loading__spinner"></span>
        <p>재료를 살펴보고 레시피를 고르는 중이에요...</p>
    </div>
    <p class="form__error" id="recipeError"></p>
    <p class="notice" id="reusedNotice" hidden></p>

    <ul class="recipe-list" id="recipeList"></ul>
</main>
<%@ include file="../common/recipe-shopping-sheet.jspf" %>
<%@ include file="../common/tabbar.jspf" %>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
