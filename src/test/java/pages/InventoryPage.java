package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class InventoryPage extends BasePage {

    private final By pageTitle = By.cssSelector(".title");
    private final By cartBadge = By.cssSelector(".shopping_cart_badge");
    private final By cartLink = By.cssSelector(".shopping_cart_link");
    private final By inventoryItemName = By.cssSelector(".inventory_item_name");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    private By addToCartButtonFor(String productName) {
        // SauceDemo button ids follow pattern: add-to-cart-<slugified-product-name>
        String slug = productName.toLowerCase().replace(" ", "-");
        return By.id("add-to-cart-" + slug);
    }

    private By removeButtonFor(String productName) {
        String slug = productName.toLowerCase().replace(" ", "-");
        return By.id("remove-" + slug);
    }

    public void addProductToCart(String productName) {
        int previousCount = getCartBadgeValue();
        By addButton = addToCartButtonFor(productName);
        By removeButton = removeButtonFor(productName);
        click(addButton);
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(removeButton));
        } catch (TimeoutException firstAttemptTimeout) {
            List<WebElement> addButtons = driver.findElements(addButton);
            if (addButtons.isEmpty()
                    || !addButtons.get(0).isDisplayed()
                    || !addButtons.get(0).isEnabled()
                    || getCartBadgeValue() != previousCount) {
                throw firstAttemptTimeout;
            }

            // Retry only when both the button and cart count confirm the first click had no effect.
            click(addButton);
            wait.until(ExpectedConditions.visibilityOfElementLocated(removeButton));
        }
        wait.until(ExpectedConditions.textToBe(cartBadge, Integer.toString(previousCount + 1)));
    }

    public void removeProductFromCart(String productName) {
        int previousCount = getCartBadgeValue();
        By removeButton = removeButtonFor(productName);
        click(removeButton);
        wait.until(ExpectedConditions.invisibilityOfElementLocated(removeButton));
        if (previousCount == 1) {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(cartBadge));
        } else {
            wait.until(ExpectedConditions.textToBe(cartBadge, Integer.toString(previousCount - 1)));
        }
    }

    public String getCartBadgeCount() {
        return Integer.toString(getCartBadgeValue());
    }

    private int getCartBadgeValue() {
        List<WebElement> badges = driver.findElements(cartBadge);
        return badges.isEmpty() ? 0 : Integer.parseInt(badges.get(0).getText());
    }

    public CartPage goToCart() {
        click(cartLink);
        return new CartPage(driver);
    }
}
