/**
 * 화면 렌더링과 이벤트 처리만 담당한다. (서버 통신은 api.js)
 * <body data-page="..."> 값에 따라 해당 화면의 초기화 함수를 실행한다.
 */
$(function () {

    // ===== 공통 =====

    // 유통기한 상태(ExpiryStatus) -> 배지 CSS 클래스
    var BADGE_CLASS = {
        EXPIRED: 'badge--expired',
        URGENT: 'badge--urgent',
        WARNING: 'badge--warning',
        SAFE: 'badge--safe'
    };

    function escapeHtml(value) {
        return $('<div>').text(value == null ? '' : value).html();
    }

    function errorMessage(xhr) {
        return (xhr.responseJSON && xhr.responseJSON.message) || '요청을 처리하지 못했습니다.';
    }

    // 로그인이 풀린 상태에서 API를 호출하면 로그인 화면으로 보낸다.
    $(document).ajaxError(function (event, xhr) {
        if (xhr.status === 401 && $('body').data('page') !== 'login') {
            location.href = '/login';
        }
    });

    function initHeader() {
        Api.getMe().done(function (res) {
            $('#memberNickname').text(res.data.nickname + '님');
        });
    }

    // 화면(data-page) -> 하단 탭바에서 표시할 탭
    var TAB_BY_PAGE = {
        'fridge': 'fridge',
        'ingredient-form': 'fridge',
        'recipes': 'recipes',
        'recipe-history': 'recipes',
        'recipe-history-detail': 'recipes',
        'shopping': 'shopping'
    };

    function markActiveTab() {
        var tab = TAB_BY_PAGE[$('body').data('page')];
        $('#appTabbar .app-tabbar__item[data-tab="' + tab + '"]').addClass('is-active');
    }

    // 장보기 담기 창, 냉장고에 넣기 창 공통: [취소]로 닫기
    $(document).on('click', '.js-close-sheet', function () {
        $(this).closest('dialog')[0].close();
    });

    $(document).on('click', '#logoutButton', function () {
        Api.logout().always(function () {
            location.href = '/login';
        });
    });

    // ===== 로그인 =====

    function initLogin() {
        $(document).on('submit', '#loginForm', function (e) {
            e.preventDefault();
            var data = { email: $('#email').val(), password: $('#password').val() };
            Api.login(data)
                .done(function () { location.href = '/fridge'; })
                .fail(function (xhr) { $('#formError').text(errorMessage(xhr)); });
        });
    }

    // ===== 회원가입 =====

    function initSignup() {
        $(document).on('submit', '#signupForm', function (e) {
            e.preventDefault();
            if ($('#password').val() !== $('#passwordConfirm').val()) {
                $('#formError').text('비밀번호가 서로 다릅니다.');
                return;
            }
            var data = {
                email: $('#email').val(),
                password: $('#password').val(),
                nickname: $('#nickname').val()
            };
            Api.signup(data)
                .done(function () {
                    alert('회원가입이 완료되었습니다. 로그인해주세요.');
                    location.href = '/login';
                })
                .fail(function (xhr) { $('#formError').text(errorMessage(xhr)); });
        });
    }

    // ===== 내 냉장고 =====

    var ingredients = [];
    var selectedLocation = '';

    function initFridge() {
        initHeader();
        loadIngredients();

        $(document).on('click', '#storageTabs .tabs__item', function () {
            $('#storageTabs .tabs__item').removeClass('is-active');
            $(this).addClass('is-active');
            selectedLocation = $(this).data('location');
            renderIngredients();
        });

        $(document).on('click', '.js-consume', function () {
            var id = $(this).data('id');
            Api.consumeIngredient(id).done(loadIngredients).fail(showAlert);
        });

        $(document).on('click', '.js-delete', function () {
            var id = $(this).data('id');
            if (!confirm('이 재료를 삭제할까요?')) {
                return;
            }
            Api.deleteIngredient(id).done(loadIngredients).fail(showAlert);
        });
    }

    function showAlert(xhr) {
        alert(errorMessage(xhr));
    }

    function loadIngredients() {
        Api.getIngredients().done(function (res) {
            ingredients = res.data;
            renderIngredients();
        });
    }

    function renderIngredients() {
        var filtered = ingredients.filter(function (item) {
            return !selectedLocation || item.storageLocation === selectedLocation;
        });
        $('#ingredientList').html(filtered.map(ingredientItemHtml).join(''));
        $('#emptyMessage').prop('hidden', filtered.length > 0);
    }

    function ingredientItemHtml(item) {
        var quantity = item.quantity ? ' · ' + escapeHtml(item.quantity) : '';
        return '' +
            '<li class="ingredient-item card">' +
            '  <div class="ingredient-item__main">' +
            '    <span class="badge ' + BADGE_CLASS[item.expiryStatus] + '">' + escapeHtml(item.dDayLabel) + '</span>' +
            '    <div class="ingredient-item__info">' +
            '      <a class="ingredient-item__name" href="/ingredients/' + item.id + '/edit">' + escapeHtml(item.name) + '</a>' +
            '      <p class="ingredient-item__meta">' + escapeHtml(item.storageLabel) + quantity +
            '        · ' + escapeHtml(item.expiryDate) + '까지</p>' +
            '    </div>' +
            '  </div>' +
            '  <div class="ingredient-item__actions">' +
            '    <button type="button" class="btn btn--small btn--primary js-consume" data-id="' + item.id + '">소비완료</button>' +
            '    <button type="button" class="btn btn--small btn--ghost js-delete" data-id="' + item.id + '">삭제</button>' +
            '  </div>' +
            '</li>';
    }

    // ===== 재료 추가/수정 =====

    function initIngredientForm() {
        initHeader();
        var id = $('#ingredientForm').data('id');
        if (id) {
            Api.getIngredient(id).done(function (res) { fillIngredientForm(res.data); });
        }

        $(document).on('submit', '#ingredientForm', function (e) {
            e.preventDefault();
            var data = {
                name: $('#name').val(),
                quantity: $('#quantity').val(),
                storageLocation: $('input[name="storageLocation"]:checked').val(),
                expiryDate: $('#expiryDate').val() || null
            };
            var call = id ? Api.updateIngredient(id, data) : Api.createIngredient(data);
            call.done(function () { location.href = '/fridge'; })
                .fail(function (xhr) { $('#formError').text(errorMessage(xhr)); });
        });
    }

    function fillIngredientForm(item) {
        $('#name').val(item.name);
        $('#quantity').val(item.quantity);
        $('input[name="storageLocation"][value="' + item.storageLocation + '"]').prop('checked', true);
        $('#expiryDate').val(item.expiryDate);
    }

    // ===== 레시피 추천 =====

    function initRecipes() {
        initHeader();
        $(document).on('click', '#recommendButton', function () {
            var $button = $(this).prop('disabled', true);
            var refresh = $button.attr('data-refresh') === 'true';
            $('#loading').prop('hidden', false);
            $('#recipeError').text('');
            $('#reusedNotice').prop('hidden', true);
            $('#recipeList').empty();

            Api.recommendRecipes(refresh)
                .done(function (res) {
                    renderRecipes(res.data.recipes);
                    showReusedNotice(res.data);
                    // 한 번 받은 뒤에는 같은 재료여도 새로 받도록 refresh=true로 바꾼다.
                    $button.attr('data-refresh', 'true').text('다른 레시피 받기');
                })
                .fail(function (xhr) { $('#recipeError').text(errorMessage(xhr)); })
                .always(function () {
                    $('#loading').prop('hidden', true);
                    $button.prop('disabled', false);
                });
        });
    }

    function showReusedNotice(detail) {
        if (!detail.reused) {
            return;
        }
        $('#reusedNotice')
            .text(formatDateTime(detail.createdAt) + '에 같은 재료로 받았던 추천이에요. 다른 메뉴가 필요하면 "다른 레시피 받기"를 눌러주세요.')
            .prop('hidden', false);
    }

    // "2026-12-06T08:10:00" -> "12월 6일 08:10"
    function formatDateTime(value) {
        var date = new Date(value);
        var hh = ('0' + date.getHours()).slice(-2);
        var mm = ('0' + date.getMinutes()).slice(-2);
        return (date.getMonth() + 1) + '월 ' + date.getDate() + '일 ' + hh + ':' + mm;
    }

    function renderRecipes(recipes) {
        $('#recipeList').html(recipes.map(recipeItemHtml).join(''));
    }

    function recipeItemHtml(recipe) {
        var ingredientsHtml = recipe.ingredients.map(function (name) {
            return '<li>' + escapeHtml(name) + '</li>';
        }).join('');
        var stepsHtml = recipe.steps.map(function (step) {
            return '<li>' + escapeHtml(step) + '</li>';
        }).join('');
        return '' +
            '<li class="recipe card">' +
            '  <div class="recipe__head">' +
            '    <h2 class="recipe__name">' + escapeHtml(recipe.name) + '</h2>' +
            '    <span class="recipe__time">' + escapeHtml(recipe.cookingMinutes) + '분</span>' +
            '    ' + favoriteButtonHtml(recipe) +
            '  </div>' +
            '  <h3 class="recipe__label">재료</h3>' +
            '  <ul class="recipe__ingredients">' + ingredientsHtml + '</ul>' +
            '  <h3 class="recipe__label">만드는 법</h3>' +
            '  <ol class="recipe__steps">' + stepsHtml + '</ol>' +
            '  <button type="button" class="btn btn--ghost btn--small btn--block recipe__shopping js-add-shopping"' +
            '          data-id="' + recipe.id + '">장보기에 담기</button>' +
            '</li>';
    }

    function favoriteButtonHtml(recipe) {
        var activeClass = recipe.favorite ? ' is-active' : '';
        var label = recipe.favorite ? '즐겨찾기 해제' : '즐겨찾기';
        return '<button type="button" class="favorite-button js-favorite' + activeClass + '"' +
            ' data-id="' + recipe.id + '" data-favorite="' + recipe.favorite + '"' +
            ' aria-label="' + label + '">' + (recipe.favorite ? '★' : '☆') + '</button>';
    }

    // 레시피 추천, 지난 추천 상세, 즐겨찾기 화면 공통: 별 버튼으로 즐겨찾기 켜기/끄기
    $(document).on('click', '.js-favorite', function () {
        var $button = $(this);
        var next = $button.attr('data-favorite') !== 'true';
        Api.setRecipeFavorite($button.data('id'), next)
            .done(function () {
                $button.attr('data-favorite', String(next))
                    .toggleClass('is-active', next)
                    .attr('aria-label', next ? '즐겨찾기 해제' : '즐겨찾기')
                    .text(next ? '★' : '☆');
            })
            .fail(showAlert);
    });

    // ===== 레시피 재료 장보기에 담기 (레시피 추천, 지난 추천 상세, 즐겨찾기 화면 공통) =====

    var recipeShopping = { recipeItemId: null, candidates: [] };

    $(document).on('click', '.js-add-shopping', function () {
        var recipeItemId = $(this).data('id');
        var recipeName = $(this).closest('.recipe').find('.recipe__name').text();
        Api.getRecipeShoppingIngredients(recipeItemId)
            .done(function (res) {
                recipeShopping = { recipeItemId: recipeItemId, candidates: res.data };
                openRecipeShoppingSheet(recipeName);
            })
            .fail(showAlert);
    });

    function openRecipeShoppingSheet(recipeName) {
        $('#recipeShoppingTitle').text(recipeName + ' 재료 담기');
        $('#recipeShoppingError').text('');
        $('#candidateList').html(recipeShopping.candidates.map(candidateItemHtml).join(''));
        $('#recipeShoppingSheet')[0].showModal();
    }

    // 냉장고에 있거나 이미 목록에 있는 재료는 처음부터 체크하지 않는다.
    function candidateItemHtml(candidate, index) {
        var tag = '';
        if (candidate.inList) {
            tag = '<span class="candidate__tag">목록에 있음</span>';
        } else if (candidate.inFridge) {
            tag = '<span class="candidate__tag candidate__tag--fridge">냉장고에 있음</span>';
        }
        var checked = candidate.inFridge || candidate.inList ? '' : ' checked';
        var disabled = candidate.inList ? ' disabled' : '';
        return '' +
            '<li>' +
            '  <label class="candidate">' +
            '    <input type="checkbox" class="js-candidate" data-index="' + index + '"' + checked + disabled + '>' +
            '    <span class="candidate__text">' + escapeHtml(candidate.text) + '</span>' + tag +
            '  </label>' +
            '</li>';
    }

    $(document).on('submit', '#recipeShoppingForm', function (e) {
        e.preventDefault();
        var selected = $('#candidateList .js-candidate:checked').map(function () {
            return recipeShopping.candidates[$(this).data('index')].text;
        }).get();
        if (selected.length === 0) {
            $('#recipeShoppingError').text('담을 재료를 골라주세요.');
            return;
        }
        Api.addShoppingFromRecipe({ recipeItemId: recipeShopping.recipeItemId, ingredients: selected })
            .done(function (res) {
                $('#recipeShoppingSheet')[0].close();
                alert(res.message);
            })
            .fail(function (xhr) { $('#recipeShoppingError').text(errorMessage(xhr)); });
    });

    // ===== 장보기 목록 =====

    var shoppingItems = [];

    function initShopping() {
        initHeader();
        loadShoppingItems();

        $(document).on('submit', '#shoppingForm', function (e) {
            e.preventDefault();
            var data = { name: $('#shoppingName').val(), quantity: $('#shoppingQuantity').val() };
            Api.createShoppingItem(data)
                .done(function () {
                    $('#shoppingName').val('').trigger('focus');
                    $('#shoppingQuantity').val('');
                    $('#shoppingError').text('');
                    loadShoppingItems();
                })
                .fail(function (xhr) { $('#shoppingError').text(errorMessage(xhr)); });
        });

        $(document).on('change', '.js-check-shopping', function () {
            Api.checkShoppingItem($(this).data('id'), this.checked).done(loadShoppingItems).fail(showAlert);
        });

        $(document).on('click', '.js-delete-shopping', function () {
            Api.deleteShoppingItem($(this).data('id')).done(loadShoppingItems).fail(showAlert);
        });

        $(document).on('click', '#clearCheckedButton', function () {
            if (!confirm('체크한 항목을 목록에서 지울까요? (냉장고에는 넣지 않아요)')) {
                return;
            }
            Api.deleteCheckedShoppingItems().done(loadShoppingItems).fail(showAlert);
        });

        $(document).on('click', '#openMoveButton', openMoveSheet);
        $(document).on('submit', '#moveForm', submitMoveForm);
    }

    function loadShoppingItems() {
        Api.getShoppingItems().done(function (res) {
            shoppingItems = res.data;
            renderShoppingItems();
        });
    }

    function checkedShoppingItems() {
        return shoppingItems.filter(function (item) { return item.checked; });
    }

    function renderShoppingItems() {
        var checkedCount = checkedShoppingItems().length;
        $('#shoppingList').html(shoppingItems.map(shoppingItemHtml).join(''));
        $('#emptyMessage').prop('hidden', shoppingItems.length > 0);
        $('#checkedCount').text(checkedCount);
        $('#shoppingActions').prop('hidden', checkedCount === 0);
    }

    function shoppingItemHtml(item) {
        var meta = [];
        if (item.quantity) {
            meta.push(escapeHtml(item.quantity));
        }
        if (item.recipeName) {
            meta.push('레시피: ' + escapeHtml(item.recipeName));
        }
        var metaHtml = meta.length ? '<span class="shopping-item__meta">' + meta.join(' · ') + '</span>' : '';
        return '' +
            '<li class="shopping-item card' + (item.checked ? ' is-checked' : '') + '">' +
            '  <label class="shopping-item__main">' +
            '    <input type="checkbox" class="js-check-shopping" data-id="' + item.id + '"' +
            (item.checked ? ' checked' : '') + '>' +
            '    <span class="shopping-item__info">' +
            '      <span class="shopping-item__name">' + escapeHtml(item.name) + '</span>' + metaHtml +
            '    </span>' +
            '  </label>' +
            '  <button type="button" class="btn btn--text js-delete-shopping" data-id="' + item.id + '">삭제</button>' +
            '</li>';
    }

    // 사용자 입력값이 들어가므로 HTML 문자열이 아니라 .val()로 채운다.
    function moveItemElement(item) {
        var $storage = $('<select class="form__input js-move-storage" aria-label="보관 위치">')
            .html($('#storageOptions').html());
        return $('<li class="move-item card">').attr('data-id', item.id).append(
            $('<div class="move-item__row">').append(
                $('<input type="text" class="form__input js-move-name" maxlength="50" aria-label="재료 이름">')
                    .val(item.name),
                $('<input type="text" class="form__input move-item__quantity js-move-quantity" maxlength="30"' +
                    ' placeholder="수량" aria-label="수량">').val(item.quantity || '')
            ),
            $('<div class="move-item__row">').append(
                $storage,
                $('<input type="date" class="form__input js-move-expiry" aria-label="유통기한">')
            )
        );
    }

    function openMoveSheet() {
        $('#moveError').text('');
        $('#moveList').empty().append(checkedShoppingItems().map(moveItemElement));
        $('#moveSheet')[0].showModal();
    }

    function submitMoveForm(e) {
        e.preventDefault();
        var items = $('#moveList .move-item').map(function () {
            var $row = $(this);
            return {
                id: $row.data('id'),
                name: $row.find('.js-move-name').val(),
                quantity: $row.find('.js-move-quantity').val(),
                storageLocation: $row.find('.js-move-storage').val(),
                expiryDate: $row.find('.js-move-expiry').val() || null
            };
        }).get();
        Api.moveShoppingToFridge({ items: items })
            .done(function (res) {
                $('#moveSheet')[0].close();
                alert(res.message);
                loadShoppingItems();
            })
            .fail(function (xhr) { $('#moveError').text(errorMessage(xhr)); });
    }

    // ===== 지난 추천 목록 / 즐겨찾기 =====

    function initRecipeHistory() {
        initHeader();
        loadHistory();

        $(document).on('click', '#historyTabs .tabs__item', function () {
            $('#historyTabs .tabs__item').removeClass('is-active');
            $(this).addClass('is-active');
            if ($(this).data('tab') === 'favorites') {
                loadFavorites();
            } else {
                loadHistory();
            }
        });
    }

    function loadHistory() {
        $('#favoriteList').prop('hidden', true);
        Api.getRecipeHistory().done(function (res) {
            $('#historyList').html(res.data.map(historyItemHtml).join('')).prop('hidden', false);
            showEmpty(res.data.length === 0, '아직 받은 추천이 없어요.');
        });
    }

    function loadFavorites() {
        $('#historyList').prop('hidden', true);
        Api.getFavoriteRecipes().done(function (res) {
            $('#favoriteList').html(res.data.map(recipeItemHtml).join('')).prop('hidden', false);
            showEmpty(res.data.length === 0, '즐겨찾기한 레시피가 없어요. 레시피의 ☆를 눌러 저장해보세요.');
        });
    }

    function showEmpty(isEmpty, message) {
        $('#emptyMessage').text(message).prop('hidden', !isEmpty);
    }

    function historyItemHtml(history) {
        var star = history.hasFavorite ? '<span class="history-item__star">★</span>' : '';
        return '' +
            '<li>' +
            '  <a class="history-item card" href="/recipes/history/' + history.id + '">' +
            '    <span class="history-item__date">' + escapeHtml(formatDateTime(history.createdAt)) + star + '</span>' +
            '    <strong class="history-item__names">' + escapeHtml(history.recipeNames.join(' · ')) + '</strong>' +
            '    <span class="history-item__ingredients">' + escapeHtml(history.usedIngredients) + '</span>' +
            '  </a>' +
            '</li>';
    }

    // ===== 지난 추천 상세 =====

    function initRecipeHistoryDetail() {
        initHeader();
        var id = $('#historyDetail').data('id');
        Api.getRecipeHistoryDetail(id)
            .done(function (res) {
                $('#historyMeta').text(formatDateTime(res.data.createdAt) + ' · 사용한 재료: ' + res.data.usedIngredients);
                renderRecipes(res.data.recipes);
            })
            .fail(function (xhr) { $('#historyError').text(errorMessage(xhr)); });

        $(document).on('click', '.js-delete-history', function () {
            if (!confirm('이 추천 기록을 삭제할까요? 즐겨찾기한 레시피도 함께 삭제됩니다.')) {
                return;
            }
            Api.deleteRecipeHistory($(this).data('id'))
                .done(function () { location.href = '/recipes/history'; })
                .fail(showAlert);
        });
    }

    // ===== 화면별 초기화 =====

    var pages = {
        'login': initLogin,
        'signup': initSignup,
        'fridge': initFridge,
        'ingredient-form': initIngredientForm,
        'recipes': initRecipes,
        'recipe-history': initRecipeHistory,
        'recipe-history-detail': initRecipeHistoryDetail,
        'shopping': initShopping
    };
    markActiveTab();
    var init = pages[$('body').data('page')];
    if (init) {
        init();
    }
});
