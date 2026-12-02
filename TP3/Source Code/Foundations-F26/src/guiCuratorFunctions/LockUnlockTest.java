package guiCuratorFunctions;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import entityClasses.Experience;
import entityClasses.ExperiencesList;
import applicationMain.FoundationsMain;
import database.Database;

@TestInstance(Lifecycle.PER_CLASS)
class LockUnlockTest {
	
	/******
	 * This is an example LessonsLearned object on which tests will be performed.
	 */
	LessonsLearned testLesson = new LessonsLearned();
	//Database theDatabase = new Database();
	int testId = -1;
	
	/******
	 * This is an example Experience object on which tests will be performed.
	 */
	Experience testExperience = new Experience();
	int testExpId = -1;

	// The lock actions save through the application's shared database, which is
	// only connected when the JavaFX application starts. The tests connect it to
	// this separate folder so they never touch the regular TP3 data.
	private static final Path TEST_HOME =
			Path.of("target", "lockunlock-test-home").toAbsolutePath();

	// Restored after the tests so later code sees the original home folder
	private String originalUserHome;

	
	/******
	 * <p> Setup: setUp1() </p>
	 * 
	 * <p> Description: Populates test data into test objects. </p>
	 * 
	 * @throws Exception
	 */
	@BeforeAll
	void setUp1() throws Exception {
		// H2 places "~/FoundationDatabaseTP3" in user.home, so pointing user.home at
		// the test folder keeps the shared connection away from the real database
		originalUserHome = System.getProperty("user.home");
		Files.createDirectories(TEST_HOME);
		System.setProperty("user.home", TEST_HOME.toString());
		FoundationsMain.database.connectToDatabase();

		// Connect to the in-memory database
		//theDatabase.connectToDatabase();
				
		testLesson.setTitle("Starting Title");
		testLesson.setAuthor("Author");
		testLesson.setCategory("Starting Category");
		testLesson.setProblemDescription("Starting Problem");
		testLesson.setSolution("Starting Solution");
		//theDatabase.createLesson(testLesson);
		//LessonsLearnedList list = theDatabase.getAllLessonsForContributor("Author");
		//testLesson = list.get(0);
		//testId = testLesson.getLessonId();
		
		testExperience = new Experience(4, testId, "Author", 0.0, "Starting What", "Starting How",
				"Starting Effort", false, false, false, false);
	}
	
	/******
	 * <p> Setup: setUp2() </p>
	 * 
	 * <p> Description: Unlocks test objects. </p>
	 * 
	 * @throws Exception
	 */
	@BeforeEach
	void setUp2() throws Exception {
		testLesson.setLocked(false);
		testLesson.setTitleLocked(false);
		testLesson.setCategoryLocked(false);
		testLesson.setProblemDescriptionLocked(false);
		testLesson.setSolutionLocked(false);
		testExperience.lockUnlockTime(false);
		testExperience.lockUnlockWhat(false);
		testExperience.lockUnlockHow(false);
		testExperience.lockUnlockEffort(false);
	}
	
	/******
	 * <p> Teardown: tearDown() </p>
	 * 
	 * <p> Description: Cleans test objects from the database. </p>
	 * 
	 * @throws Exception
	 */
	@AfterAll
	void tearDown1() throws Exception {
		// Leaves the shared database unconnected again, as it was before the tests
		FoundationsMain.database.closeConnection();
		if (originalUserHome != null) {
			System.setProperty("user.home", originalUserHome);
		}

		//theDatabase.deleteLesson(testId);
	}
	
	/******
	 * <p> Test: lessonTest01 </p>
	 * 
	 * <p> Description: Tests that modifying the title is impossible when the title is locked. </p>
	 */
	@Test
	void lessonTest01() {
		// Lock title field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "title");
		
		// Try to set the title
		try {
			testLesson.setTitle("Test 1 Title");
			// If this does not throw an exception, fail the test
			fail("Setting title should not be possible");
		}
		catch (IllegalStateException e) {
			// If the IllegalStateException was thrown, the test passed
			assertEquals(e.getMessage(), "Title field is locked and cannot be modified.");
		}
	}
	
