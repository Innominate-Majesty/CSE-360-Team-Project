package guiCuratorFunctions;

import database.Database;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.User;

/*******
 *
 * <p> Title: ModelCuratorFunctions Class. </p>
 *
 * <p> Description: The Curator Functions Model. This class retrieves lessons and their Experience
 * history and performs permanent lesson deletion outside of the JavaFX View and Controller. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-10-23 Initial version
 * @version 1.1         2026-11-29 Added Curator-controlled lesson publication
 *
 */

public class ModelCuratorFunctions {

	// Provides access to the shared application database
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/******
	 *
	 * <p> Constructor: ModelCuratorFunctions() </p>
	 *
	 * <p> Description: Creates the Curator Functions Model. Its operations are static,
	 * so the application does not need to instantiate this class. </p>
	 *
	 */
	public ModelCuratorFunctions() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: getLessonById() </p>
	 *
	 * <p> Description: Retrieves a lesson. </p>
	 *
	 * @param lessonId unique identifier of the requested lesson
	 * @return lesson, or null when it is unavailable
	 *
	 */
	protected static LessonsLearned getLessonById(
			int lessonId) {
		LessonsLearned lesson = theDatabase.getLessonById(lessonId);
		if (lesson == null) {
			return null;
		}
		return lesson;
	}

	/******
	 *
	 * <p> Method: getExperiencesForLesson() </p>
	 *
	 * <p> Description: Retrieves every Experience associated with a lesson. </p>
	 *
	 * @param lessonId unique identifier of the associated lesson
	 * @return collection containing the associated Experiences
	 *
	 */
	protected static ExperiencesList getExperiencesForLesson(int lessonId) {
		return theDatabase.getAllExperiencesForLesson(lessonId);
	}
	
	/******
	 *
	 * <p> Method: isStatsVisible() </p>
	 *
	 * <p> Description: Reports whether Contributors can currently see the time and
	 * effort information of a lesson. </p>
	 *
	 * @param lessonId unique identifier of the lesson
	 * @return true when the information is visible to Contributors
	 *
	 */
	protected static boolean isStatsVisible(int lessonId) {
		return theDatabase.isLessonStatsVisible(lessonId);
	}

	/******
	 *
	 * <p> Method: setStatsVisible() </p>
	 *
	 * <p> Description: Verifies the active user's Curator role before changing
	 * whether Contributors can see a lesson's time and effort information. </p>
	 *
	 * @param activeUser user requesting the change
	 * @param lessonId unique identifier of the lesson
	 * @param visible true to show the information to Contributors
	 * @return true when the lesson exists and was updated
	 * @throws SecurityException when the user is not a Curator
	 *
	 */
	protected static boolean setStatsVisible(User activeUser, int lessonId, boolean visible) {
		if (activeUser == null || !activeUser.getNewCurator()) {
			throw new SecurityException(
					"Only a Curator can change time and effort visibility.");
		}
		return theDatabase.setLessonStatsVisible(lessonId, visible);
	}

	/******
	 *
	 * <p> Method: changePublicationStatus() </p>
	 *
	 * <p> Description: Verifies the active Curator before publishing or
	 * unpublishing the selected lesson. </p>
	 *
	 * @param user active user requesting the publication change
	 * @param lessonId unique identifier of the selected lesson
	 * @param published true to publish the lesson; false to unpublish it
	 * @return true when the database record is updated
	 * @throws SecurityException when the active user is not a Curator
	 *
	 */
	protected static boolean changePublicationStatus(
			User user,
			int lessonId,
			boolean published) {
		verifyCurator(user);
		return published
				? theDatabase.publishLesson(lessonId)
				: theDatabase.unpublishLesson(lessonId);
	}

	/******
	 *
	 * <p> Method: verifyCurator() </p>
	 *
	 * <p> Description: Prevents publication changes unless the active user has the
	 * Curator role. </p>
	 *
	 * @param user active user whose Curator role is checked
	 * @throws SecurityException when the user is missing or is not a Curator
	 *
	 */
	private static void verifyCurator(User user) {
		if (user == null || !user.getNewCurator()) {
			throw new SecurityException(
					"Only a Curator can change lesson publication status");
		}
	}

	/******
	 *
	 * <p> Method: deleteLesson() </p>
	 *
	 * <p> Description: Permanently deletes the selected lesson and its associated
	 * Experience records through the shared database. </p>
	 *
	 * @param lessonId unique identifier of the lesson being deleted
	 * @return true when the lesson is deleted successfully
	 *
	 */
	protected static boolean deleteLesson(int lessonId) {
		return theDatabase.deleteLesson(lessonId);
	}
}
