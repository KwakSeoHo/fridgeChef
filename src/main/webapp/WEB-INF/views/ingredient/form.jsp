<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <%@ include file="../common/head.jspf" %>
    <title>재료 ${empty ingredientId ? '추가' : '수정'} | FridgeChef</title>
</head>
<body data-page="ingredient-form">
<%@ include file="../common/header.jspf" %>
<main class="container">
    <section class="page-title">
        <h1>재료 ${empty ingredientId ? '추가' : '수정'}</h1>
    </section>

    <form id="ingredientForm" class="card form" data-id="${ingredientId}" novalidate>
        <label class="form__label" for="name">재료 이름</label>
        <input class="form__input" type="text" id="name" name="name" maxlength="50"
               placeholder="예: 계란" required>

        <label class="form__label" for="quantity">수량 (선택)</label>
        <input class="form__input" type="text" id="quantity" name="quantity" maxlength="30"
               placeholder="예: 3개, 200g">

        <span class="form__label">보관 위치</span>
        <div class="radio-group">
            <c:forEach var="location" items="${storageLocations}" varStatus="status">
                <label class="radio-group__item">
                    <input type="radio" name="storageLocation" value="${location.name()}"
                           ${status.first ? 'checked' : ''}>
                    <span>${location.label}</span>
                </label>
            </c:forEach>
        </div>

        <label class="form__label" for="expiryDate">유통기한</label>
        <input class="form__input" type="date" id="expiryDate" name="expiryDate" required>

        <p class="form__error" id="formError"></p>
        <div class="form__actions">
            <a class="btn btn--ghost" href="/fridge">취소</a>
            <button type="submit" class="btn btn--primary">저장</button>
        </div>
    </form>
</main>
<%@ include file="../common/tabbar.jspf" %>
<%@ include file="../common/scripts.jspf" %>
</body>
</html>
