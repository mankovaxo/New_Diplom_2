import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import io.restassured.response.Response;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import steps.AuthTestSteps;
import steps.UserTestSteps;
import utils.RandomDataGenerator;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AuthTests {
    private AuthTestSteps authSteps;
    private UserTestSteps userSteps;
    private User user;
    private String token;

    @BeforeEach
    void setUp() {
        authSteps = new AuthTestSteps();
        userSteps = new UserTestSteps();
        user = RandomDataGenerator.createRandomUser();
        Response response = userSteps.createUser(user);
        token = response.path("accessToken");
    }

    @AfterEach
    void tearDown() {
        if (token != null) {
            userSteps.deleteUser(token);
        }
    }

    @Test
    @DisplayName("Вход под существующим пользователем")
    @Description("Проверка успешной авторизации с валидными данными")
    void testLoginWithValidCredentials() {
        Response response = authSteps.loginUser(user);
        authSteps.verifySuccessfulLogin(response);
    }

    @Test
    @DisplayName("Вход с неверными логином и паролем")
    @Description("Проверка ошибки при авторизации с неверными данными")
    void testLoginWithInvalidCredentials() {
        User invalidUser = new User("invalid@gmail.com", "wrongpassword", null);
        Response response = authSteps.loginUser(invalidUser);
        authSteps.verifyLoginWithInvalidCredentials(response);
    }
}