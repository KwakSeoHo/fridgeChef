<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>내 냉장고 | FridgeChef</title>
</head>
<body data-page="fridge">
<%@ include file="../common/header.jspf" %>
<main class="container">
    <section class="page-title">
        <h1>내 냉장고</h1>
        <a class="btn btn--primary" href="/ingredients/new">+ 재료 추가</a>
    </section>

    <a class="recipe-banner" href="/recipes">
        <strong>오늘 뭐 먹지?</strong>
        <span>임박한 재료로 10분 레시피 추천받기 &rsaquo;</span>
    </a>
    <a class="text-link" href="/recipes/history">지난 추천 · 즐겨찾기 보기 &rsaquo;</a>

    <nav class="tabs" id="storageTabs">
        <button type="button" class="tabs__item is-active" data-location="">전체</button>
        <c:forEach var="location" items="${storageLocations}">
            <button type="button" class="tabs__item" data-location="${location.name()}">${location.label}</button>
        </c:forEach>
    </nav>

    <ul class="ingredient-list" id="ingredientList"></ul>
    <p class="empty" id="emptyMessage" hidden>등록된 재료가 없어요. 재료를 추가해보세요!</p>
</main>
<%@ include file="../common/tabbar.jspf" %>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
