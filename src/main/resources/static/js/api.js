/**
 * 서버 REST API 호출만 담당한다. (화면 처리는 app.js)
 * 모든 함수는 jQuery Promise를 반환하고, 응답은 { success, message, data } 형식이다.
 */
var Api = (function () {

    function request(method, url, data) {
        return $.ajax({
            url: url,
            method: method,
            contentType: 'application/json; charset=UTF-8',
            dataType: 'json',
            data: data ? JSON.stringify(data) : undefined
        });
    }

    return {
        signup: function (data) { return request('POST', '/api/members/signup', data); },
        login: function (data) { return request('POST', '/api/members/login', data); },
        logout: function () { return request('POST', '/api/members/logout'); },
        getMe: function () { return request('GET', '/api/members/me'); },

        getIngredients: function () { return request('GET', '/api/ingredients'); },
        getIngredient: function (id) { return request('GET', '/api/ingredients/' + id); },
        createIngredient: function (data) { return request('POST', '/api/ingredients', data); },
        updateIngredient: function (id, data) { return request('PUT', '/api/ingredients/' + id, data); },
        consumeIngredient: function (id) { return request('PATCH', '/api/ingredients/' + id + '/consume'); },
        deleteIngredient: function (id) { return request('DELETE', '/api/ingredients/' + id); },

        // refresh=true: 같은 재료여도 저장된 추천 대신 새로 추천받기
        recommendRecipes: function (refresh) {
            return request('POST', '/api/recipes/recommend?refresh=' + (refresh === true));
        },
        getRecipeHistory: function () { return request('GET', '/api/recipes/history'); },
        getRecipeHistoryDetail: function (id) { return request('GET', '/api/recipes/history/' + id); },
        deleteRecipeHistory: function (id) { return request('DELETE', '/api/recipes/history/' + id); },
        getFavoriteRecipes: function () { return request('GET', '/api/recipes/favorites'); },
        setRecipeFavorite: function (id, favorite) {
            return request('PATCH', '/api/recipes/items/' + id + '/favorite', { favorite: favorite });
        },

        getShoppingItems: function () { return request('GET', '/api/shopping-items'); },
        createShoppingItem: function (data) { return request('POST', '/api/shopping-items', data); },
        checkShoppingItem: function (id, checked) {
            return request('PATCH', '/api/shopping-items/' + id + '/check', { checked: checked });
        },
        deleteShoppingItem: function (id) { return request('DELETE', '/api/shopping-items/' + id); },
        deleteCheckedShoppingItems: function () { return request('DELETE', '/api/shopping-items/checked'); },
        // 레시피 재료 + 냉장고에 있는지(inFridge), 이미 목록에 있는지(inList)
        getRecipeShoppingIngredients: function (recipeItemId) {
            return request('GET', '/api/shopping-items/from-recipe/' + recipeItemId);
        },
        addShoppingFromRecipe: function (data) { return request('POST', '/api/shopping-items/from-recipe', data); },
        moveShoppingToFridge: function (data) { return request('POST', '/api/shopping-items/move-to-fridge', data); }
    };
})();
