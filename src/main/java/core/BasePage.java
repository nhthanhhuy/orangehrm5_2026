package core;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import pageUIs.BasePageUI;

import java.time.Duration;
import java.util.List;

/**
 * BasePage — the foundation class for all Page Objects in the framework.
 *
 * Every Page Object extends this class to reuse the common Selenium helper methods.
 * Do not put test logic here — this class only contains wrapper methods around Selenium WebDriver.
 *
 * File structure (top to bottom):
 *   1. BROWSER          — Browser navigation
 *   2. LOCATOR          — Private helpers that parse locator strings and find elements (not called directly from Page Objects)
 *   3. ELEMENT — GET    — Retrieve element information (text, attribute, size, color...)
 *   4. ELEMENT — STATE  — Check element state (displayed, selected, enabled)
 *   5. ELEMENT — ACTION — Interact with elements (click, type, checkbox, dropdown...)
 *   6. ACTIONS API      — Advanced interactions using the Actions class (hover, drag & drop, keyboard...)
 *   7. JAVASCRIPT       — JavaScript execution helpers (click, scroll, DOM manipulation...)
 *   8. FRAME & WINDOW   — Iframe handling and context switching
 *   9. WAIT             — Explicit waits and hard sleep
 *  10. BASE PAGE        — Shared helpers common to all pages (e.g. waiting for the loading icon)
 */
public class BasePage {

    private WebDriver driver;
    private WebDriverWait wait;

