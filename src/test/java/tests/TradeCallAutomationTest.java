package tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.ExcelReader;

import java.time.Duration;
import java.util.List;

public class TradeCallAutomationTest {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        System.setProperty("webdriver.chrome.driver", "/Users/rajathhb/Downloads/chromedriver-mac-arm64/chromedriver");
        ChromeOptions options = new ChromeOptions();
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
        driver.manage().window().maximize();
    }

    @Test
    public void createTradeCalls() throws InterruptedException {
        List<ExcelReader.TradeData> tradeDataList = ExcelReader.getTradeData("src/test/resources/scrips.xlsx");

        driver.get("https://uat-advisor.pickright.co.in/login");
        Thread.sleep(2000);
        driver.findElement(By.xpath("//input[@class='bg-white border-none mobile-number ng-pristine ng-valid ng-touched']")).sendKeys("7676767676");
        driver.findElement(By.cssSelector("form[class='flex-row full column row-gap-16 content-between pb-8 ng-dirty ng-touched ng-valid'] button[type='submit']")).click();
        driver.findElement(By.cssSelector("[name='password']")).sendKeys("123456");
        driver.findElement(By.xpath("//button[@type='button'][normalize-space()='Login']")).click();
        driver.findElement(By.xpath("//li[@class='tw-flex'][2]")).click();

        for (ExcelReader.TradeData tradeData : tradeDataList) {
            String scripName = tradeData.scripName;
            String target = tradeData.target;
            String stopLoss = tradeData.stopLoss;

            driver.findElement(By.cssSelector("button[class='tw-btn tw-btn-primary fill tw-btn-small ng-star-inserted']")).click();
            Thread.sleep(2000);
            driver.findElement(By.xpath("//input[@placeholder='search...']")).sendKeys(scripName);
            Thread.sleep(2000);
            List<WebElement> Scrips = driver.findElements(By.xpath("//span[@class='mat-option-text']"));

            for (WebElement scrip : Scrips) {
                if (scrip.getText().trim().toLowerCase().contains(scripName.toLowerCase())) {
                    wait.until(ExpectedConditions.elementToBeClickable(scrip));
                    scrip.click();
                    break;
                }
            }

            driver.findElement(By.xpath("//button[normalize-space()='Buy']")).click();
            driver.findElement(By.xpath("//input[@id='lmt']")).click();
            driver.findElement(By.xpath("//input[@placeholder='Limit order']")).sendKeys("109"); // Static value, you can make this dynamic if needed
            driver.findElement(By.xpath("//input[@formcontrolname='targetOne']")).sendKeys(target);
            driver.findElement(By.xpath("//input[@formcontrolname='stopLoss']")).sendKeys(stopLoss);
            driver.findElement(By.xpath("//button[normalize-space()='Manual']")).click();
            driver.findElement(By.xpath("//button[normalize-space()='Low']")).click();
            driver.findElement(By.xpath("//button[normalize-space()='1 Week']")).click();
            driver.findElement(By.xpath("//input[@id='Select All']")).click();
            driver.findElement(By.xpath("//textarea[@class='form-control ng-untouched ng-pristine ng-valid']")).sendKeys("QA - " + scripName);
            driver.findElement(By.xpath("//button[normalize-space()='Create Call']")).click();
            Thread.sleep(3000);
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
