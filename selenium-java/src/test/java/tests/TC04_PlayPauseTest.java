package tests;

import base.BaseTest;
import org.openqa.selenium.TimeoutException;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LibraryPage;
import pages.LoginPage;

/** TC04 – Play and pause tracks. */
public class TC04_PlayPauseTest extends BaseTest {
    @Test
    public void playAndPauseTrackFromLibrary() {
        LoginPage loginPage = new LoginPage(driver());
        LibraryPage libraryPage = new LibraryPage(driver());

        loginPage.loginWithTestAccount();
        libraryPage.open();

        LibraryPage.Song song = libraryPage.firstSong();
        libraryPage.selectFirstSong();
        libraryPage.playFirstSong();

        try {
            libraryPage.waitForPlayingState();
        } catch (TimeoutException ex) {
            throw new AssertionError(
                "The player did not enter the playing state after Play was clicked. "
                    + "Playback cannot start when the deployed audio file is unavailable.",
                ex
            );
        }

        Assert.assertEquals(libraryPage.playerToggleLabel(), "Pause", "The player should enter the playing state.");
        Assert.assertEquals(
            libraryPage.playerTitle(),
            song.title,
            "The player should show the selected song while it is playing."
        );

        libraryPage.pauseFromPlayer();
        libraryPage.waitForPausedState();
        Assert.assertEquals(
            libraryPage.playerToggleLabel(),
            "Play",
            "The player should enter the paused state after Pause is clicked."
        );
    }
}