    /**
     * Creates a BasePage with the given driver and initializes the explicit wait
     * using {@code GlobalConstants.LONG_TIMEOUT} (in seconds).
     *
     * @param driver the WebDriver instance shared with the Page Object
     */
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(GlobalConstants.LONG_TIMEOUT));
    }



    // =============================================================================
    // 1. BROWSER
    // Basic browser navigation methods.
    // =============================================================================

    /**
     * Opens a URL in the browser.
     * Use it in @BeforeClass or whenever you need to navigate to a new page.
     *
     * @param url the URL to open
     */
    protected void openUrl(String url) {
        driver.get(url);
    }

    /**
     * Gets the current URL from the address bar.
     * Use it to verify the page after login or a redirect.
     *
     * @return the current page URL
     */
    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Navigates back to the previous page (same as the browser's Back button).
     */
    protected void navigateBack() {
        driver.navigate().back();
    }


    // =============================================================================
    // 2. LOCATOR  (private — used internally within BasePage only)
    // Helper methods that parse a locator string into a By object.
    //
    // Locator naming convention in Page Objects:
    //   private String loginButton = "xpath=//button[@type='submit']";
    //   private String menuItem    = "xpath=//li[text()='%s']";   // dynamic locator using %s
    // =============================================================================

    /**
     * Builds a dynamic locator by replacing %s placeholders in an XPath/CSS string.
     *
     * Example:
     *   locator = "xpath=//li[text()='%s']"
     *   values  = "Admin"
     *   → "xpath=//li[text()='Admin']"
     *
     * @param locator the locator string containing %s placeholders
     * @param values  the values that replace the placeholders, in order
     * @return the locator string with all placeholders replaced
     */
    private String getDynamicLocator(String locator, String... values) {
        return String.format(locator, (Object[]) values);
    }

    /**
     * Parses the prefix of a locator string and returns the matching By object.
     * Supported prefixes: id=, class=, name=, tagname=, css=, xpath= (case-insensitive).
     *
     * @param locator the locator string, e.g. "xpath=//button[@type='submit']"
     * @return the corresponding By object
     * @throws RuntimeException if the prefix is not supported
     */
    private By getByLocator(String locator) {
        By by = null;
        if (locator.startsWith("ID=") || locator.startsWith("Id=") || locator.startsWith("id=")) {
            by = By.id(locator.substring(3));
        } else if (locator.startsWith("CLASS=") || locator.startsWith("Class=") || locator.startsWith("class=")) {
            by = By.className(locator.substring(6));
        } else if (locator.startsWith("NAME=") || locator.startsWith("Name=") || locator.startsWith("name=")) {
            by = By.name(locator.substring(5));
        } else if (locator.startsWith("TAGNAME=") || locator.startsWith("Tagname=") || locator.startsWith("tagname=")) {
            by = By.tagName(locator.substring(8));
        } else if (locator.startsWith("CSS=") || locator.startsWith("Css=") || locator.startsWith("css=")) {
            by = By.cssSelector(locator.substring(4));
        } else if (locator.startsWith("XPATH=") || locator.startsWith("Xpath=") || locator.startsWith("xpath=")) {
            by = By.xpath(locator.substring(6));
        } else {
            throw new RuntimeException("Locator type is not supported");
        }
        return by;
    }

    /**
     * Finds and returns a single WebElement by locator string.
     *
     * @param locator the locator string
     * @return the matching WebElement
     */
    private WebElement getElement(String locator) {
        return driver.findElement(getByLocator(locator));
    }

    /**
     * Finds and returns a list of WebElements by locator string.
     * Use it when you need to count elements or loop through multiple elements.
     *
     * @param locator the locator string
     * @return the list of matching WebElements (empty if none are found)
     */
    private List<WebElement> getListElement(String locator) {
        return driver.findElements(getByLocator(locator));
    }


    // =============================================================================
    // 3. ELEMENT — GET
    // Retrieve element information: text, attribute, CSS, size, color...
    // =============================================================================

    /**
     * Gets the visible text of an element.
     * Equivalent to Selenium's .getText().
     *
     * @param locator the locator string
     * @return the visible text of the element
     */
    protected String getTextElement(String locator) {
        waitForElementVisible(locator);
        return getElement(locator).getText();
    }

    /**
     * Gets the value of an HTML attribute (e.g. value, placeholder, href, class...).
     *
     * @param locator       the locator string
     * @param attributeName the name of the attribute to read
     * @return the attribute value
     */
    protected String getAttributeValue(String locator, String attributeName) {
        waitForElementVisible(locator);
        return getElement(locator).getAttribute(attributeName);
    }

    /**
     * Overload — use when the locator is dynamic (contains %s).
     *
     * @param locator       the dynamic locator string
     * @param attributeName the name of the attribute to read
     * @param restParameter the values that replace the %s placeholders
     * @return the attribute value
     */
    protected String getAttributeValue(String locator, String attributeName, String... restParameter) {
        String dynamicLocator = getDynamicLocator(locator, restParameter);
        waitForElementVisible(dynamicLocator);
        return getElement(dynamicLocator).getAttribute(attributeName);
    }

    /**
     * Gets the value of a CSS property of an element (e.g. color, background-color, font-size...).
     * Color values are returned in rgba format — use getHexaColorFromRGBA() to convert to HEX if needed.
     *
     * @param locator the locator string
     * @param cssName the CSS property name
     * @return the CSS property value
     */
    protected String getCssValue(String locator, String cssName) {
        waitForElementVisible(locator);
        return getElement(locator).getCssValue(cssName);
    }

    /**
     * Converts a color from rgba format to an uppercase HEX string.
     *
     * Example:
     *   rgba(0, 158, 96, 1) → "#009E60"
     *
     * Use it together with getCssValue():
     *   String rgba = getCssValue(locator, "color");
     *   String hex  = getHexaColorFromRGBA(rgba);
     *
     * @param rgbaValue the color in rgba format
     * @return the color as an uppercase HEX string
     */
    protected String getHexaColorFromRGBA(String rgbaValue) {
        return Color.fromString(rgbaValue).asHex().toUpperCase();
    }

    /**
     * Gets the size (width x height) of an element.
     * Use it to verify UI layout or responsive design.
     *
     * @param locator the locator string
     * @return the element's Dimension
     */
    protected Dimension getSizeElement(String locator) {
        waitForElementPresent(locator);
        return getElement(locator).getSize();
    }

    /**
     * Counts the number of elements matching the locator.
     * Use it to verify the number of table rows, list items, etc.
     * Does not wait — returns 0 immediately if nothing matches.
     *
     * @param locator the locator string
     * @return the number of matching elements
     */
    protected int getElementsSize(String locator) {
        return getListElement(locator).size();
    }


    // =============================================================================
    // 4. ELEMENT — STATE
    // Check element state: displayed, selected, enabled...
    // =============================================================================

    /**
     * Checks whether an element is currently displayed on the UI.
     * Returns false (instead of throwing) if the element does not exist in the DOM.
     * Note: an element can exist in the DOM but still be hidden (display:none).
     * This method does not wait — call waitForElementVisible() first if the element appears slowly.
     *
     * @param locator the locator string
     * @return true if the element is displayed, false otherwise
     */
    protected boolean isDisplayed(String locator) {
        try {
            return getElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Overload — use when the locator is dynamic (contains %s).
     *
     * @param locator       the dynamic locator string
     * @param restParameter the values that replace the %s placeholders
     * @return true if the element is displayed, false otherwise
     */
    protected boolean isDisplayed(String locator, String... restParameter) {
        try {
            return getElement(getDynamicLocator(locator, restParameter)).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Checks whether an element is currently selected.
     * Use it for checkboxes and radio buttons.
     *
     * @param locator the locator string
     * @return true if the element is selected, false otherwise
     */
    protected boolean isSelected(String locator) {
        waitForElementPresent(locator);
        return getElement(locator).isSelected();
    }

    /**
     * Overload — use when the locator is dynamic (contains %s).
     *
     * @param locator       the dynamic locator string
     * @param restParameter the values that replace the %s placeholders
     * @return true if the element is selected, false otherwise
     */
    protected boolean isSelected(String locator, String... restParameter) {
        String dynamicLocator = getDynamicLocator(locator, restParameter);
        waitForElementPresent(dynamicLocator);
        return getElement(dynamicLocator).isSelected();
    }

    /**
     * Checks whether an element is enabled (interactable).
     * Use it to verify that a button or input field is disabled.
     *
     * @param locator the locator string
     * @return true if the element is enabled, false otherwise
     */
    protected boolean isEnabled(String locator) {
        waitForElementPresent(locator);
        return getElement(locator).isEnabled();
    }

    /**
     * Checks whether a dropdown is a multi-select.
     * Use it for the {@code <select multiple>} tag.
     *
     * @param locator the locator string of the {@code <select>} element
     * @return true if the dropdown allows multiple selections, false otherwise
     */
    protected boolean isDropdownMultiple(String locator) {
        waitForElementVisible(locator);
        return new Select(getElement(locator)).isMultiple();
    }


    // =============================================================================
    // 5. ELEMENT — ACTION
    // Interact directly with elements: click, type text, checkbox, dropdown...
    // =============================================================================

    // --- Click ---

    /**
     * Clicks an element.
     *
     * @param locator the locator string
     */
    protected void clickToElement(String locator) {
        waitForElementClickable(locator);
        getElement(locator).click();
    }

    /**
     * Overload — use when the locator is dynamic (contains %s).
     *
     * Example:
     *   private String menuItem = "xpath=//li[text()='%s']";
     *   clickToElement(menuItem, "Admin");
     *
     * @param locator the dynamic locator string
     * @param values  the values that replace the %s placeholders
     */
    protected void clickToElement(String locator, String... values) {
        String dynamicLocator = getDynamicLocator(locator, values);
        waitForElementClickable(dynamicLocator);
        getElement(dynamicLocator).click();
    }

    // --- Input ---

    /**
     * Clears the existing content, then types the new text into an input field.
     *
     * @param locator the locator string
     * @param value   the text to type
     */
    protected void sendKeysToElement(String locator, String value) {
        waitForElementVisible(locator);
        WebElement element = getElement(locator);
        element.clear();
        element.sendKeys(value);
    }

    // --- Dropdown (HTML <select> tag) ---

    /**
     * Selects an item in a {@code <select>} dropdown by its visible text.
     *
     * @param locator  the locator string of the {@code <select>} element
     * @param itemText the visible text of the item to select
     */
    protected void selectItemInDropDown(String locator, String itemText) {
        waitForElementVisible(locator);
        new Select(getElement(locator)).selectByVisibleText(itemText);
    }

    /**
     * Gets the text of the currently selected item in a {@code <select>} dropdown.
     *
     * @param locator the locator string of the {@code <select>} element
     * @return the text of the first selected option
     */
    protected String getSelectedItemInDropdown(String locator) {
        waitForElementVisible(locator);
        return new Select(getElement(locator)).getFirstSelectedOption().getText();
    }

    /**
     * Selects an item in a custom dropdown (not a {@code <select>} tag — usually built with div/ul/li).
     *
     * Flow:
     *   1. Click the dropdown box to open the list
     *   2. Wait for the items to appear
     *   3. Scroll to the target item, then click it
     *
     * @param parentLocator    locator of the dropdown box (the trigger)
     * @param childItemLocator locator of all items inside the dropdown
     * @param expectedItem     text of the item to select
     */
    protected void selectItemInCustomDropdown(String parentLocator, String childItemLocator, String expectedItem) {
        waitForElementClickable(parentLocator);
        getElement(parentLocator).click();
        sleepInSeconds(2);

        List<WebElement> allItems = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(getByLocator(childItemLocator)));

        for (WebElement item : allItems) {
            if (item.getText().trim().equals(expectedItem)) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", item);
                sleepInSeconds(2);
                item.click();
                sleepInSeconds(2);
                break;
            }
        }
    }

    // --- Checkbox & Radio ---

    /**
     * Checks a checkbox or radio button (clicks only if it is not already selected).
     *
     * @param locator the locator string
     */
    protected void checkTheCheckboxOrRadio(String locator) {
        waitForElementClickable(locator);
        if (!getElement(locator).isSelected()) {
            getElement(locator).click();
        }
    }

    /**
     * Overload — use when the locator is dynamic (contains %s).
     *
     * @param locator       the dynamic locator string
     * @param restParameter the values that replace the %s placeholders
     */
    protected void checkTheCheckboxOrRadio(String locator, String... restParameter) {
        String dynamicLocator = getDynamicLocator(locator, restParameter);
        waitForElementClickable(dynamicLocator);
        if (!getElement(dynamicLocator).isSelected()) {
            getElement(dynamicLocator).click();
        }
    }

    /**
     * Unchecks a checkbox (clicks only if it is currently selected).
     *
     * @param locator the locator string
     */
    protected void uncheckTheCheckbox(String locator) {
        waitForElementClickable(locator);
        if (getElement(locator).isSelected()) {
            getElement(locator).click();
        }
    }

    /**
     * Overload — use when the locator is dynamic (contains %s).
     *
     * @param locator       the dynamic locator string
     * @param restParameter the values that replace the %s placeholders
     */
    protected void uncheckTheCheckbox(String locator, String... restParameter) {
        String dynamicLocator = getDynamicLocator(locator, restParameter);
        waitForElementClickable(dynamicLocator);
        if (getElement(dynamicLocator).isSelected()) {
            getElement(dynamicLocator).click();
        }
    }


    // =============================================================================
    // 6. ACTIONS API
    // Advanced interactions using the Selenium Actions class.
    // Use them when regular mouse/keyboard interactions do not work.
    // =============================================================================

    /**
     * Creates a new Actions object — used internally or when you need to chain multiple actions.
     *
     * @return a new Actions instance bound to the current driver
     */
    protected Actions getActions() {
        return new Actions(driver);
    }

    /**
     * Left-clicks an element using Actions.
     * Use it when a regular .click() is blocked by an overlay or an animation.
     *
     * @param locator the locator string
     */
    protected void leftClickToElement(String locator) {
        waitForElementClickable(locator);
        getActions().click(getElement(locator)).perform();
    }

    /**
     * Double-clicks an element.
     *
     * @param locator the locator string
     */
    protected void doubleClickToElement(String locator) {
        waitForElementClickable(locator);
        getActions().doubleClick(getElement(locator)).perform();
    }

    /**
     * Moves the mouse over an element (hover).
     * Use it to trigger a tooltip or reveal a sub-menu.
     *
     * @param locator the locator string
     */
    protected void hoverMouseToElement(String locator) {
        waitForElementVisible(locator);
        getActions().moveToElement(getElement(locator)).perform();
    }

    /**
     * Right-clicks an element (opens the context menu).
     *
     * @param locator the locator string
     */
    protected void rightClickToElement(String locator) {
        waitForElementClickable(locator);
        getActions().contextClick(getElement(locator)).perform();
    }

    /**
     * Drags an element from the source and drops it onto the target.
     *
     * @param sourceLocator locator of the element to drag
     * @param targetLocator locator of the element to drop onto
     */
    protected void dragAndDropToElement(String sourceLocator, String targetLocator) {
        waitForElementVisible(sourceLocator);
        waitForElementVisible(targetLocator);
        getActions().dragAndDrop(getElement(sourceLocator), getElement(targetLocator)).perform();
    }

    /**
     * Scrolls the page to an element using Actions.
     * Selenium 4+ supports this natively — no JavaScript needed.
     *
     * @param locator the locator string
     */
    protected void scrollToElement(String locator) {
        waitForElementPresent(locator);
        getActions().scrollToElement(getElement(locator)).perform();
    }

    /**
     * Sends a keyboard key to an element (e.g. Keys.ENTER, Keys.TAB, Keys.ESCAPE).
     *
     * @param locator the locator string
     * @param key     the key to send
     */
    protected void sendKeyboardToElement(String locator, Keys key) {
        waitForElementVisible(locator);
        getActions().sendKeys(getElement(locator), key).perform();
    }

    /**
     * Overload — use when the locator is dynamic (contains %s).
     *
     * @param locator       the dynamic locator string
     * @param key           the key to send
     * @param restParameter the values that replace the %s placeholders
     */
    protected void sendKeyboardToElement(String locator, Keys key, String... restParameter) {
        String dynamicLocator = getDynamicLocator(locator, restParameter);
        waitForElementVisible(dynamicLocator);
        getActions().sendKeys(getElement(dynamicLocator), key).perform();
    }


    // =============================================================================
    // 7. JAVASCRIPT EXECUTOR
    // Execute JavaScript directly in the browser.
    // Use it when Selenium WebDriver cannot interact with an element directly.
    // =============================================================================

    /**
     * Highlights an element with a red dashed border for 2 seconds, then restores the original style.
     * Useful for debugging or demos to see which element is being interacted with.
     *
     * @param locator the locator string
     */
    protected void highlightElement(String locator) {
        waitForElementPresent(locator);
        WebElement element = getElement(locator);
        String originalStyle = element.getAttribute("style");
        ((JavascriptExecutor) driver).executeScript("arguments[0].setAttribute('style', arguments[1])", element, "border: 2px solid red; border-style: dashed;");
        sleepInSeconds(2);
        ((JavascriptExecutor) driver).executeScript("arguments[0].setAttribute('style', arguments[1])", element, originalStyle);
    }

    /**
     * Clicks an element using JavaScript.
     * Use it when the element is covered by an overlay or .click() throws ElementClickInterceptedException.
     *
     * @param locator the locator string
     */
    protected void clickToElementByJS(String locator) {
        waitForElementPresent(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", getElement(locator));
        sleepInSeconds(3);
    }

    /**
     * Scrolls the page so the element appears at the top of the viewport (scrollIntoView = true).
     *
     * @param locator the locator string
     */
    protected void scrollToElementOnTopByJS(String locator) {
        waitForElementPresent(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", getElement(locator));
    }

    /**
     * Scrolls the page so the element appears at the bottom of the viewport (scrollIntoView = false).
     *
     * @param locator the locator string
     */
    protected void scrollToElementOnDownByJS(String locator) {
        waitForElementPresent(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(false);", getElement(locator));
    }

    /**
     * Scrolls to the bottom of the page.
     */
    protected void scrollToBottomPageByJS() {
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0,document.body.scrollHeight)");
    }

    /**
     * Sets an attribute value on an element directly in the DOM.
     * Use it to modify readonly fields or change attributes that Selenium does not support.
     * Values are passed as script arguments, so quotes and special characters are safe.
     *
     * @param locator        the locator string
     * @param attributeName  the attribute to set
     * @param attributeValue the value to assign
     */
    protected void setAttributeInDOM(String locator, String attributeName, String attributeValue) {
        waitForElementPresent(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].setAttribute(arguments[1], arguments[2]);",
                getElement(locator), attributeName, attributeValue);
    }

    /**
     * Removes an attribute from an element in the DOM.
     * Example: remove the "disabled" attribute to enable a locked button.
     *
     * @param locator         the locator string
     * @param attributeRemove the attribute to remove
     */
    protected void removeAttributeInDOM(String locator, String attributeRemove) {
        waitForElementPresent(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].removeAttribute(arguments[1]);",
                getElement(locator), attributeRemove);
    }

    /**
     * Types text into an input field using JavaScript (by setting the value attribute).
     * Use it for fields that do not accept a regular sendKeys().
     *
     * Note: setAttribute('value', ...) only changes the default value in the HTML.
     * If the page ignores it (common with Vue/React inputs), try
     * "arguments[0].value = arguments[1];" instead.
     *
     * @param locator the locator string
     * @param value   the value to set
     */
    protected void sendkeyToElementByJS(String locator, String value) {
        waitForElementPresent(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].setAttribute('value', arguments[1]);",
                getElement(locator), value);
    }

    /**
     * Gets an element's attribute value through JavaScript.
     * Unlike getAttribute(), it reads directly from the DOM — useful for hidden attributes.
     *
     * @param locator       the locator string
     * @param attributeName the attribute to read
     * @return the attribute value
     */
    protected String getAttributeInDOMByJS(String locator, String attributeName) {
        waitForElementPresent(locator);
        return (String) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].getAttribute(arguments[1]);",
                getElement(locator), attributeName);
    }

    /**
     * Gets the HTML5 validation message of an input field (e.g. "Please fill out this field").
     * Use it to verify client-side validation without reading text from the UI.
     *
     * @param locator the locator string
     * @return the validation message
     */
    protected String getElementValidationMessage(String locator) {
        waitForElementPresent(locator);
        return (String) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].validationMessage;",
                getElement(locator));
    }

    /**
     * Checks whether an image has loaded successfully (naturalWidth > 0).
     * Use it to verify that avatar or product images are not broken.
     *
     * @param locator the locator string of the image element
     * @return true if the image is loaded, false otherwise
     */
    protected boolean isImageLoaded(String locator) {
        waitForElementPresent(locator);
        return (boolean) ((JavascriptExecutor) driver).executeScript(
                "return arguments[0].complete && typeof arguments[0].naturalWidth != 'undefined' && arguments[0].naturalWidth > 0",
                getElement(locator));
    }


    // =============================================================================
    // 8. FRAME & WINDOW
    // Handle iframes and switch context between windows/tabs.
    // =============================================================================

    /**
     * Switches into an iframe by locator.
     * Must be called before interacting with any element inside the iframe.
     *
     * @param locator the locator string of the iframe
     */
    protected void switchToIframe(String locator) {
        waitForElementPresent(locator);
        driver.switchTo().frame(getElement(locator));
    }

    /**
     * Returns to the main page (exits the iframe).
     * Always call this after you finish working inside an iframe.
     */
    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }


    // =============================================================================
    // 9. WAIT
    // Explicit waits and hard sleep.
    //
    // Prefer waitForElement* over sleepInSeconds.
    // Use sleepInSeconds only when there is no other option (e.g. an animation has not finished).
    // =============================================================================

    /**
     * Waits until an element is clickable (visible + enabled).
     * Use it before clicking a button, a link, or any interactive element.
     *
     * @param locator the locator string
     */
    protected void waitForElementClickable(String locator) {
        wait.until(ExpectedConditions.elementToBeClickable(getByLocator(locator)));
    }

    /**
     * Waits until an element is visible on the UI.
     * Use it before reading text or attributes, or interacting with the element.
     *
     * @param locator the locator string
     */
    protected void waitForElementVisible(String locator) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(getByLocator(locator)));
    }

    /**
     * Waits until an element is present in the DOM (it may still be hidden).
     * Use it before JavaScript interactions or state checks that do not require the element to be visible.
     *
     * @param locator the locator string
     */
    protected void waitForElementPresent(String locator) {
        wait.until(ExpectedConditions.presenceOfElementLocated(getByLocator(locator)));
    }

    /**
     * Waits until an element is no longer visible on the UI or present in the DOM.
     *
     * @param locator the locator string
     */
    protected void waitForElementInvisible(String locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(getByLocator(locator)));
    }

    /**
     * Waits until a list of elements is no longer visible on the UI or present in the DOM.
     *
     * @param locator the locator string
     */
    protected void waitForListElementsInvisible(String locator) {
        wait.until(ExpectedConditions.invisibilityOfAllElements(getListElement(locator)));
    }

    /**
     * Hard sleep for a number of seconds.
     * Use sparingly — only when no wait condition applies
     * (e.g. waiting for an animation, a file download, an email...).
     *
     * @param timeout the number of seconds to wait
     */
    protected void sleepInSeconds(long timeout) {
        try {
            Thread.sleep(timeout * 1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    // =============================================================================
    // 10. BASE PAGE
    // Shared helpers used by all pages, e.g. waiting for the loading icon to disappear.
    // =============================================================================

    /**
     * Waits until the loading icon disappears.
     */
    protected void waitForLoadingIconInvisible() {
        waitForListElementsInvisible(BasePageUI.LOADING_ICON);
    }
}



