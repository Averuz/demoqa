package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import java.util.List;

public class ResultsModal extends BasePage {

    public ResultsModal(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this); // исправлено!
    }

    @FindBy(id = "example-modal-sizes-title-lg")
    private WebElement modalTitle;

    @FindBy(xpath = "//div[@class='table-responsive']//table")
    private WebElement resultsTable;

    public boolean isDisplayed() {
        return isElementDisplayedAfterWait(By.id("example-modal-sizes-title-lg"), 5);
    }

    public String getTitleText() {
        return modalTitle.getText();
    }

    public List<WebElement> getTableRows() {
        return resultsTable.findElements(By.tagName("tr"));
    }

    public int getRowCount() {
        return getTableRows().size();
    }
}