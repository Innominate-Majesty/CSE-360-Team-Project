package guiCurator;

import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import guiCuratorFunctions.ControllerCuratorFunctions;
import guiUpdateLesson.ControllerUpdateLesson;

/*******
 * <p> Title: ControllerCuratorHome Class. </p>
 * 
 * <p> Description: The Java/FX-based Curator Home Page.  This class provides the controller
 * actions basic on the user's use of the JavaFX GUI widgets defined by the View class.
 * 
 * This page is a stub for establish future roles for the application.
 * 
 * The class has been written assuming that the View or the Model are the only class methods that
 * can invoke these methods.  This is why each has been declared at "protected".  Do not change any
 * of these methods to public.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 * 
 * @version 1.00		2025-08-17 Initial version
 * @version 1.01		2025-09-16 Update Javadoc documentation *  
 * 
 * @version 2.0			2026-10-22 Refactored Role 2 to Curator
 * 
 * @version 2.1			2026-11-17 Added lesson publication behavior
 * @version 2.2			2026-11-29 Simplified the Curator lesson search behavior
 */

public class ControllerCuratorHome {
	
	/*-*******************************************************************************************

	User Interface Actions for this page
	
	This controller is not a class that gets instantiated.  Rather, it is a collection of protected
	static methods that can be called by the View (which is a singleton instantiated object) and 
	the Model is often just a stub, or will be a singleton instantiated object.
	
	 */
	
	// Stores the search text currently applied to the lesson list
	private static String currentQuery = "";

	/**
	 * Default constructor is not used.
	 */
	public ControllerCuratorHome() {
	}

	/******
	 *
	 * <p> Method: performRefreshLessons() </p>
	 *
	 * <p> Description: Loads every lesson from the Curator model and refreshes the
	 * review list displayed by the View. </p>
	 *
	 */
	protected static void performRefreshLessons() {

		// Loads every lesson, then keeps only the ones matching the current search
		LessonsLearnedList allLessons = ModelCuratorHome.getAllLessons();
		LessonsLearnedList matches = ModelCuratorHome.searchLessons(allLessons, currentQuery);
		ViewCuratorHome.displayLessons(matches);

		if (allLessons.isEmpty()) {

			// The empty message is already displayed inside the lesson list
			ViewCuratorHome.showStatus("", false);

		} else if (!currentQuery.isEmpty()) {

			// A search is active, so report how many lessons matched
			if (matches.isEmpty()) {
				// The empty message is already displayed inside the lesson list
				ViewCuratorHome.showStatus("", false);
			} else {
				ViewCuratorHome.showStatus(
						matches.size()
								+ (matches.size() == 1 ? " lesson matches \"" : " lessons match \"")
								+ currentQuery + "\".", false);
			}

		} else {

			// No additional status message is needed when all lessons are displayed
			ViewCuratorHome.showStatus("", false);
		}
	}
	
	/******
	 *
	 * <p> Method: performSearch() </p>
	 *
	 * <p> Description: Filters the lesson list using the Curator's search text. </p>
	 *
	 * @param query specifies the search text entered by the Curator
	 *
	 */
	protected static void performSearch(String query) {
		currentQuery = query == null ? "" : query.trim();
		performRefreshLessons();
	}
	
	/******
	 *
	 * <p> Method: performClearSearch() </p>
	 *
	 * <p> Description: Clears the search text and shows every lesson again. </p>
	 *
	 */
	protected static void performClearSearch() {
		ViewCuratorHome.clearSearchField();
		performSearch("");
	}
	
	/******
	 *
	 * <p> Method: performSelectLesson() </p>
	 *
	 * <p> Description: Stores the lesson selected by the Curator and updates the
	 * publication action displayed by the View. </p>
	 *
	 * @param lesson specifies the lesson selected for review
	 *
	 */
	protected static void performSelectLesson(LessonsLearned lesson) {
		ViewCuratorHome.setSelectedLesson(lesson);
	}

	/**********
     * <p> Method: handleOpenCuratorFunctions() </p>
     * 
     * <p> Description: Delegates the selected lesson to the Curator Functions MVC
     * package and connects its Update and Delete callbacks. </p>
     * 
     * @param lesson lesson selected from Contributor Home
     * 
     */
    protected static void handleOpenCuratorFunctions() {
        LessonsLearned lesson = ViewCuratorHome.getSelectedLesson();

		if (lesson == null) return;
        int lessonId = lesson.getLessonId();
		ControllerCuratorFunctions.displayLessonDetails(
				ViewCuratorHome.theStage,
				ViewCuratorHome.theUser,
				lesson.getLessonId(),
				() -> openUpdateLesson(lessonId),
				ControllerCuratorHome::performRefreshLessons,
				() -> reopenLessonDetails(lessonId));
    }
    
    /**********
     * <p> Method: openUpdateLesson() </p>
     * 
     * <p> Description: Opens the Update Lesson MVC package and returns to Lesson
     * Details when the curator cancels the update. </p>
     * 
     * @param lessonId unique identifier of the selected lesson
     * 
     */
    private static void openUpdateLesson(int lessonId) {
        ControllerUpdateLesson.displayUpdateLesson(
                ViewCuratorHome.theStage,
                ViewCuratorHome.theUser,
                lessonId,
                ControllerCuratorHome::performRefreshLessons,
                () -> reopenLessonDetails(lessonId));
    }
    
    /**********
     * <p> Method: reopenLessonDetails() </p>
     * 
     * <p> Description: Reloads and displays a lesson after the Update form closes. </p>
     * 
     * @param lessonId unique identifier of the lesson to reload
     * 
     */
	private static void reopenLessonDetails(int lessonId) {
		LessonsLearned lesson = ModelCuratorHome.getLessonById(lessonId);
		if (lesson != null) {
			ViewCuratorHome.setSelectedLesson(lesson);
			performRefreshLessons();
			handleOpenCuratorFunctions();
		}
	}

	/**********
	 * <p> Method: performUpdate() </p>
	 * 
	 * <p> Description: This method directs the user to the User Update Page so the user can change
	 * the user account attributes. </p>
	 * 
	 */
	protected static void performUpdate () {
		guiUserUpdate.ViewUserUpdate.displayUserUpdate(ViewCuratorHome.theStage, ViewCuratorHome.theUser);
	}	

	/**********
	 * <p> Method: performLogout() </p>
	 * 
	 * <p> Description: This method logs out the current user and proceeds to the normal login
	 * page where existing users can log in or potential new users with a invitation code can
	 * start the process of setting up an account. </p>
	 * 
	 */
	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewCuratorHome.theStage);
	}
	
	/**********
	 * <p> Method: performQuit() </p>
	 * 
	 * <p> Description: This method terminates the execution of the program.  It leaves the
	 * database in a state where the normal login page will be displayed when the application is
	 * restarted.</p>
	 * 
	 */	
	protected static void performQuit() {
		System.exit(0);
	}
}
