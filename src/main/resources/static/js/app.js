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
            $('#loading').prop('hidden', false);
            $('#recipeError').text('');
            $('#recipeList').empty();

            Api.recommendRecipes()
                .done(function (res) {
                    renderRecipes(res.data.recipes);
                    $button.text('다른 레시피 추천받기');
                })
                .fail(function (xhr) { $('#recipeError').text(errorMessage(xhr)); })
                .always(function () {
                    $('#loading').prop('hidden', true);
                    $button.prop('disabled', false);
                });
        });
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
            '  </div>' +
            '  <h3 class="recipe__label">재료</h3>' +
            '  <ul class="recipe__ingredients">' + ingredientsHtml + '</ul>' +
            '  <h3 class="recipe__label">만드는 법</h3>' +
            '  <ol class="recipe__steps">' + stepsHtml + '</ol>' +
            '</li>';
    }

    // ===== 화면별 초기화 =====

    var pages = {
        'login': initLogin,
        'signup': initSignup,
        'fridge': initFridge,
        'ingredient-form': initIngredientForm,
        'recipes': initRecipes
    };
    var init = pages[$('body').data('page')];
    if (init) {
        init();
    }
});
