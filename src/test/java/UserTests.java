import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.Response;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import steps.UserTestSteps;
import utils.RandomDataGenerator;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class UserTests {
    private UserTestSteps userSteps;
    private User user;
    private String token;

    @BeforeEach
    void setUp() {
        userSteps = new UserTestSteps();
        user = RandomDataGenerator.createRandomUser();
    }

    @AfterEach
    void tearDown() {
        if (token != null) {
            userSteps.deleteUser(token);
        }
    }

    @Test
    @DisplayName("Успешное создание уникального пользователя")
    @Description("Проверка что система позволяет создать пользователя с валидными данными")
    void testCreateUniqueUserSuccessfully() {
        Response response = userSteps.createUser(user);
        userSteps.verifyUserCreatedSuccessfully(response);
        token = response.path("accessToken");
        assertNotNull(token, "Токен не должен быть null");
    }

    @Test
    @DisplayName("Ошибка при создании дубликата пользователя")
    @Description("Проверка что система возвращает ошибку при попытке создать пользователя с уже существующим email")
    void testCreateDuplicateUserFails() {
        Response firstResponse = userSteps.createUser(user);
        token = firstResponse.path("accessToken");
        assertNotNull(token, "Токен должен быть получен при первом создании пользователя");

        Response duplicateResponse = userSteps.createUser(user);
        userSteps.verifyDuplicateUserError(duplicateResponse);
        assertNull(duplicateResponse.path("accessToken"), "Токен не должен возвращаться при ошибке дублирования");
    }

    @Test
    @DisplayName("Ошибка при создании пользователя без email")
    @Description("Проверка валидации обязательного поля email")
    void testCreateUserWithoutEmailFails() {
        User invalidUser = new User(null, user.getPassword(), user.getName());
        Response response = userSteps.createUser(invalidUser);
        userSteps.verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("Ошибка при создании пользователя без пароля")
    @Description("Проверка валидации обязательного поля password")
    void testCreateUserWithoutPasswordFails() {
        User invalidUser = new User(user.getEmail(), null, user.getName());
        Response response = userSteps.createUser(invalidUser);
        userSteps.verifyMissingFieldError(response);
    }

    @Test
    @DisplayName("Ошибка при создании пользователя без имени")
    @Description("Проверка валидации обязательного поля name")
    void testCreateUserWithoutNameFails() {
        User invalidUser = new User(user.getEmail(), user.getPassword(), null);
        Response response = userSteps.createUser(invalidUser);
        userSteps.verifyMissingFieldError(response);
    }
}