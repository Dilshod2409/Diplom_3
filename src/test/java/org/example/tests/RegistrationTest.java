package org.example.tests;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.junit4.DisplayName;
import org.example.LoginPage;
import org.example.MainPage;
import org.example.RegisterPage;
import org.example.api.StellarBurgersApiClient;
import org.example.base.BaseTest;
import org.example.utils.UserFixture;
import org.example.utils.UserGenerator;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

@Epic("Stellar Burgers")
@Feature("Регистрация")
public class RegistrationTest extends BaseTest {

    private String registeredEmail;
    private String registeredPassword;

    @After
    public void deleteRegisteredUser() {
        if (registeredEmail != null && registeredPassword != null) {
            StellarBurgersApiClient apiClient = new StellarBurgersApiClient();
            UserFixture.deleteByCredentials(apiClient, registeredEmail, registeredPassword);
        }
    }

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    @Description("После регистрации пользователь может войти с теми же данными")
    public void successRegistrationTest() {
        String name = UserGenerator.randomName();
        String email = UserGenerator.randomEmail();
        String password = "password123";

        MainPage mainPage = new MainPage(driver);
        LoginPage loginPage = mainPage.clickLoginButton();
        RegisterPage registerPage = loginPage.clickRegisterLink();

        registeredEmail = email;
        registeredPassword = password;
        registerPage.register(name, email, password);

        driver.get(config.getProperty("base.url"));
        MainPage freshMain = new MainPage(driver);
        LoginPage freshLogin = freshMain.clickLoginButton();
        MainPage afterLogin = freshLogin.login(email, password);

        Assert.assertTrue("После успешного входа пользователь должен быть авторизован",
                afterLogin.isUserAuthorized());
    }

    @Test
    @DisplayName("Ошибка при вводе пароля короче 6 символов")
    @Description("При вводе пароля из 5 символов отображается сообщение об ошибке")
    public void shortPasswordErrorTest() {
        String name = UserGenerator.randomName();
        String email = UserGenerator.randomEmail();
        String shortPassword = "12345";

        MainPage mainPage = new MainPage(driver);
        LoginPage loginPage = mainPage.clickLoginButton();
        RegisterPage registerPage = loginPage.clickRegisterLink();

        registerPage.setName(name);
        registerPage.setEmail(email);
        registerPage.setPassword(shortPassword);
        registerPage.blurPasswordField();

        Assert.assertTrue("Должна отображаться ошибка о некорректном пароле",
                registerPage.isPasswordErrorDisplayed());

        String errorText = registerPage.getPasswordErrorText();
        Assert.assertTrue(
                "Ожидалось сообщение о некорректном пароле, получено: " + errorText,
                errorText.toLowerCase().contains("пароль")
        );
    }
}