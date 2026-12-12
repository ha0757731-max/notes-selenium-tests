package pk.edu.tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import static org.junit.jupiter.api.Assertions.*;

class NotesAppTest extends BaseTest {

    @Test
    void tc01_homePageLoadsWithCorrectTitle() {
        open("/");
        assertEquals("Home", driver.getTitle());
    }

    @Test
    void tc02_headerShowsAppName() {
        open("/");
        assertEquals("Notes App", driver.findElement(By.id("app-title")).getText());
    }

    @Test
    void tc03_navigationLinksArePresent() {
        open("/");
        assertTrue(driver.findElement(By.id("nav-home")).isDisplayed());
        assertTrue(driver.findElement(By.id("nav-add")).isDisplayed());
        assertTrue(driver.findElement(By.id("nav-about")).isDisplayed());
    }

    @Test
    void tc04_addNoteLinkOpensForm() {
        open("/");
        driver.findElement(By.id("nav-add")).click();
        assertTrue(driver.getCurrentUrl().endsWith("/add"));
        assertEquals("Add a Note", driver.findElement(By.id("form-heading")).getText());
    }

    @Test
    void tc05_aboutPageLoads() {
        open("/");
        driver.findElement(By.id("nav-about")).click();
        assertEquals("About", driver.findElement(By.id("about-heading")).getText());
        assertTrue(driver.findElement(By.id("about-text")).getText().contains("MySQL"));
    }

    @Test
    void tc06_addNoteAppearsOnHomePage() {
        String title = unique("Note");
        addNote(title, "Some content");
        assertTrue(driver.getPageSource().contains(title));
    }

    @Test
    void tc07_noteContentIsDisplayed() {
        String title = unique("Content");
        addNote(title, "Hello from Selenium");
        assertTrue(driver.findElement(By.xpath("//div[@class='note'][.//h3[text()='" + title + "']]//p"))
                .getText().contains("Hello from Selenium"));
    }

    @Test
    void tc08_emptyTitleShowsError() {
        open("/add");
        driver.findElement(By.id("content")).sendKeys("content only");
        driver.findElement(By.id("save-btn")).click();
        assertEquals("Title and content are required.", driver.findElement(By.id("error-msg")).getText());
    }

    @Test
    void tc09_emptyContentShowsError() {
        open("/add");
        driver.findElement(By.id("title")).sendKeys("title only");
        driver.findElement(By.id("save-btn")).click();
        assertTrue(driver.findElement(By.id("error-msg")).isDisplayed());
    }

    @Test
    void tc10_emptyFormShowsError() {
        open("/add");
        driver.findElement(By.id("save-btn")).click();
        assertTrue(driver.findElement(By.id("error-msg")).getText().contains("required"));
    }

    @Test
    void tc11_editNoteUpdatesTitle() {
        String title = unique("Old");
        String newTitle = unique("New");
        addNote(title, "to be edited");
        driver.findElement(By.xpath("//div[@class='note'][.//h3[text()='" + title + "']]//a[@class='edit-link']")).click();
        WebElement t = driver.findElement(By.id("title"));
        t.clear();
        t.sendKeys(newTitle);
        driver.findElement(By.id("save-btn")).click();
        String src = driver.getPageSource();
        assertTrue(src.contains(newTitle));
        assertFalse(src.contains(title));
    }

    @Test
    void tc12_editFormIsPrefilled() {
        String title = unique("Prefill");
        addNote(title, "prefilled body");
        driver.findElement(By.xpath("//div[@class='note'][.//h3[text()='" + title + "']]//a[@class='edit-link']")).click();
        assertEquals(title, driver.findElement(By.id("title")).getAttribute("value"));
        assertEquals("prefilled body", driver.findElement(By.id("content")).getAttribute("value"));
    }

    @Test
    void tc13_deleteNoteRemovesIt() {
        String title = unique("Delete");
        addNote(title, "to be deleted");
        driver.findElement(By.xpath("//div[@class='note'][.//h3[text()='" + title + "']]//button[@class='delete-btn']")).click();
        assertFalse(driver.getPageSource().contains(title));
    }

    @Test
    void tc14_searchFindsMatchingNote() {
        String title = unique("Findme");
        addNote(title, "searchable");
        open("/");
        driver.findElement(By.id("search-input")).sendKeys(title);
        driver.findElement(By.id("search-btn")).click();
        assertTrue(driver.getPageSource().contains(title));
        assertEquals("Total notes: 1", driver.findElement(By.id("note-count")).getText());
    }

    @Test
    void tc15_searchWithNoMatchShowsEmptyMessage() {
        open("/");
        driver.findElement(By.id("search-input")).sendKeys("zzz-no-such-note-" + System.nanoTime());
        driver.findElement(By.id("search-btn")).click();
        assertEquals("No notes found.", driver.findElement(By.id("empty-msg")).getText());
    }

    @Test
    void tc16_noteCountIncreasesAfterAdd() {
        open("/");
        int before = Integer.parseInt(driver.findElement(By.id("note-count")).getText().replaceAll("\\D+", ""));
        addNote(unique("Count"), "counting");
        int after = Integer.parseInt(driver.findElement(By.id("note-count")).getText().replaceAll("\\D+", ""));
        assertEquals(before + 1, after);
    }

    @Test
    void tc17_htmlIsEscapedInNotes() {
        String title = unique("XSS");
        addNote(title, "<b>bold</b>");
        String text = driver.findElement(By.xpath("//div[@class='note'][.//h3[text()='" + title + "']]//p")).getText();
        assertEquals("<b>bold</b>", text);
    }

    @Test
    void tc18_healthEndpointReturnsOk() {
        open("/health");
        assertTrue(driver.getPageSource().contains("\"status\":\"ok\""));
    }

    @Test
    void tc19_unknownNoteEditReturnsNotFoundMessage() {
        open("/edit/99999999");
        assertEquals("Note not found.", driver.findElement(By.id("error-msg")).getText());
    }
}