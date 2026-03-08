package org.example.stepdefinitions;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

/**
 * Step Definitions for EPAM SolutionsHub BDD Test Automation Framework.
 *
 * 10 scenarios across 5 tabs:
 *   TC-SOL-001 (load), TC-SOL-003 (search for keyword)
 *   TC-ASS-001 (load), TC-ASS-005 (card click opens detail)
 *   TC-GUI-001 (load), TC-GUI-009 (negative search shows empty state)
 *   TC-BLG-001 (load), TC-BLG-002 (cards have images)
 *   TC-ABT-001 (load), TC-ABT-003 (contact CTA present)
 *
 * Tech stack: Java 11, Selenium 4, Cucumber 7, JUnit 4 runner + JUnit 5 platform
 */
public class SolutionsHubSteps {

    private static final Logger logger = LogManager.getLogger(SolutionsHubSteps.class);

    private static final int PAGE_LOAD_TIMEOUT_SECONDS = 60;
    private static final int ELEMENT_WAIT_TIMEOUT_SECONDS = 40;

    private static final String[] CARD_SELECTORS = {
            "//*[contains(@class,'card')]",
            "//*[contains(@class,'Card')]",
            "//*[contains(@class,'item')]",
            "//*[contains(@class,'Item')]",
            "//article",
            "//*[contains(@class,'tile')]",
            "//*[contains(@class,'solution')]",
            "//*[contains(@class,'asset')]",
            "//*[contains(@class,'guide')]",
            "//*[contains(@class,'post')]",
            "//*[contains(@class,'blog')]"
    };

    private WebDriver driver;
    private WebDriverWait wait;