	/******
	 * <p> Test: lessonTest02 </p>
	 * 
	 * <p> Description: Tests that locking the title does not affect the ability to modify other
	 * fields. </p>
	 */
	@Test
	void lessonTest02() {
		// Lock the title field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "title");
		
		// Try to set the unlocked fields
		try {
			testLesson.setCategory("Test 2 Category");
			testLesson.setProblemDescription("Test 2 Problem Description");
			testLesson.setSolution("Test 2 Solution");
			// Check if the fields were updated
			assertEquals(testLesson.getCategory() + "; " + testLesson.getProblemDescription()
				+ "; " + testLesson.getSolution(), "Test 2 Category; Test 2 Problem Description; "
				+ "Test 2 Solution");
		}
		// If the fields were not updated due to an IllegalArgumentException, fail the test
		catch (IllegalStateException e) {
			fail("This is a valid test case");
		}
	}
	
	/******
	 * <p> Test: lessonTest03 </p>
	 * 
	 * <p> Description: Tests that modifying the category is impossible when the category is
	 * locked. </p>
	 */
	@Test
	void lessonTest03() {
		// Lock category field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "category");
		
		// Try to set the category
		try {
			testLesson.setCategory("Test 3 Category");
			// If this does not throw an exception, fail the test
			fail("Setting category should not be possible");
		}
		catch (IllegalStateException e) {
			// If the IllegalStateException was thrown, the test passed
			assertEquals(e.getMessage(), "Category field is locked and cannot be modified.");
		}
	}
	
	/******
	 * <p> Test: lessonTest04 </p>
	 * 
	 * <p> Description: Tests that locking the category does not affect the ability to modify other
	 * fields. </p>
	 */
	@Test
	void lessonTest04() {
		// Lock the category field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "category");
		
		// Try to set the unlocked fields
		try {
			testLesson.setTitle("Test 4 Title");
			testLesson.setProblemDescription("Test 4 Problem Description");
			testLesson.setSolution("Test 4 Solution");
			// Check if the fields were updated
			assertEquals(testLesson.getTitle() + "; " + testLesson.getProblemDescription()
				+ "; " + testLesson.getSolution(), "Test 4 Title; Test 4 Problem Description; "
				+ "Test 4 Solution");
		}
		// If the fields were not updated due to an IllegalArgumentException, fail the test
		catch (IllegalStateException e) {
			fail("This is a valid test case");
		}
	}
	
	/******
	 * <p> Test: lessonTest05 </p>
	 * 
	 * <p> Description: Tests that modifying the problem description is impossible when the problem
	 * description is locked. </p>
	 */
	@Test
	void lessonTest05() {
		// Lock problem description field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "problem");
		
		// Try to set the problem description
		try {
			testLesson.setProblemDescription("Test 5 Problem Description");
			// If this does not throw an exception, fail the test
			fail("Setting problem description should not be possible");
		}
		catch (IllegalStateException e) {
			// If the IllegalStateException was thrown, the test passed
			assertEquals(e.getMessage(), "Problem Description field is locked and cannot be "
					+ "modified.");
		}
	}
	
	/******
	 * <p> Test: lessonTest06 </p>
	 * 
	 * <p> Description: Tests that locking the problem description does not affect the ability to
	 * modify other fields. </p>
	 */
	@Test
	void lessonTest06() {
		// Lock the problem description field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "problem");
		
		// Try to set the unlocked fields
		try {
			testLesson.setTitle("Test 6 Title");
			testLesson.setCategory("Test 6 Category");
			testLesson.setSolution("Test 6 Solution");
			// Check if the fields were updated
			assertEquals(testLesson.getTitle() + "; " + testLesson.getCategory() + "; "
				+ testLesson.getSolution(), "Test 6 Title; Test 6 Category; Test 6 Solution");
		}
		// If the fields were not updated due to an IllegalArgumentException, fail the test
		catch (IllegalStateException e) {
			fail("This is a valid test case");
		}
	}
	
