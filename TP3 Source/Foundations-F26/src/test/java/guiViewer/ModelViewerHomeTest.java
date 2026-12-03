package guiViewer;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import applicationMain.FoundationsMain;
import database.Database;
import entityClasses.Experience;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;

/******
 *
 * <p> Title: ModelViewerHomeTest Class </p>
 *
 * <p> Description: Tests that the Viewer model displays only published lessons
 * and supports partial, case-insensitive searches across Lesson and Experience
 * information. An isolated H2 database protects the regular TP3 data. </p>
 *
 * <p> Copyright: Venus Ho © 2026 </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-11-29 Initial Viewer home model test suite
 *
 */

class ModelViewerHomeTest {

	// Stores the original home folder so it can be restored after testing
	private static String originalUserHome;

	// Stores the original shared database so it can be restored after testing
	private static Database originalDatabase;

	// Keeps all test database files separate from the regular TP3 database
	private static final Path TEST_HOME =
			Path.of("target", "viewer-test-home").toAbsolutePath();

	// Provides the isolated database used by every Viewer test
	private static Database testDatabase;

	// Stores the IDs assigned to the prepared test lessons
	private static int planningLessonId;
	private static int riskLessonId;
	private static int unpublishedLessonId;

	/******
	 *
	 * <p> Method: createIsolatedDatabase() </p>
	 *
	 * <p> Description: Creates a separate TP3 database containing two published
	 * lessons, one unpublished lesson, and one Experience used by the searches. </p>
	 *
	 * @throws Exception when the test folder or database cannot be prepared
	 *
	 */

	@BeforeAll
	static void createIsolatedDatabase() throws Exception {

		// Saves the shared settings before replacing them for the test run
		originalUserHome = System.getProperty("user.home");
		originalDatabase = FoundationsMain.database;

		// Removes information left by an interrupted earlier test run
		Files.createDirectories(TEST_HOME);
		deleteTestDatabaseFiles();
		System.setProperty("user.home", TEST_HOME.toString());

		// Connects the application to the isolated test database
		testDatabase = new Database();
		testDatabase.connectToDatabase();
		FoundationsMain.database = testDatabase;

		// Creates two lessons that Viewers are allowed to find
		LessonsLearned planningLesson = lesson(
				"Planning Smaller Sprint Tasks",
				"Project Planning",
				"alex.contributor",
				"Large sprint tasks often remained unfinished",
				"Break each task into smaller independent goals");
		LessonsLearned riskLesson = lesson(
				"Reducing Risk with Early Reviews",
				"Risk Management",
				"caleb.contributor",
				"Important design problems were discovered too late",
				"Schedule reviews before implementation is complete");

		// Creates one lesson that must remain hidden from every Viewer result
		LessonsLearned unpublishedLesson = lesson(
				"Private Contributor Draft",
				"Internal Notes",
				"venus.contributor",
				"This draft is not ready for the public",
				"Wait for Curator approval");

		// Saves each prepared lesson and records its generated ID
		assertTrue(testDatabase.createLesson(planningLesson));
		assertTrue(testDatabase.createLesson(riskLesson));
		assertTrue(testDatabase.createLesson(unpublishedLesson));
		planningLessonId = planningLesson.getLessonId();
		riskLessonId = riskLesson.getLessonId();
		unpublishedLessonId = unpublishedLesson.getLessonId();

		// Publishes only the two lessons intended for Viewer access
		assertTrue(testDatabase.publishLesson(planningLessonId));
		assertTrue(testDatabase.publishLesson(riskLessonId));

		// Adds searchable Experience information to one published lesson
		Experience experience = new Experience(
				0,
				riskLessonId,
				"alan.contributor",
				2.5,
				"Held a retrospective workshop",
				"Compared design notes before coding",
				"The full team reviewed the risks",
				false,
				false,
				false,
				false);
		assertTrue(testDatabase.createExperience(experience));
	}

