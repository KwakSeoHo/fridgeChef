<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>지난 추천 | FridgeChef</title>
</head>
<body data-page="recipe-history">
<%@ include file="../common/header.jspf" %>
<main class="container">
    <section class="page-title">
        <h1>지난 추천</h1>
        <a class="btn btn--primary btn--small" href="/recipes">새 추천</a>
    </section>

    <nav class="tabs" id="historyTabs">
        <button type="button" class="tabs__item is-active" data-tab="history">전체 기록</button>
        <button type="button" class="tabs__item" data-tab="favorites">즐겨찾기</button>
    </nav>

    <ul class="history-list" id="historyList"></ul>
    <ul class="recipe-list" id="favoriteList" hidden></ul>
    <p class="empty" id="emptyMessage" hidden></p>
</main>
<%@ include file="../common/recipe-shopping-sheet.jspf" %>
<%@ include file="../common/tabbar.jspf" %>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