	/******
	 * <p> Test: lessonTest07 </p>
	 * 
	 * <p> Description: Tests that modifying the solution is impossible when the solution is
	 * locked. </p>
	 */
	@Test
	void lessonTest07() {
		// Lock solution field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "solution");
		
		// Try to set the solution
		try {
			testLesson.setSolution("Test 7 Solution");
			// If this does not throw an exception, fail the test
			fail("Setting solution should not be possible");
		}
		catch (IllegalStateException e) {
			// If the IllegalStateException was thrown, the test passed
			assertEquals(e.getMessage(), "Solution field is locked and cannot be modified.");
		}
	}
	
	/******
	 * <p> Test: lessonTest08 </p>
	 * 
	 * <p> Description: Tests that locking the solution does not affect the ability to modify other
	 * fields. </p>
	 */
	@Test
	void lessonTest08() {
		// Lock the solution field
		ControllerCuratorFunctions.handleLockUnlockLesson(testLesson, "solution");
		
		// Try to set the unlocked fields
		try {
			testLesson.setTitle("Test 8 Title");
			testLesson.setCategory("Test 8 Category");
			testLesson.setProblemDescription("Test 8 Problem Description");
			// Check if the fields were updated
			assertEquals(testLesson.getTitle() + "; " + testLesson.getCategory() + "; "
				+ testLesson.getProblemDescription(), "Test 8 Title; Test 8 Category; Test 8 "
				+ "Problem Description");
		}
		// If the fields were not updated due to an IllegalArgumentException, fail the test
		catch (IllegalStateException e) {
			fail("This is a valid test case");
		}
	}
	
	/******
	 * <p> Test: lessonTest09 </p>
	 * 
	 * <p> Description: Tests that if the lesson is unlocked, all fields can be updated </p>
	 */
	@Test
	void lessonTtest09() {
		// The lesson should default to unlocked. Try to set all four fields
		try {
			testLesson.setTitle("Test 9 Title");
			testLesson.setCategory("Test 9 Category");
			testLesson.setProblemDescription("Test 9 Problem Description");
			testLesson.setSolution("Test 9 Solution");
			// Check if the fields were updated
			assertEquals(testLesson.getTitle() + "; " + testLesson.getCategory() +"; "
				+ testLesson.getProblemDescription() + "; " + testLesson.getSolution(),
				"Test 9 Title; Test 9 Category; Test 9 Problem Description; Test 9 Solution");
		}
		catch (IllegalStateException e) {
			fail("This is a valid test case");
		}
	}
	
	/******
	 * <p> Test: experienceTest01 </p>
	 * 
	 * <p> Description: Tests that modifying any field is impossible when the entire experience is
	 * locked. </p>
	 */
	@Test
	void experienceTest01() {
		// Lock all fields using setLocked
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "experience");
		