	/******
	 *
	 * <p> Method: closeIsolatedDatabase() </p>
	 *
	 * <p> Description: Closes and removes the isolated database, then restores the
	 * shared application settings changed during the Viewer tests. </p>
	 *
	 * @throws Exception when the isolated database files cannot be removed
	 *
	 */

	@AfterAll
	static void closeIsolatedDatabase() throws Exception {

		// Closes the test connection before deleting its files
		if (testDatabase != null) testDatabase.closeConnection();

		// Restores the settings used before the tests started
		FoundationsMain.database = originalDatabase;
		if (originalUserHome != null) {
			System.setProperty("user.home", originalUserHome);
		}

		// Removes only files created inside the isolated test folder
		deleteTestDatabaseFiles();
	}

	/******
	 *
	 * <p> Method: viewer_01_returnsOnlyPublishedLessons() </p>
	 *
	 * <p> Description: Verifies that the Viewer collection contains published
	 * lessons while excluding an unpublished Contributor draft. </p>
	 *
	 */

	@Test
	void viewer_01_returnsOnlyPublishedLessons() {

		// Requests the lessons that the Viewer role is allowed to browse
		LessonsLearnedList lessons = ModelViewerHome.getAllPublishedLessons();

		// Confirms that both published lessons and no private draft were returned
		assertAll(
				() -> assertEquals(2, lessons.size()),
				() -> assertTrue(containsLesson(lessons, planningLessonId)),
				() -> assertTrue(containsLesson(lessons, riskLessonId)),
				() -> assertFalse(containsLesson(lessons, unpublishedLessonId)));
	}

	/******
	 *
	 * <p> Method: viewer_02_searchesPartialLessonKeywords() </p>
	 *
	 * <p> Description: Verifies that a Viewer can use partial and mixed-case text
	 * from the title, category, author, problem, solution, or Lesson ID. </p>
	 *
	 */

	@Test
	void viewer_02_searchesPartialLessonKeywords() {

		// Runs searches without requiring the complete field value
		LessonsLearnedList titleMatches =
				ModelViewerHome.searchPublishedLessons("sPrInT");
		LessonsLearnedList categoryMatches =
				ModelViewerHome.searchPublishedLessons("risk man");
		LessonsLearnedList authorMatches =
				ModelViewerHome.searchPublishedLessons("caleb");
		LessonsLearnedList problemMatches =
				ModelViewerHome.searchPublishedLessons("unfinished");
		LessonsLearnedList solutionMatches =
				ModelViewerHome.searchPublishedLessons("implementation");
		LessonsLearnedList idMatches = ModelViewerHome.searchPublishedLessons(
				String.valueOf(planningLessonId));

		// Each keyword should locate its corresponding published lesson
		assertAll(
				() -> assertEquals(planningLessonId, onlyLessonId(titleMatches)),
				() -> assertEquals(riskLessonId, onlyLessonId(categoryMatches)),
				() -> assertEquals(riskLessonId, onlyLessonId(authorMatches)),
				() -> assertEquals(planningLessonId, onlyLessonId(problemMatches)),
				() -> assertEquals(riskLessonId, onlyLessonId(solutionMatches)),
				() -> assertEquals(planningLessonId, onlyLessonId(idMatches)));
	}

	/******
	 *
	 * <p> Method: viewer_03_searchesExperienceKeywords() </p>
	 *
	 * <p> Description: Verifies that Experience details can locate their associated
	 * published lesson without displaying Experience records as separate lessons. </p>
	 *
	 */

	@Test
	void viewer_03_searchesExperienceKeywords() {

		// Searches using a word stored only in the prepared Experience
		LessonsLearnedList matches =
				ModelViewerHome.searchPublishedLessons("retrospective");

		// The Experience keyword should return its one associated lesson
		assertAll(
				() -> assertEquals(1, matches.size()),
				() -> assertEquals(riskLessonId, onlyLessonId(matches)));
	}

	/******
	 *
	 * <p> Method: viewer_04_handlesBlankAndMissingSearchText() </p>
	 *
	 * <p> Description: Verifies that blank or missing search text returns every
	 * published lesson instead of returning an error or private lesson. </p>
	 *
	 */

