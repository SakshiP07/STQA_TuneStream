package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LibraryPage;
import pages.LoginPage;

import java.util.List;

/** TC03 – Search songs by title, artist, or genre. */
public class TC03_SongSearchTest extends BaseTest {
    @Test
    public void searchByTitleArtistAndGenre() {
        LoginPage loginPage = new LoginPage(driver());
        LibraryPage libraryPage = new LibraryPage(driver());

        loginPage.loginWithTestAccount();
        libraryPage.open();

        List<LibraryPage.Song> catalog = libraryPage.visibleSongs();
        Assert.assertFalse(catalog.isEmpty(), "The music library should list at least one song before searching.");

        LibraryPage.Song sample = catalog.get(0);
        String titleQuery = sample.title.split("\\s+")[0];
        String artistQuery = sample.artist;
        String genreQuery = sample.genre;

        libraryPage.search(titleQuery);
        List<LibraryPage.Song> titleResults = libraryPage.visibleSongs();
        assertResultsMatch(titleResults, titleQuery);
        Assert.assertTrue(
            titleResults.stream().anyMatch(song -> song.title.toLowerCase().contains(titleQuery.toLowerCase())),
            "Title search should show a song whose title contains the query."
        );

        libraryPage.search(artistQuery);
        List<LibraryPage.Song> artistResults = libraryPage.visibleSongs();
        assertResultsMatch(artistResults, artistQuery);
        Assert.assertTrue(
            artistResults.stream().anyMatch(song -> song.artist.toLowerCase().contains(artistQuery.toLowerCase())),
            "Artist search should show a song whose artist contains the query."
        );

        libraryPage.search(genreQuery);
        List<LibraryPage.Song> genreResults = libraryPage.visibleSongs();
        assertResultsMatch(genreResults, genreQuery);
        Assert.assertTrue(
            genreResults.stream().anyMatch(song -> song.genre.toLowerCase().contains(genreQuery.toLowerCase())),
            "Genre search should show a song whose genre contains the query."
        );
    }

    private void assertResultsMatch(List<LibraryPage.Song> songs, String query) {
        Assert.assertFalse(songs.isEmpty(), "Search for '" + query + "' should display matching songs.");
        String needle = query.toLowerCase();
        for (LibraryPage.Song song : songs) {
            String haystack = (song.title + " " + song.artist + " " + song.genre).toLowerCase();
            Assert.assertTrue(
                haystack.contains(needle),
                "Displayed song '" + song.title + "' does not match the search query."
            );
        }
    }
}