		// Try to set the fields
		testExperience.setTimeSpentHours(1.0);
		assertNotEquals(testExperience.getTime(), 1.0);
		testExperience.setWhatWasDone("Test 1 What");
		assertNotEquals(testExperience.getWhat(), "Test 1 What");
		testExperience.setHowItWasDone("Test 1 How");
		assertNotEquals(testExperience.getHow(), "Test 1 How");
		testExperience.setTeamEffort("Test 1 Effort");
		assertNotEquals(testExperience.getEffort(), "Test 1 Effort");
	}
	
	/******
	 * <p> Test: experienceTest02 </p>
	 * 
	 * <p> Description: Tests that modifying the time is impossible when the time is locked. </p>
	 */
	@Test
	void eperienceTest02() {
		// Lock time field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "time");
		
		// Try to set the time
		testExperience.setTimeSpentHours(2.0);
		assertNotEquals(testExperience.getTime(), 2.0);
	}
	
	/******
	 * <p> Test: experienceTest03 </p>
	 * 
	 * <p> Description: Tests that locking the time does not affect the ability to modify other
	 * fields. </p>
	 */
	@Test
	void experienceTest03() {
		// Lock the time field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "time");
		
		// Try to set the unlocked fields
		testExperience.setWhatWasDone("Test 3 What");
		assertEquals(testExperience.getWhat(), "Test 3 What");
		testExperience.setHowItWasDone("Test 3 How");
		assertEquals(testExperience.getHow(), "Test 3 How");
		testExperience.setTeamEffort("Test 3 Effort");
		assertEquals(testExperience.getEffort(), "Test 3 Effort");
		
	}
	
	/******
	 * <p> Test: experienceTest04 </p>
	 * 
	 * <p> Description: Tests that modifying what was done is impossible when the what field is
	 * locked. </p>
	 */
	@Test
	void eperienceTest04() {
		// Lock what field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "what");
		
		// Try to set the what field
		testExperience.setWhatWasDone("Test 4 What");
		assertNotEquals(testExperience.getWhat(), "Test 4 What");
	}
	
	/******
	 * <p> Test: experienceTest05 </p>
	 * 
	 * <p> Description: Tests that locking what was done does not affect the ability to modify other
	 * fields. </p>
	 */
	@Test
	void experienceTest05() {
		// Lock the what field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "what");
		
		// Try to set the unlocked fields
		testExperience.setTimeSpentHours(5.0);
		assertEquals(testExperience.getTime(), 5.0);
		testExperience.setHowItWasDone("Test 5 How");
		assertEquals(testExperience.getHow(), "Test 5 How");
		testExperience.setTeamEffort("Test 5 Effort");
		assertEquals(testExperience.getEffort(), "Test 5 Effort");
		
	}
	
	/******
	 * <p> Test: experienceTest06 </p>
	 * 
	 * <p> Description: Tests that modifying how it was done is impossible when the what field is
	 * locked. </p>
	 */
	@Test
	void experienceTest06() {
		// Lock how field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "how");
		
		// Try to set the how field
		testExperience.setHowItWasDone("Test 6 How");
		assertNotEquals(testExperience.getHow(), "Test 6 How");
	}
	
	/******
	 * <p> Test: experienceTest07 </p>
	 * 
	 * <p> Description: Tests that locking how it was done does not affect the ability to modify other
	 * fields. </p>
	 */
	@Test
	void experienceTest07() {
		// Lock the how field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "how");
		
		// Try to set the unlocked fields
		testExperience.setTimeSpentHours(7.0);
		assertEquals(testExperience.getTime(), 7.0);
		testExperience.setWhatWasDone("Test 7 What");
		assertEquals(testExperience.getWhat(), "Test 7 What");
		testExperience.setTeamEffort("Test 7 Effort");
		assertEquals(testExperience.getEffort(), "Test 7 Effort");
		
	}
	
	/******
	 * <p> Test: experienceTest08 </p>
	 * 
	 * <p> Description: Tests that modifying team effort is impossible when the effort field is
	 * locked. </p>
	 */
	@Test
	void experienceTest08() {
		// Lock effort field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "effort");
		
		// Try to set the effort field
		testExperience.setTeamEffort("Test 8 Effort");
		assertNotEquals(testExperience.getEffort(), "Test 6 Effort");
	}
	
	/******
	 * <p> Test: experienceTest09 </p>
	 * 
	 * <p> Description: Tests that locking team effort does not affect the ability to modify other
	 * fields. </p>
	 */
	@Test
	void experienceTest09() {
		// Lock the effort field
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "effort");
		
		// Try to set the unlocked fields
		testExperience.setTimeSpentHours(9.0);
		assertEquals(testExperience.getTime(), 9.0);
		testExperience.setWhatWasDone("Test 9 What");
		assertEquals(testExperience.getWhat(), "Test 9 What");
		testExperience.setHowItWasDone("Test 9 How");
		assertEquals(testExperience.getHow(), "Test 9 How");
		
	}
	
	/******
	 * <p> Test: experienceTest10 </p>
	 * 
	 * <p> Description: Tests that all fields can be modified when the experience as a whole is unlocked.
	 */
	@Test
	void experienceTest10() {
		// Lock and unlock all fields
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "experience");
		ControllerCuratorFunctions.handleLockUnlockExperience(testExperience, "experience");
		
		// Try to set the unlocked fields.
		testExperience.setTimeSpentHours(10.0);
		assertEquals(testExperience.getTime(), 10.0);
		testExperience.setWhatWasDone("Test 10 What");
		assertEquals(testExperience.getWhat(), "Test 10 What");
		testExperience.setHowItWasDone("Test 10 How");
		assertEquals(testExperience.getHow(), "Test 10 How");
		testExperience.setTeamEffort("Test 10 Effort");
		assertEquals(testExperience.getEffort(), "Test 10 Effort");
	}

}
