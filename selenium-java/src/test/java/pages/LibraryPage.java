package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LibraryPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By libraryLink = By.xpath("//a[contains(@class,'sidebar-link')][contains(.,'Songs Library')]");
    private final By pageHeading = By.xpath("//h2[normalize-space()='Songs Library']");
    private final By searchInput = By.cssSelector(".lib-search-bar input.search-input");
    private final By songRows = By.cssSelector(".ps-row");
    private final By songTitles = By.cssSelector(".ps-title");
    private final By songArtists = By.cssSelector(".ps-artist");
    private final By songGenres = By.cssSelector(".ps-genre");
    private final By emptyState = By.xpath("//h4[normalize-space()='No songs found']");
    private final By playButtons = By.cssSelector("button.ps-play-btn");
    private final By playerBar = By.cssSelector("footer.player-bar");
    private final By playerToggle = By.cssSelector("button.player-play-btn");
    private final By playerTitle = By.cssSelector(".player-track-title");

    public LibraryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = WaitUtils.wait(driver);
    }

    public LibraryPage open() {
        WaitUtils.clickable(driver, libraryLink).click();
        WaitUtils.waitForPageLoad(driver);
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageHeading));
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        try {
            wait.until(webDriver -> !webDriver.findElements(songRows).isEmpty());
        } catch (TimeoutException ex) {
            wait.until(ExpectedConditions.visibilityOfElementLocated(emptyState));
        }
        WaitUtils.pause();
        return this;
    }

    public LibraryPage search(String query) {
        WebElement field = WaitUtils.visible(driver, searchInput);
        field.clear();
        field.sendKeys(query);
        String needle = query.toLowerCase();
        wait.until(webDriver -> {
            List<Song> songs = visibleSongs();
            if (songs.isEmpty()) {
                return !webDriver.findElements(emptyState).isEmpty();
            }
            return songs.stream().allMatch(song ->
                (song.title + " " + song.artist + " " + song.genre).toLowerCase().contains(needle)
            );
        });
        WaitUtils.pause();
        return this;
    }

    public List<Song> visibleSongs() {
        List<Song> songs = new ArrayList<>();
        for (WebElement row : driver.findElements(songRows)) {
            if (!row.isDisplayed()) {
                continue;
            }
            songs.add(new Song(
                row.findElement(songTitles).getText().trim(),
                row.findElement(songArtists).getText().trim(),
                row.findElement(songGenres).getText().trim()
            ));
        }
        return songs;
    }

    public Song firstSong() {
        List<Song> songs = visibleSongs();
        if (songs.isEmpty()) {
            throw new AssertionError("The music library did not display any songs.");
        }
        return songs.get(0);
    }

    public LibraryPage selectFirstSong() {
        WaitUtils.visible(driver, songRows);
        return this;
    }

    public LibraryPage playFirstSong() {
        WaitUtils.clickable(driver, playButtons).click();
        WaitUtils.pause();
        return this;
    }

    public LibraryPage uploadTrack(String title, String artist, String genre, Path audioFile) {
        WaitUtils.clickable(driver, By.xpath("//button[contains(.,'Upload Track')]")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h3[normalize-space()='Upload New Track']")));

        WebElement titleField = WaitUtils.visible(driver, labeledInput("Title"));
        titleField.clear();
        titleField.sendKeys(title);

        WebElement artistField = WaitUtils.visible(driver, labeledInput("Artist"));
        artistField.clear();
        artistField.sendKeys(artist);

        WebElement genreField = WaitUtils.visible(driver, labeledInput("Genre"));
        genreField.clear();
        genreField.sendKeys(genre);

        WebElement fileField = driver.findElement(
            By.xpath("//div[contains(@class,'modal-content')]//input[@type='file' and @accept='.mp3']")
        );
        fileField.sendKeys(audioFile.toString());
        wait.until(webDriver -> !webDriver.findElements(By.xpath("//span[contains(.,'Duration:')]")).isEmpty());

        WaitUtils.clickable(driver, By.xpath("//button[normalize-space()='Upload Song']")).click();
        wait.until(webDriver -> {
            List<WebElement> errors = webDriver.findElements(By.cssSelector(".modal-content .error-banner"));
            if (!errors.isEmpty() && errors.get(0).isDisplayed()) {
                throw new AssertionError("Song upload failed: " + errors.get(0).getText().trim());
            }
            return webDriver.findElements(By.xpath("//h3[normalize-space()='Upload New Track']")).isEmpty();
        });
        search(title);
        wait.until(webDriver -> visibleSongs().stream().anyMatch(song -> song.title.equals(title)));
        return this;
    }

    public LibraryPage playSong(String title) {
        installPlaybackProbe();
        By playButton = By.xpath(
            "//div[contains(@class,'ps-row')][.//*[contains(@class,'ps-title') and normalize-space()="
                + xpathLiteral(title)
                + "]]//button[contains(@class,'ps-play-btn')]"
        );
        WaitUtils.clickable(driver, playButton).click();
        return this;
    }

    public void installPlaybackProbe() {
        ((JavascriptExecutor) driver).executeScript(
            """
            if (!window.__tsPlaybackProbe) {
              window.__tsPlaybackProbe = true;
              const originalPlay = HTMLMediaElement.prototype.play;
              HTMLMediaElement.prototype.play = function() {
                window.__tsCurrentMedia = this;
                this.muted = false;
                if (!this.volume) {
                  this.volume = 1;
                }
                return originalPlay.apply(this, arguments);
              };
            }
            """
        );
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> playbackState() {
        Object state = ((JavascriptExecutor) driver).executeScript(
            """
            const media = window.__tsCurrentMedia;
            if (!media) {
              return null;
            }
            return {
              paused: media.paused,
              muted: media.muted,
              volume: media.volume,
              currentTime: media.currentTime,
              duration: media.duration,
              ended: media.ended,
              error: media.error ? media.error.code : null,
              src: media.currentSrc || media.src || ""
            };
            """
        );
        return state == null ? null : (Map<String, Object>) state;
    }

    public Map<String, Object> waitForAudiblePlayback() {
        wait.until(webDriver -> {
            Map<String, Object> state = playbackState();
            if (state == null) {
                return false;
            }
            Number currentTime = (Number) state.get("currentTime");
            Number volume = (Number) state.get("volume");
            Number duration = (Number) state.get("duration");
            return Boolean.FALSE.equals(state.get("paused"))
                && Boolean.FALSE.equals(state.get("muted"))
                && volume != null && volume.doubleValue() > 0
                && currentTime != null && currentTime.doubleValue() > 0.2
                && duration != null && duration.doubleValue() > 1
                && state.get("error") == null;
        });
        return playbackState();
    }

    private By labeledInput(String label) {
        return By.xpath(
            "//div[contains(@class,'modal-content')]//label[contains(.,'" + label + "')]/following::input[1]"
        );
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

    public WebElement waitForPlayingState() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(playerBar));
        WebElement toggle = wait.until(ExpectedConditions.visibilityOfElementLocated(playerToggle));
        wait.until(webDriver -> "Pause".equals(toggle.getAttribute("aria-label")));
        WaitUtils.pause();
        return toggle;
    }

    public LibraryPage pauseFromPlayer() {
        WaitUtils.clickable(driver, playerToggle).click();
        WaitUtils.pause();
        return this;
    }

    public WebElement waitForPausedState() {
        WebElement toggle = wait.until(ExpectedConditions.visibilityOfElementLocated(playerToggle));
        wait.until(webDriver -> "Play".equals(toggle.getAttribute("aria-label")));
        WaitUtils.pause();
        return toggle;
    }

    public String playerTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(playerTitle)).getText().trim();
    }

    public String playerToggleLabel() {
        return driver.findElement(playerToggle).getAttribute("aria-label");
    }

    public static class Song {
        public final String title;
        public final String artist;
        public final String genre;

        public Song(String title, String artist, String genre) {
            this.title = title;
            this.artist = artist;
            this.genre = genre;
        }
    }
}
