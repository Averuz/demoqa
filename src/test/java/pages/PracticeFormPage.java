package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.Select;

public class PracticeFormPage extends BasePage {

    public PracticeFormPage(WebDriver driver) {
        super(driver);
    }

    // Локаторы элементов формы
    @FindBy(id = "firstName")
    private WebElement firstNameInput;

    @FindBy(id = "lastName")
    private WebElement lastNameInput;

    @FindBy(id = "userEmail")
    private WebElement userEmailInput;

    @FindBy(xpath = "//label[text()='Male']")
    private WebElement genderMaleLabel;

    @FindBy(id = "userNumber")
    private WebElement userNumberInput;

    @FindBy(id = "dateOfBirthInput")
    private WebElement dateOfBirthInput;

    @FindBy(className = "react-datepicker__month-select")
    private WebElement monthSelect;

    @FindBy(className = "react-datepicker__year-select")
    private WebElement yearSelect;

    @FindBy(className = "react-datepicker__day--015")
    private WebElement day15;

    @FindBy(id = "subjectsInput")
    private WebElement subjectsInput;

    @FindBy(xpath = "//label[text()='Sports']")
    private WebElement hobbySportsLabel;

    @FindBy(id = "uploadPicture")
    private WebElement uploadPictureInput;

    @FindBy(id = "currentAddress")
    private WebElement currentAddressInput;

    @FindBy(id = "state")
    private WebElement stateDropdown;

    @FindBy(xpath = "//div[text()='Uttar Pradesh']")
    private WebElement stateOption;

    @FindBy(id = "city")
    private WebElement cityDropdown;

    @FindBy(xpath = "//div[text()='Agra']")
    private WebElement cityOption;

    @FindBy(id = "submit")
    private WebElement submitButton;

    // Методы для взаимодействия

    public void fillFirstName(String firstName) {
        type(firstNameInput, firstName);
    }

    public void fillLastName(String lastName) {
        type(lastNameInput, lastName);
    }

    public void fillEmail(String email) {
        type(userEmailInput, email);
    }

    public void selectMaleGender() {
        click(genderMaleLabel);
    }

    public void fillMobile(String mobile) {
        type(userNumberInput, mobile);
    }

    public void setDateOfBirth(String month, String year, String day) {
        click(dateOfBirthInput);
        new Select(monthSelect).selectByVisibleText(month);
        new Select(yearSelect).selectByVisibleText(year);
        // клик по дню; здесь используется конкретный день 15, можно параметризовать
        click(day15);
    }

    public void addSubject(String subject) {
        type(subjectsInput, subject);
        subjectsInput.sendKeys(Keys.ENTER);
    }

    public void selectHobbySports() {
        click(hobbySportsLabel);
    }

    public void uploadPicture(String filePath) {
        uploadPictureInput.sendKeys(filePath);
    }

    public void fillCurrentAddress(String address) {
        type(currentAddressInput, address);
    }

    public void selectState() {
        click(stateDropdown);
        click(stateOption);
    }

    public void selectCity() {
        click(cityDropdown);
        click(cityOption);
    }

    public void submit() {
        click(submitButton);
    }

    // Проверка появления модального окна (негативные тесты)
    public boolean isModalPresent() {
        return isElementDisplayedAfterWait(By.id("example-modal-sizes-title-lg"), 5);
    }

    // Получение объекта модального окна
    public ResultsModal getResultsModal() {
        return new ResultsModal(driver);
    }
}