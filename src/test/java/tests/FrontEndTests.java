package tests;

import dto.StudentFormData;
import io.qameta.allure.*;
import io.qameta.allure.junit5.AllureJunit5;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import pages.PracticeFormPage;
import pages.ResultsModal;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@Epic("FrontEnd тесты")
@Feature("Форма регистрации")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(AllureJunit5.class)
public class FrontEndTests {

    private WebDriver driver;
    private PracticeFormPage practiceFormPage;

    @BeforeEach
    @Description("Настройка драйвера и переход на страницу")
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("https://demoqa.com/automation-practice-form");
        practiceFormPage = new PracticeFormPage(driver);

        if (practiceFormPage.isModalPresent()) {
            driver.navigate().refresh();
            practiceFormPage = new PracticeFormPage(driver);
        }
    }

    @Test
    @Order(1)
    @Story("Заполнение формы")
    @Description("Проверка заполнения всех полей формы.")
    public void testFormFill() {
        // Создаём объект DTO с тестовыми данными
        StudentFormData student = new StudentFormData();
        student.setFirstName("Иван");
        student.setLastName("Иванов");
        student.setEmail("ivan@test.com");
        student.setGender("Male");
        student.setMobile("1234567890");
        student.setBirthMonth("January");
        student.setBirthYear("1990");
        student.setBirthDay("15");
        student.setSubject("Maths");
        student.setHobby("Sports");
        student.setPicturePath(System.getProperty("user.dir") + "/testpicture.png");
        student.setCurrentAddress("123 Test Street, Test City");
        student.setState("Uttar Pradesh");
        student.setCity("Agra");

        // Заполняем форму данными из DTO
        practiceFormPage.fillFirstName(student.getFirstName());
        practiceFormPage.fillLastName(student.getLastName());
        practiceFormPage.fillEmail(student.getEmail());
        practiceFormPage.selectMaleGender();
        practiceFormPage.fillMobile(student.getMobile());
        practiceFormPage.setDateOfBirth(student.getBirthMonth(), student.getBirthYear(), student.getBirthDay());
        practiceFormPage.addSubject(student.getSubject());
        practiceFormPage.selectHobbySports();
        practiceFormPage.uploadPicture(student.getPicturePath());
        practiceFormPage.fillCurrentAddress(student.getCurrentAddress());
        practiceFormPage.selectState();
        practiceFormPage.selectCity();
        practiceFormPage.submit();

        ResultsModal modal = practiceFormPage.getResultsModal();
        assertTrue(modal.isDisplayed(), "Модальное окно не появилось");

    }

    @Test
    @Order(2)
    @Story("Popup результатов")
    @Description("Проверка отображения popup с результатами")
    public void testResultsPopup() {
        StudentFormData student = new StudentFormData();
        student.setFirstName("Иван");
        student.setLastName("Иванов");
        student.setGender("Male");
        student.setMobile("1234567890");

        practiceFormPage.fillFirstName(student.getFirstName());
        practiceFormPage.fillLastName(student.getLastName());
        practiceFormPage.selectMaleGender();
        practiceFormPage.fillMobile(student.getMobile());
        practiceFormPage.submit();

        ResultsModal modal = practiceFormPage.getResultsModal();
        assertAll("Проверка модального окна с результатами",
                () -> assertTrue(modal.isDisplayed(), "Модальное окно не появилось"),
                () -> assertTrue(modal.getTitleText().contains("Thanks for submitting the form"),
                        "Заголовок модального окна не содержит ожидаемый текст"),
                () -> assertTrue(modal.getRowCount() > 0, "Таблица результатов пуста")
        );
    }

    @Test
    @Order(3)
    @Story("Валидация полей")
    @Description("Проверка валидации обязательных полей")
    public void testFieldValidation() {
        practiceFormPage.submit();
        assertFalse(practiceFormPage.isModalPresent(),
                "Модальное окно появилось при пустой форме");
    }

    @Test
    @Order(4)
    @Story("Валидация полей. Проверка ФИО.")
    @Description("Проверка ФИО с цифрами вместо букв")
    public void testNameWithNumbers() {
        StudentFormData student = new StudentFormData();
        student.setFirstName("12345");
        student.setLastName("67890");
        student.setGender("Male");
        student.setMobile("1234567890");

        practiceFormPage.fillFirstName(student.getFirstName());
        practiceFormPage.fillLastName(student.getLastName());
        practiceFormPage.selectMaleGender();
        practiceFormPage.fillMobile(student.getMobile());
        practiceFormPage.submit();

        assertFalse(practiceFormPage.isModalPresent(),
                "Модальное окно появилось, хотя ФИО содержат цифры");
    }

    @Test
    @Order(5)
    @Story("Валидация полей. Проверка email.")
    @Description("Проверка email с неверным форматом")
    public void testInvalidEmail() {
        String[] invalidEmails = {
                "testwithoutat.com",
                "test@nodotcom",
                "test@.com",
                "@test.com",
                "test@test.c",
                "test@@test.com",
                "test test@test.com",
                "тест@test.com"
        };

        for (String email : invalidEmails) {
            StudentFormData student = new StudentFormData();
            student.setFirstName("Иван");
            student.setLastName("Иванов");
            student.setGender("Male");
            student.setMobile("1234567890");
            student.setEmail(email);

            practiceFormPage.fillFirstName(student.getFirstName());
            practiceFormPage.fillLastName(student.getLastName());
            practiceFormPage.selectMaleGender();
            practiceFormPage.fillMobile(student.getMobile());
            practiceFormPage.fillEmail(student.getEmail());
            practiceFormPage.submit();

            assertFalse(practiceFormPage.isModalPresent(),
                    "Модальное окно появилось для невалидного email: " + email);
        }
    }

    @Test
    @Order(6)
    @Story("Валидация полей. Загрузка текстового файла.")
    @Description("Загрузка текстового файла вместо картинки")
    public void testInvalidFileUpload() {
        StudentFormData student = new StudentFormData();
        student.setFirstName("Иван");
        student.setLastName("Иванов");
        student.setGender("Male");
        student.setMobile("1234567890");
        student.setPicturePath(System.getProperty("user.dir") + "/testfile.txt");

        practiceFormPage.fillFirstName(student.getFirstName());
        practiceFormPage.fillLastName(student.getLastName());
        practiceFormPage.selectMaleGender();
        practiceFormPage.fillMobile(student.getMobile());
        practiceFormPage.uploadPicture(student.getPicturePath());
        practiceFormPage.submit();

        assertFalse(practiceFormPage.isModalPresent(),
                "Модальное окно появилось после загрузки текстового файла");
    }

    @AfterEach
    @Description("Закрытие браузера")
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}