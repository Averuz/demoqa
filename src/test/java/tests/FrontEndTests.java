package tests;
import io.qameta.allure.*;
import io.qameta.allure.junit5.AllureJunit5;
import net.bytebuddy.asm.Advice;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Epic("FrontEnd тесты")
@Feature("Форма регистрации")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(AllureJunit5.class)

public class FrontEndTests {
    private WebDriver driver;
    private WebDriverWait wait;
//    private Actions actions;

    @BeforeEach
    @Description("Настройка драйвера и переход на страницу")
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
//        actions = new Actions(driver);
        driver.get("https://demoqa.com/automation-practice-form");
    }

    @Attachment(value = "{0}", type = "text/plain")
    public String saveTextLog(String message) {
        return message;
    }

    @Step("{0}")
    public void logStep(String step) {
    }

    @Test
    @Order(1)
    @Story("Заполнение формы")
    @Description("Проверка заполнения всех полей формы. Позитивные тесты.")
    public void testFormFill() {

        // имя и фамилия

        driver.findElement(By.id("firstName")).sendKeys("Иван");
        driver.findElement(By.id("lastName")).sendKeys("Иванов");

        // email

        Allure.addAttachment("Заполнение имени", "Иван");
        driver.findElement(By.id("userEmail")).sendKeys("ivan@test.com");

        // пол

        driver.findElement(By.xpath("//label[text()='Male']")).click();

        // телефон

        driver.findElement(By.id("userNumber")).sendKeys("1234567890");

        // Выбор даты рождения (просто клик для открытия)

        driver.findElement(By.id("dateOfBirthInput")).click();

        // месяц

        driver.findElement(By.className("react-datepicker__month-select")).sendKeys("January");

        // год

        driver.findElement(By.className("react-datepicker__year-select")).sendKeys("1990");

        // день

        driver.findElement(By.className("react-datepicker__day--015")).click();

        // предмет

        driver.findElement(By.id("subjectsInput")).sendKeys("Maths");
        driver.findElement(By.id("subjectsInput")).sendKeys(Keys.ENTER);

        // хобби
        wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath("//label[text()='Sports']")));
        driver.findElement(By.xpath("//label[text()='Sports']")).click();

        // Загрузка картинки
        driver.findElement(By.xpath("//input[@id='uploadPicture']"))
                .sendKeys(System.getProperty("user.dir") + "/testpicture.png");

        // адрес

        driver.findElement(By.id("currentAddress")).sendKeys("123 Test Street, Test City");

        // штат

        driver.findElement(By.id("state")).click();
        driver.findElement(By.xpath("//div[text()='Uttar Pradesh']")).click();

        // город

        driver.findElement(By.id("city")).click();
        driver.findElement(By.xpath("//div[text()='Agra']")).click();

        // Нажатие кнопки

        driver.findElement(By.id("submit")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));

        assertTrue(driver.findElement(By.id("example-modal-sizes-title-lg")).isDisplayed());
    }



    @Test
    @Order(2)
    @Story("Popup результатов")
    @Description("Проверка отображения popup с результатами")
    public void testResultsPopup() {

        // Заполняем обязательные поля

        driver.findElement(By.id("firstName")).sendKeys("Иван");
        driver.findElement(By.id("lastName")).sendKeys("Иванов");
        driver.findElement(By.xpath("//label[text()='Male']")).click();
        driver.findElement(By.id("userNumber")).sendKeys("1234567890");
        driver.findElement(By.id("submit")).click();

        // Проверяем popup

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));

        WebElement popupTitle = driver.findElement(By.id("example-modal-sizes-title-lg"));
        assertTrue(popupTitle.getText().contains("Thanks for submitting the form"));

        // Проверяем таблицу с результатами

        WebElement resultsTable = driver.findElement(By.xpath("//div[@class='table-responsive']//table"));
        assertTrue(resultsTable.isDisplayed());

        // Проверяем наличие данных в таблице

        List<WebElement> rows = resultsTable.findElements(By.tagName("tr"));
        assertTrue(rows.size() > 0);
    }

    @Test
    @Order(3)
    @Story("Валидация полей")
    @Description("Проверка валидации обязательных полей")
    public void testFieldValidation() {
        System.out.println("=== Тест 1: Проверка пустой формы ===");

        // Попытка отправить пустую форму
        driver.findElement(By.id("submit")).click();
        System.out.println("Нажата кнопка Submit");

        // Проверяем, что popup не появился (проверяем по submit)
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));
            System.out.println("ОШИБКА: Popup появился при пустой форме!");
            fail("Popup появился при пустой форме"); // не уверен, что нужно использовать fail
        } catch (TimeoutException e) {
            System.out.println("Popup не появился (корректное поведение)");
        }
    }

    @Test
    @Order(4)
    @Story("Валидация полей. Проверка ФИО.")
    @Description("Проверка ФИО с цифрами вместо букв")
    public void testNameWithNumbers() {
        System.out.println("=== Тест 2: ФИО с цифрами ===");

        // Заполняем цифрами вместо букв
        driver.findElement(By.id("firstName")).sendKeys("12345");
        driver.findElement(By.id("lastName")).sendKeys("67890");

        // Обязательные поля
        driver.findElement(By.xpath("//label[text()='Male']")).click();
        driver.findElement(By.id("userNumber")).sendKeys("1234567890");

        driver.findElement(By.id("submit")).click();
        System.out.println("Заполнены цифры в ФИО и отправлена форма");

        // Проверяем popup

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));
            System.out.println("Popup появился - форма приняла цифры в ФИО");
            fail("Имя и фамилия должны состоять из букв, а не цифр.");
        } catch (TimeoutException e) {
            System.out.println("Popup не появился - возможно форма не принимает цифры в ФИО");
        }

    }

    @Test
    @Order(5)
    @Story("Валидация полей. Проверка email.")
    @Description("Проверка email с неверным форматом")
    public void testInvalidEmail() {
        System.out.println("=== Тест 3: Неверный формат email ===");

        // Заполняем обязательные поля
        driver.findElement(By.id("firstName")).sendKeys("Иван");
        driver.findElement(By.id("lastName")).sendKeys("Иванов");
        driver.findElement(By.xpath("//label[text()='Male']")).click();
        driver.findElement(By.id("userNumber")).sendKeys("1234567890");

        // Неверные email
        String[] invalidEmails = {
                "testwithoutat.com",      // без @
                "test@nodotcom",          // без точки
                "test@.com",              // без домена перед точкой
                "@test.com",              // без имени пользователя
                "test@test.c",            // слишком короткий домен
                "test@@test.com",         // двойной @
                "test test@test.com",     // пробел в email
                "тест@test.com"         // кириллица

        };

        for (String email : invalidEmails) {
            driver.findElement(By.id("userEmail")).clear();
            driver.findElement(By.id("userEmail")).sendKeys(email);
            driver.findElement(By.id("submit")).click();


            System.out.print("Email: " + email + " - ");

            // Проверяем, появился ли popup
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));
                System.out.println("Popup появился");
                fail("Email должен соответствовать формату.");

            } catch (TimeoutException e) {
                System.out.println("Popup не появился (корректно)");
            }
        }
    }

    @Test
    @Order(6)
    @Story("Валидация полей. Загрузка текстового файла.")
    @Description("Загрузка текстового файла")
    public void testInvalidffile() {
        System.out.println("=== Тест 4: Неверный формат файла для загрузки ===");

        //Заполняем обязательные поля

        driver.findElement(By.id("firstName")).sendKeys("Иван");
        driver.findElement(By.id("lastName")).sendKeys("Иванов");
        driver.findElement(By.xpath("//label[text()='Male']")).click();
        driver.findElement(By.id("userNumber")).sendKeys("1234567890");
        driver.findElement(By.id("submit")).click();


        // Загрузка текстового файла
        driver.findElement(By.xpath("//input[@id='uploadPicture']"))
                .sendKeys(System.getProperty("user.dir") + "/testfile.txt");
        System.out.println("Загрузили текстовый файл");

        // Проверяем popup

        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("example-modal-sizes-title-lg")));
            System.out.println("Popup появился - получилось загрузить текстовый файл.");
            fail("Можно загружать только картинки.");
        } catch (TimeoutException e) {
            System.out.println("Popup не появился - не получилось загрузить текстовый файл.");
        }

    }

    @AfterEach
    @Description("Закрытие браузера")
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}