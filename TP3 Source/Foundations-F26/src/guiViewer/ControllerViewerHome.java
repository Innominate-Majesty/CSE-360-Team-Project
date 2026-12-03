package guiViewer;

import java.util.List;

import aiServices.SearchSuggestionService;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import javafx.application.Platform;

/******
 *
 * <p> Title: ControllerViewerHome Class. </p>
 *
 * <p> Description: Handles the lesson, account, and session actions available
 * from the Viewer Home page. This class connects published lesson retrieval,
 * partial searching, and read-only lesson details to the Viewer interface. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-11-14 Initial Viewer Home page version
 * @version 1.1 2026-11-25 Added published lesson and search actions
 *
 */

public class ControllerViewerHome {

	// Stores the newest suggestion request so older responses can be ignored
	private static int suggestionRequestId = 0;

	/******
	 *
	 * <p> Constructor: ControllerViewerHome() </p>
	 *
	 * <p> Description: Creates the Viewer Home controller. The controller uses
	 * static operations, so the application does not need to instantiate it. </p>
	 *
	 */

	public ControllerViewerHome() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: loadPublishedLessons() </p>
	 *
	 * <p> Description: Retrieves every published lesson and asks the Viewer page
	 * to display the available lesson cards. </p>
	 *
	 */

	protected static void loadPublishedLessons() {

		// Retrieves every lesson that Viewers are allowed to access
		LessonsLearnedList lessons = ModelViewerHome.getAllPublishedLessons();

		// Displays the complete published lesson collection
		ViewViewerHome.displayPublishedLessons(lessons);

		// Suggests searches using only lessons available to Viewers
		requestSuggestions("", lessons);
	}

	/******
	 *
	 * <p> Method: performSearch() </p>
	 *
	 * <p> Description: Searches the published lesson collection using the entered
	 * title, keyword, category, author, or lesson ID. An empty search restores the
	 * complete published lesson list. </p>
	 *
	 * @param query search text entered by the Viewer
	 *
	 */

	protected static void performSearch(String query) {

		// Restores every published lesson when the search is empty
		if (query == null || query.trim().isEmpty()) {
			loadPublishedLessons();
			return;
		}

		// Retrieves the published lessons matching the partial search text
		LessonsLearnedList matches =
				ModelViewerHome.searchPublishedLessons(query);

		// Displays the matching lesson cards and search-result heading
		ViewViewerHome.displaySearchResults(matches, query.trim());

		// Updates suggestions using the current search and published lesson collection
		requestSuggestions(query.trim(), ModelViewerHome.getAllPublishedLessons());
	}

	/******
	 *
	 * <p> Method: requestSuggestions() </p>
	 *
	 * <p> Description: Requests three search suggestions on a background thread
	 * and displays the newest response without blocking the Viewer page. </p>
	 *
	 * @param query current Viewer search text
	 * @param lessons published lessons available to the Viewer
	 *
	 */
	private static void requestSuggestions(
			String query,
			LessonsLearnedList lessons) {

		// Marks this request as the newest suggestion request
		final int requestId = ++suggestionRequestId;

		// Builds summaries before leaving the JavaFX thread
		final List<String> lessonSummaries =
				ModelViewerHome.getLessonSummaries(lessons);

		// Shows a loading message while the service is working
		ViewViewerHome.showSuggestionsLoading();

		Thread worker = new Thread(() -> {

			// Requests suggestions without blocking the JavaFX thread
			List<String> terms =
					SearchSuggestionService.suggest(query, lessonSummaries);

			// Displays only the newest suggestion response
			Platform.runLater(() -> {
				if (requestId == suggestionRequestId) {
					ViewViewerHome.displaySuggestions(terms);
				}
			});
		}, "viewer-search-suggestions");

		worker.setDaemon(true);
		worker.start();
	}

	/******
	 *
	 * <p> Method: clearSearch() </p>
	 *
	 * <p> Description: Clears the active search and restores every published
	 * lesson on the Viewer Home page. </p>
	 *
	 */

	protected static void clearSearch() {

		// Clears the text currently displayed in the search field
		ViewViewerHome.clearSearchField();

		// Restores every published lesson card
		loadPublishedLessons();
	}

	/******
	 *
	 * <p> Method: openLessonDetails() </p>
	 *
	 * <p> Description: Verifies that the selected lesson is still published and
	 * opens its lesson and Experience information in a read-only details window. </p>
	 *
	 * @param lessonId unique identifier of the selected lesson
	 *
	 */

	protected static void openLessonDetails(int lessonId) {

		// Retrieves the selected lesson only when Viewer access is still available
		LessonsLearned lesson =
				ModelViewerHome.getPublishedLessonById(lessonId);

		// Explains when a selected lesson is no longer available to the Viewer
		if (lesson == null) {
			ViewViewerHome.displayUnavailableLessonMessage();
			loadPublishedLessons();
			return;
		}

		// Retrieves the Experience history associated with the selected lesson
		ExperiencesList experiences =
				ModelViewerHome.getAllExperiencesForLesson(lessonId);

		// Opens the selected lesson in a read-only details window
		ViewViewerHome.displayLessonDetails(lesson, experiences);
	}

	/******
	 *
	 * <p> Method: performUpdate() </p>
	 *
	 * <p> Description: Opens Account Updates for the active Viewer. </p>
	 *
	 */

	protected static void performUpdate() {
		guiUserUpdate.ViewUserUpdate.displayUserUpdate(
				ViewViewerHome.theStage,
				ViewViewerHome.theUser);
	}

	/******
	 *
	 * <p> Method: performLogout() </p>
	 *
	 * <p> Description: Logs out the active Viewer and displays the login page. </p>
	 *
	 */

	protected static void performLogout() {
		guiUserLogin.ViewUserLogin.displayUserLogin(ViewViewerHome.theStage);
	}

	/******
	 *
	 * <p> Method: performQuit() </p>
	 *
	 * <p> Description: Closes the application. </p>
	 *
	 */

	protected static void performQuit() {
		System.exit(0);
	}
}
