package com.flight.steps_definitions;
import io.cucumber.java.en.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

public class FlightDateSelectionSteps {

    WebDriver driver;
    WebDriverWait wait;

    @Given("I am on the MakeMyTrip homepage")
    public void i_am_on_the_make_my_trip_homepage() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.makemytrip.com/");
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Close login popup if it appears
        try {
            WebElement closePopup = wait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("span.commonModal__close")));
            closePopup.click();
        } catch (Exception ignored) {}
    }

    @When("I enter {string} as the from city")
    public void i_enter_as_the_from_city(String fromCity) {
        WebElement fromInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("fromCity")));
        fromInput.click();

        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='From']")));
        input.sendKeys(fromCity);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//p[contains(text(),'" + fromCity + "')]"))).click();
    }

    @When("I enter {string} as the to city")
    public void i_enter_as_the_to_city(String toCity) {
        WebElement toInput = wait.until(ExpectedConditions.elementToBeClickable(
                By.id("toCity")));
        toInput.click();

        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//input[@placeholder='To']")));
        input.sendKeys(toCity);

        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//p[contains(text(),'" + toCity + "')]"))).click();
    }

    @When("I select {string} {string} as the departure date")
    public void i_select_as_the_departure_date(String day, String monthYear) {
        // Example input: day = "25", monthYear = "November 2025"

        WebElement departureField = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//label[@for='departure']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", departureField);
        try {
            wait.until(ExpectedConditions.elementToBeClickable(departureField)).click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", departureField);
        }

        // Extract month and year
        String[] parts = monthYear.split(" ");
        String monthName = parts[0];
        String year = parts[1];

        // Navigate calendar until desired month-year is visible
        while (true) {
            WebElement currentMonth = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("(//div[@class='DayPicker-Caption'])[1]/div")));
            if (currentMonth.getText().equalsIgnoreCase(monthYear)) break;

            WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//span[@aria-label='Next Month']")));
            try {
                nextBtn.click();
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", nextBtn);
            }

            wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(
                    By.xpath("(//div[@class='DayPicker-Caption'])[1]/div"), currentMonth.getText())));
        }

        // Map full month to its short form (Nov, Dec, etc.)
        Map<String, String> monthShort = Map.ofEntries(
                Map.entry("January", "Jan"), Map.entry("February", "Feb"), Map.entry("March", "Mar"),
                Map.entry("April", "Apr"), Map.entry("May", "May"), Map.entry("June", "Jun"),
                Map.entry("July", "Jul"), Map.entry("August", "Aug"), Map.entry("September", "Sep"),
                Map.entry("October", "Oct"), Map.entry("November", "Nov"), Map.entry("December", "Dec")
        );

        String monthAbbrev = monthShort.get(monthName);
        if (monthAbbrev == null) throw new RuntimeException("Invalid month: " + monthName);

        // 🧮 Compute the actual day of week (Mon/Tue/etc.)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);
        LocalDate date = LocalDate.parse(day + " " + monthYear, formatter);
        String dayOfWeek = date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        // Convert "Mon." → "Mon"
        dayOfWeek = dayOfWeek.replace(".", "");

        // Build aria-label dynamically
        String ariaLabel = String.format("%s %s %s %s", dayOfWeek, monthAbbrev, day, year);
        String xpath = String.format("//div[@aria-label='%s']", ariaLabel);

        WebElement dateEl = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        try {
            dateEl.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dateEl);
        }

        System.out.println("✅ Selected date: " + ariaLabel);
    }

    @Then("the selected departure date should be displayed")
    public void the_selected_departure_date_should_be_displayed() {
        WebElement selectedDate = driver.findElement(By.xpath("//label[@for='departure']/p[2]"));
        System.out.println("Selected Departure Date: " + selectedDate.getText());
        driver.quit();
    }
}

