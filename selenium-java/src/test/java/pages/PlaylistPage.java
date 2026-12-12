package pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;

import java.util.ArrayList;
import java.util.List;

public class PlaylistPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By playlistsLink = By.xpath("//a[contains(@class,'sidebar-link')][contains(.,'Playlists')]");
    private final By pageHeading = By.xpath("//h2[normalize-space()='My Playlists']");
    private final By createButton = By.xpath("//button[contains(.,'Create Playlist')]");
    private final By nameInput = By.xpath("//div[contains(@class,'modal-content')]//label[contains(.,'Name')]/following::input[1]");
    private final By descriptionInput = By.xpath("//div[contains(@class,'modal-content')]//label[contains(.,'Description')]/following::input[1]");
    private final By modalSubmit = By.xpath("//div[contains(@class,'modal-content')]//button[@type='submit']");
    private final By detailName = By.cssSelector("h1.playlist-name-title");
    private final By addMusicButton = By.xpath("//button[contains(.,'Add Music')]");
    private final By modalItems = By.cssSelector("button.modal-list-item");
    private final By modalClose = By.cssSelector("button.modal-close-btn");
    private final By playlistSongTitles = By.cssSelector("table.song-list-table .table-title");
    private final By backButton = By.cssSelector("button.playlist-back-btn");
    private final By cardTitles = By.cssSelector(".song-card .card-title");
    private final By deleteButton = By.cssSelector("button.playlist-delete-btn");
    private final By removeSongButton = By.cssSelector("button[title='Remove from playlist']");
    private final By emptyPlaylist = By.xpath("//h4[normalize-space()='This playlist is empty']");
    private final By noPlaylists = By.xpath("//h4[normalize-space()='No playlists yet']");
    private final By dropdownTrigger = By.cssSelector("button.dropdown-trigger");

    public PlaylistPage(WebDriver driver) {
        this.driver = driver;
        this.wait = WaitUtils.wait(driver);
    }

    public PlaylistPage open() {
        WaitUtils.clickable(driver, playlistsLink).click();
        WaitUtils.waitForPageLoad(driver);
        wait.until(webDriver ->
            !webDriver.findElements(pageHeading).isEmpty() || !webDriver.findElements(detailName).isEmpty()
        );
        if (!driver.findElements(backButton).isEmpty()) {
            driver.findElement(backButton).click();
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading));
        WaitUtils.pause();
        return this;
    }

    public PlaylistPage createPlaylist(String name) {
        return createPlaylist(name, "Created by automation");
    }

    public PlaylistPage createPlaylist(String name, String description) {
        WaitUtils.clickable(driver, createButton).click();
        WebElement nameField = WaitUtils.visible(driver, nameInput);
        nameField.clear();
        nameField.sendKeys(name);
        List<WebElement> descriptions = driver.findElements(descriptionInput);
        if (!descriptions.isEmpty()) {
            descriptions.get(0).clear();
            descriptions.get(0).sendKeys(description);
        }
        WaitUtils.pause();
        WaitUtils.clickable(driver, modalSubmit).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(detailName));
        wait.until(webDriver -> name.equals(detailName()));
        WaitUtils.pause();
        return this;
    }

    public String detailName() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(detailName)).getText().trim();
    }

    public String addFirstAvailableSong() {
        WaitUtils.clickable(driver, addMusicButton).click();
        List<WebElement> items = wait.until(webDriver -> {
            List<WebElement> found = webDriver.findElements(modalItems);
            return found.isEmpty() ? null : found;
        });
        if (items == null || items.isEmpty()) {
            throw new AssertionError("No songs were available to add to the playlist.");
        }
        String label = items.get(0).getText().trim();
        String songTitle = label.split(" — ")[0].replace("+", "").replace("✓", "").trim();
        items.get(0).click();
        WaitUtils.pause();
        wait.until(webDriver -> !playlistSongTitles().isEmpty());
        List<String> titles = playlistSongTitles();
        List<WebElement> closeButtons = driver.findElements(modalClose);
        if (!closeButtons.isEmpty() && closeButtons.get(0).isDisplayed()) {
            closeButtons.get(0).click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(modalClose));
        }
        WaitUtils.pause();
        if (!titles.isEmpty() && (songTitle.isBlank() || titles.stream().noneMatch(title -> title.contains(songTitle) || songTitle.contains(title)))) {
            return titles.get(0);
        }
        return songTitle;
    }

    public List<String> playlistSongTitles() {
        List<String> titles = new ArrayList<>();
        for (WebElement title : driver.findElements(playlistSongTitles)) {
            titles.add(title.getText().trim());
        }
        return titles;
    }

    public PlaylistPage backToList() {
        WaitUtils.clickable(driver, backButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading));
        WaitUtils.pause();
        return this;
    }

    public List<String> cardTitles() {
        wait.until(webDriver ->
            !webDriver.findElements(cardTitles).isEmpty() || !webDriver.findElements(noPlaylists).isEmpty()
        );
        List<String> titles = new ArrayList<>();
        for (WebElement title : driver.findElements(cardTitles)) {
            titles.add(title.getText().trim());
        }
        return titles;
    }

    public boolean managementActionsVisible(String playlistName) {
        WebElement card = card(playlistName);
        card.findElement(dropdownTrigger).click();
        boolean rename = !driver.findElements(
            By.xpath("//button[contains(@class,'dropdown-item') and contains(.,'Edit / Rename')]")
        ).isEmpty();
        boolean addSongs = !driver.findElements(
            By.xpath("//button[contains(@class,'dropdown-item') and contains(.,'Add Songs')]")
        ).isEmpty();
        boolean delete = !driver.findElements(
            By.xpath("//button[contains(@class,'dropdown-item') and contains(.,'Delete')]")
        ).isEmpty();
        return rename && addSongs && delete;
    }

    public PlaylistPage renamePlaylist(String currentName, String newName) {
        WebElement card = card(currentName);
        if (driver.findElements(By.xpath("//button[contains(@class,'dropdown-item') and contains(.,'Edit / Rename')]")).isEmpty()) {
            card.findElement(dropdownTrigger).click();
        }
        WaitUtils.clickable(
            driver,
            By.xpath("//button[contains(@class,'dropdown-item') and contains(.,'Edit / Rename')]")
        ).click();
        WebElement nameField = WaitUtils.visible(driver, nameInput);
        nameField.clear();
        nameField.sendKeys(newName);
        WaitUtils.pause();
        WaitUtils.clickable(driver, modalSubmit).click();
        wait.until(webDriver -> cardTitles().contains(newName));
        WaitUtils.pause();
        return this;
    }

    public PlaylistPage openPlaylist(String name) {
        card(name).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(detailName));
        wait.until(webDriver -> name.equals(detailName()));
        WaitUtils.pause();
        return this;
    }

    public boolean canRemoveSong() {
        return !driver.findElements(removeSongButton).isEmpty()
            && driver.findElement(removeSongButton).isDisplayed();
    }

    public boolean canDeletePlaylist() {
        return !driver.findElements(deleteButton).isEmpty()
            && driver.findElement(deleteButton).isDisplayed();
    }

    public PlaylistPage removeFirstSong() {
        WaitUtils.clickable(driver, removeSongButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(emptyPlaylist));
        WaitUtils.pause();
        return this;
    }

    public PlaylistPage deleteOpenPlaylist() {
        String name = detailName();
        WaitUtils.clickable(driver, deleteButton).click();
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        WaitUtils.pause();
        alert.accept();
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading));
        wait.until(webDriver ->
            driver.findElements(cardTitles).stream().noneMatch(element -> name.equals(element.getText().trim()))
                || !driver.findElements(noPlaylists).isEmpty()
        );
        WaitUtils.pause();
        return this;
    }

    private WebElement card(String name) {
        String xpath = "//div[contains(@class,'song-card')][.//h4[contains(@class,'card-title') and normalize-space()="
            + xpathLiteral(name) + "]]";
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
    }

    private String xpathLiteral(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        String[] parts = value.split("'", -1);
        StringBuilder builder = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                builder.append(", \"'\", ");
            }
            builder.append("'").append(parts[i]).append("'");
        }
        builder.append(")");
        return builder.toString();
    }
}
