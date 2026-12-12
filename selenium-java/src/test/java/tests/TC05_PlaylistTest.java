package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.PlaylistPage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** TC05 – Create and manage personal playlists. */
public class TC05_PlaylistTest extends BaseTest {
    @Test
    public void createAndManagePlaylist() {
        LoginPage loginPage = new LoginPage(driver());
        PlaylistPage playlistPage = new PlaylistPage(driver());

        loginPage.loginWithTestAccount();
        playlistPage.open();

        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String playlistName = "QA Playlist " + stamp;
        String renamed = playlistName + " Edited";

        playlistPage.createPlaylist(playlistName);
        Assert.assertEquals(playlistPage.detailName(), playlistName, "The new playlist should open after it is created.");

        String songTitle = playlistPage.addFirstAvailableSong();
        Assert.assertFalse(songTitle.isBlank(), "Adding a song should identify the selected track.");
        Assert.assertTrue(
            playlistPage.playlistSongTitles().stream().anyMatch(title -> title.contains(songTitle) || songTitle.contains(title)),
            "The selected song should appear inside the playlist."
        );
        Assert.assertTrue(playlistPage.canRemoveSong(), "A song in the playlist should offer a remove action.");
        Assert.assertTrue(playlistPage.canDeletePlaylist(), "An open playlist should offer a delete action.");

        playlistPage.backToList();
        Assert.assertTrue(
            playlistPage.cardTitles().contains(playlistName),
            "The playlist should be displayed in My Playlists."
        );
        Assert.assertTrue(
            playlistPage.managementActionsVisible(playlistName),
            "Playlist management actions should include rename, add songs, and delete."
        );

        playlistPage.renamePlaylist(playlistName, renamed);
        Assert.assertTrue(playlistPage.cardTitles().contains(renamed), "Renaming a playlist should update the displayed name.");
        Assert.assertFalse(playlistPage.cardTitles().contains(playlistName), "The previous playlist name should no longer be listed.");

        playlistPage.openPlaylist(renamed);
        Assert.assertTrue(
            playlistPage.playlistSongTitles().stream().anyMatch(title -> title.contains(songTitle) || songTitle.contains(title)),
            "The added song should still be inside the renamed playlist."
        );

        playlistPage.removeFirstSong();
        Assert.assertFalse(
            playlistPage.playlistSongTitles().stream().anyMatch(title -> title.contains(songTitle) || songTitle.contains(title)),
            "Removing a song should take it out of the playlist."
        );

        playlistPage.deleteOpenPlaylist();
        Assert.assertFalse(
            playlistPage.cardTitles().contains(renamed),
            "Deleting a playlist should remove it from the list."
        );
    }
}
