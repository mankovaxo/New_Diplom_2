import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.Response;
import models.Order;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import steps.OrderTestSteps;
import steps.UserTestSteps;
import utils.RandomDataGenerator;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class OrderTests {
    private final OrderTestSteps orderSteps = new OrderTestSteps();
    private final UserTestSteps userSteps = new UserTestSteps();
    private String token;

    private final List<String> validIngredients = Arrays.asList(
            "61c0c5a71d1f82001bdaaa6d",
            "61c0c5a71d1f82001bdaaa6f"
    );

    private final List<String> invalidIngredients = Collections.singletonList("invalidIngredient");

    @AfterEach
    void tearDown() {
        if (token != null) {
            userSteps.deleteUser(token);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверка создания заказа авторизованным пользователем")
    void testCreateOrderWithAuth() {
        User user = RandomDataGenerator.createRandomUser();
        Response createResponse = userSteps.createUser(user);
        token = createResponse.path("accessToken");
        assertNotNull(token, "Токен не должен быть null");

        Order order = new Order(validIngredients);
        Response orderResponse = orderSteps.createOrder(order, token);
        orderSteps.verifyOrderCreatedSuccessfully(orderResponse);
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка создания заказа без авторизации")
    void testCreateOrderWithoutAuth() {
        Order order = new Order(validIngredients);
        Response orderResponse = orderSteps.createOrder(order, null);
        orderSteps.verifyOrderCreatedSuccessfully(orderResponse);
    }

    @Test
    @DisplayName("Создание заказа с ингредиентами")
    @Description("Проверка создания заказа с валидными ингредиентами")
    void testCreateOrderWithIngredients() {
        Order order = new Order(validIngredients);
        Response orderResponse = orderSteps.createOrder(order, null);
        orderSteps.verifyOrderCreatedSuccessfully(orderResponse);
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без ингредиентов")
    void testCreateOrderWithoutIngredients() {
        Order order = new Order(Collections.emptyList());
        Response orderResponse = orderSteps.createOrder(order, null);
        orderSteps.verifyEmptyIngredientsError(orderResponse);
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    @Description("Проверка ошибки при создании заказа с невалидными ингредиентами")
    void testCreateOrderWithInvalidIngredients() {
        Order order = new Order(invalidIngredients);
        Response orderResponse = orderSteps.createOrder(order, null);
        orderSteps.verifyInvalidIngredientsError(orderResponse);
    }
}