	@Test
	void viewer_04_handlesBlankAndMissingSearchText() {

		// Blank and null values should behave like an unfiltered Viewer page
		LessonsLearnedList blankMatches =
				ModelViewerHome.searchPublishedLessons("   ");
		LessonsLearnedList nullMatches =
				ModelViewerHome.searchPublishedLessons(null);

		// Both searches should return only the two published lessons
		assertAll(
				() -> assertEquals(2, blankMatches.size()),
				() -> assertEquals(2, nullMatches.size()),
				() -> assertFalse(containsLesson(blankMatches, unpublishedLessonId)),
				() -> assertFalse(containsLesson(nullMatches, unpublishedLessonId)));
	}

	/******
	 *
	 * <p> Method: viewer_05_blocksDirectAccessToUnpublishedLesson() </p>
	 *
	 * <p> Description: Verifies that requesting a lesson by ID still prevents a
	 * Viewer from opening an unpublished Contributor draft. </p>
	 *
	 */

	@Test
	void viewer_05_blocksDirectAccessToUnpublishedLesson() {

		// Requests one published and one unpublished lesson directly by ID
		LessonsLearned publishedLesson =
				ModelViewerHome.getPublishedLessonById(planningLessonId);
		LessonsLearned unpublishedLesson =
				ModelViewerHome.getPublishedLessonById(unpublishedLessonId);

		// Direct access should follow the same publication rule as search results
		assertAll(
				() -> assertNotNull(publishedLesson),
				() -> assertEquals(planningLessonId, publishedLesson.getLessonId()),
				() -> assertNull(unpublishedLesson));
	}

	/******
	 *
	 * <p> Method: lesson() </p>
	 *
	 * <p> Description: Creates a valid unpublished lesson for the isolated Viewer
	 * database. </p>
	 *
	 * @param title lesson title
	 * @param category lesson category
	 * @param author Contributor username
	 * @param problem lesson problem description
	 * @param solution lesson solution
	 * @return prepared unpublished lesson
	 *
	 */

	private static LessonsLearned lesson(
			String title,
			String category,
			String author,
			String problem,
			String solution) {

		return new LessonsLearned(
				0,
				title,
				category,
				author,
				problem,
				solution,
				0.0);
	}

	/******
	 *
	 * <p> Method: containsLesson() </p>
	 *
	 * <p> Description: Checks whether a lesson collection contains the specified
	 * Lesson ID. </p>
	 *
	 * @param lessons collection being checked
	 * @param lessonId Lesson ID being located
	 * @return true when the collection contains the Lesson ID
	 *
	 */

	private static boolean containsLesson(
			LessonsLearnedList lessons,
			int lessonId) {

		return lessons.getLessons().stream()
				.anyMatch(lesson -> lesson.getLessonId() == lessonId);
	}

	/******
	 *
	 * <p> Method: onlyLessonId() </p>
	 *
	 * <p> Description: Returns the ID from a collection expected to contain one
	 * lesson. </p>
	 *
	 * @param lessons collection containing one lesson
	 * @return ID of the only lesson in the collection
	 *
	 */

	private static int onlyLessonId(LessonsLearnedList lessons) {

		assertEquals(1, lessons.size());
		return lessons.getLessons().get(0).getLessonId();
	}

	/******
	 *
	 * <p> Method: deleteTestDatabaseFiles() </p>
	 *
	 * <p> Description: Deletes only the TP3 database files stored in the isolated
	 * Viewer test folder. </p>
	 *
	 * @throws IOException when one of the test files cannot be removed
	 *
	 */

	private static void deleteTestDatabaseFiles() throws IOException {

		Files.deleteIfExists(TEST_HOME.resolve("FoundationDatabaseTP3.mv.db"));
		Files.deleteIfExists(TEST_HOME.resolve("FoundationDatabaseTP3.trace.db"));
		Files.deleteIfExists(TEST_HOME.resolve("FoundationDatabaseTP3.lock.db"));
	}
}
