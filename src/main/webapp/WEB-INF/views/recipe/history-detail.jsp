<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>추천 기록 | FridgeChef</title>
</head>
<body data-page="recipe-history-detail">
<%@ include file="../common/header.jspf" %>
<main class="container" id="historyDetail" data-id="${historyId}">
    <section class="page-title">
        <h1>추천 기록</h1>
        <a class="btn btn--ghost btn--small" href="/recipes/history">목록</a>
    </section>

    <p class="page-desc" id="historyMeta"></p>
    <p class="form__error" id="historyError"></p>
    <ul class="recipe-list" id="recipeList"></ul>

    <button type="button" class="btn btn--ghost btn--block js-delete-history" id="deleteHistoryButton"
            data-id="${historyId}">이 기록 삭제</button>
</main>
<%@ include file="../common/recipe-shopping-sheet.jspf" %>
<%@ include file="../common/tabbar.jspf" %>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
