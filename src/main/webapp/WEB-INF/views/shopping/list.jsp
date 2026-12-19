<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>장보기 목록 | FridgeChef</title>
</head>
<body data-page="shopping">
<%@ include file="../common/header.jspf" %>
<main class="container">
    <section class="page-title">
        <h1>장보기 목록</h1>
    </section>

    <form class="card shopping-form" id="shoppingForm" novalidate>
        <input class="form__input shopping-form__name" type="text" id="shoppingName" maxlength="50"
               placeholder="살 재료 (예: 계란)" aria-label="재료 이름">
        <input class="form__input shopping-form__quantity" type="text" id="shoppingQuantity" maxlength="30"
               placeholder="수량" aria-label="수량 (선택)">
        <button type="submit" class="btn btn--primary">추가</button>
    </form>
    <p class="form__error" id="shoppingError"></p>

    <ul class="shopping-list" id="shoppingList"></ul>
    <p class="empty" id="emptyMessage" hidden>살 것을 적어두면 마트에서 체크하며 장볼 수 있어요.</p>

    <div class="shopping-actions" id="shoppingActions" hidden>
        <button type="button" class="btn btn--ghost" id="clearCheckedButton">체크 항목 지우기</button>
        <button type="button" class="btn btn--primary" id="openMoveButton">
            <span><span id="checkedCount">0</span>개 냉장고에 넣기</span>
        </button>
    </div>
</main>

<dialog class="sheet" id="moveSheet">
    <form class="sheet__body" id="moveForm" novalidate>
        <h2 class="sheet__title">냉장고에 넣기</h2>
        <p class="sheet__desc">보관 위치와 유통기한을 입력하면 냉장고에 등록되고 장보기 목록에서는 빠져요.</p>
        <ul class="move-list" id="moveList"></ul>
        <p class="form__error" id="moveError"></p>
        <div class="form__actions">
            <button type="button" class="btn btn--ghost js-close-sheet">취소</button>
            <button type="submit" class="btn btn--primary">저장</button>
        </div>
    </form>
</dialog>

<%-- 냉장고에 넣기 창의 보관 위치 선택지. app.js가 항목마다 복사해서 쓴다. --%>
<template id="storageOptions">
    <c:forEach var="location" items="${storageLocations}">
        <option value="${location.name()}">${location.label}</option>
    </c:forEach>
</template>

<%@ include file="../common/tabbar.jspf" %>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