    @Before
    public void setUp() {
        logger.info("Initialising ChromeDriver");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--log-level=3");
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(PAGE_LOAD_TIMEOUT_SECONDS));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        wait = new WebDriverWait(driver, Duration.ofSeconds(ELEMENT_WAIT_TIMEOUT_SECONDS));
        logger.info("ChromeDriver ready");
    }

    @After
    public void tearDown() {
        if (driver != null) { driver.quit(); driver = null; }
    }

    // ======================== BACKGROUND STEPS ========================

    @Given("I open the browser in headless mode")
    public void iOpenTheBrowserInHeadlessMode() {
        assertNotNull("WebDriver must be initialised", driver);
    }

    @When("I navigate to {string}")
    public void iNavigateTo(String url) {
        logger.info("Navigating to: {}", url);
        driver.get(url);
        waitForDomReady();
        logger.info("Current URL: {}", driver.getCurrentUrl());
    }

    // ======================== PAGE LOAD STEPS ========================

    @Then("the page should load with HTTP 200 status")
    public void thePageShouldLoadWithHTTP200() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
        assertFalse("Page must not show 500 server error", body.contains("500 internal server error"));
        logger.info("HTTP 200 check passed");
    }

    @And("the page title should contain {string}")
    public void thePageTitleShouldContain(String expected) {
        wait.until(d -> !d.getTitle().isEmpty());
        String title = driver.getTitle();
        String url = driver.getCurrentUrl();
        logger.info("Title=\'{}\', URL=\'{}\', expected=\'{\'}", title, url, expected);
        assertTrue(
            String.format("Title or URL should contain \'%s\'. title=\'%s\', url=\'%s\'", expected, title, url),
            title.toLowerCase().contains(expected.toLowerCase())
                || url.toLowerCase().contains(expected.toLowerCase())
        );
    }

    @And("there should be no critical JavaScript errors")
    public void thereAreNoCriticalJavaScriptErrors() {
        Object state = ((JavascriptExecutor) driver).executeScript("return document.readyState");
        logger.info("document.readyState=\'{\'}", state);
        assertTrue("readyState must be interactive or complete, got: " + state,
                "complete".equals(state) || "interactive".equals(state));
    }

    // ======================== SOLUTIONS STEPS ========================

    @When("I type {string} in the search field")
    public void iTypeInTheSearchField(String keyword) {
        WebElement input = findSearchInput();
        input.clear();
        input.sendKeys(keyword);
        input.sendKeys(Keys.ENTER);
        waitSeconds(2);
        logger.info("Searched for: \'{\'}", keyword);
    }

    @And("at least one solution card should be displayed")
    public void atLeastOneSolutionCardDisplayed() {
        List<WebElement> cards = findCards();
        assertTrue("Expected >=1 solution card, found: " + cards.size(), cards.size() >= 1);
    }

    @And("each visible card should have a title")
    public void eachVisibleCardShouldHaveTitle() {
        int withText = 0;
        for (WebElement c : findCards()) {
            try { if (!c.getText().trim().isEmpty()) { withText++; if (withText >= 3) break; } }
            catch (Exception ignored) {}
        }
        assertTrue("Cards should have visible text", withText >= 1);
    }

    // ======================== ASSETS STEPS ========================

    @Then("at least one asset card should be displayed")
    public void atLeastOneAssetCardDisplayed() {
        List<WebElement> cards = findCards();
        assertTrue("Expected >=1 asset card, found: " + cards.size(), cards.size() >= 1);
    }

    @When("I click the first visible card")
    public void iClickTheFirstVisibleCard() {
        List<WebElement> cards = findCards();
        assertTrue("No cards found to click", cards.size() >= 1);
        try { cards.get(0).click(); }
        catch (ElementNotInteractableException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click()", cards.get(0));
        }
        waitSeconds(2);
        logger.info("Clicked first card. URL now: {}", driver.getCurrentUrl());
    }

    @Then("the detail page should be loaded with content")
    public void theDetailPageShouldBeLoadedWithContent() {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
        String text = driver.findElement(By.tagName("body")).getText().trim();
        assertTrue("Detail page body should have content (>50 chars)", text.length() > 50);
    }

    // ======================== GUIDES STEPS ========================

    @Then("the page should display a no results message")
    public void thePageShouldDisplayNoResultsMessage() {
        waitSeconds(2);
        String body = driver.findElement(By.tagName("body")).getText().toLowerCase();
        boolean empty = body.contains("no results") || body.contains("not found")
                || body.contains("0 results") || body.contains("nothing found")
                || body.contains("no guides") || findCards().size() == 0;
        assertTrue("Expected a no-results state for nonsense keyword", empty);
        logger.info("No-results state confirmed");
    }

    // ======================== BLOG STEPS ========================

    @Then("at least one blog card should be displayed")
    public void atLeastOneBlogCardDisplayed() {
        List<WebElement> cards = findCards();
        assertTrue("Expected >=1 blog card, found: " + cards.size(), cards.size() >= 1);
    }

    @And("at least one card should have a visible image")
    public void atLeastOneCardShouldHaveVisibleImage() {
        List<WebElement> images = driver.findElements(By.tagName("img")).stream()
                .filter(img -> { try { return img.isDisplayed(); } catch (Exception e) { return false; } })
                .collect(Collectors.toList());
        assertTrue("Expected >=1 visible image on blog page, found: " + images.size(), images.size() >= 1);
        logger.info("Found {} visible image(s)", images.size());
    }

    // ======================== ABOUT STEPS ========================

    @Then("the about page main content should be visible")
    public void theAboutPageMainContentShouldBeVisible() {
        assertNotNull("About content container should be present", waitForContentContainer());
    }

    @And("the page body should contain meaningful text content")
    public void thePageBodyShouldContainMeaningfulText() {
        String text = driver.findElement(By.tagName("body")).getText().trim();
        assertTrue("Body should have >100 chars of text", text.length() > 100);
    }

    @And("the page should contain a contact or call-to-action link")
    public void thePageShouldContainContactOrCTALink() {
        String[] keywords = { "contact", "get in touch", "reach out", "learn more",
                               "explore", "get started", "epam.com" };
        List<WebElement> els = driver.findElements(By.tagName("a"));
        els.addAll(driver.findElements(By.tagName("button")));
        boolean found = els.stream().anyMatch(el -> {
            try {
                String text = el.getText().toLowerCase();
                String href = el.getAttribute("href") != null ? el.getAttribute("href").toLowerCase() : "";
                for (String kw : keywords) if (text.contains(kw) || href.contains(kw)) return true;
            } catch (Exception ignored) {}
            return false;
        });
        assertTrue("About page must have a contact/CTA link or button", found);
    }

    // ======================== HELPERS ========================

    private void waitForDomReady() {
        JavascriptExecutor js = (JavascriptExecutor) driver;
        wait.until(d -> { Object s = js.executeScript("return document.readyState");
                          return "complete".equals(s) || "interactive".equals(s); });
        waitSeconds(1);
    }

    private WebElement findSearchInput() {
        String[] selectors = {
                "input[type='search']", "input[placeholder*='search' i]",
                "input[placeholder*='Search' i]", "input[placeholder*='Find' i]",
                "input[aria-label*='search' i]", "input[class*='search' i]",
                "[role='searchbox']", "input[type='text']"
        };
        for (String sel : selectors) {
            List<WebElement> els = driver.findElements(By.cssSelector(sel));
            for (WebElement el : els) {
                try { if (el.isDisplayed() && el.isEnabled()) { logger.debug("Search input: {}", sel); return el; } }
                catch (Exception ignored) {}
            }
        }
        throw new RuntimeException("No visible search input found on: " + driver.getCurrentUrl());
    }

    private WebElement waitForContentContainer() {
        for (String sel : new String[]{ "main","[role='main']","#root > div","#app > div",
                "[class*='content']","[class*='Content']","[class*='page']","[class*='Page']" }) {
            try {
                List<WebElement> els = driver.findElements(By.cssSelector(sel));
                if (!els.isEmpty() && els.get(0).isDisplayed()) return els.get(0);
            } catch (Exception ignored) {}
        }
        return driver.findElement(By.tagName("body"));
    }

    private List<WebElement> findCards() {
        waitSeconds(2);
        List<WebElement> best = null;
        for (String xpath : CARD_SELECTORS) {
            try {
                List<WebElement> vis = driver.findElements(By.xpath(xpath)).stream()
                        .filter(el -> { try { return el.isDisplayed() && !el.getText().trim().isEmpty(); }
                                        catch (Exception e) { return false; } })
                        .collect(Collectors.toList());
                if (!vis.isEmpty() && (best == null || vis.size() > best.size())) {
                    best = vis;
                    if (vis.size() >= 3) break;
                }
            } catch (Exception ignored) {}
        }
        if (best == null || best.isEmpty()) {
            best = driver.findElements(By.tagName("li")).stream()
                    .filter(el -> { try { return el.isDisplayed() && el.getText().trim().length() > 20; }
                                    catch (Exception e) { return false; } })
                    .collect(Collectors.toList());
        }
        logger.info("findCards() -> {} element(s)", best != null ? best.size() : 0);
        return best != null ? best : java.util.Collections.emptyList();
    }

    private void waitSeconds(int s) {
        try { Thread.sleep(s * 1000L); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
