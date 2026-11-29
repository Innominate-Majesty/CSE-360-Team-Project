package guiExperience;

import database.Database;
import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.User;

/*******
 *
 * <p> Title: ModelExperience Class. </p>
 *
 * <p> Description: The Experience Model. This class verifies contributor-owned
 * lessons and provides the Experience data operations required by the Experience
 * View and Controller. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
	 * @version 1.0         2026-10-23 Initial version after MVC refactoring
	 * @version 1.1         2026-11-29 Added role-aware Experience creation access
 *
 */

public class ModelExperience {

	// Provides access to the shared application database
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/******
	 *
	 * <p> Constructor: ModelExperience() </p>
	 *
	 * <p> Description: Creates the Experience Model. Its operations are static,
	 * so the application does not need to instantiate this class. </p>
	 *
	 */
	public ModelExperience() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: getContributorLessonById() </p>
	 *
	 * <p> Description: Retrieves a lesson only when it belongs to the specified
	 * contributor. </p>
	 *
	 * @param lessonId unique identifier of the requested lesson
	 * @param author username identifying the active contributor
	 * @return contributor-owned lesson, or null when it is unavailable
	 *
	 */
	protected static LessonsLearned getContributorLessonById(
			int lessonId,
			String author) {
		LessonsLearned lesson = theDatabase.getLessonById(lessonId);
		if (lesson == null || author == null || !author.equals(lesson.getAuthor())) {
			return null;
		}
		return lesson;
	}

	/******
	 *
	 * <p> Method: getLessonForExperience() </p>
	 *
	 * <p> Description: Retrieves a Lesson when the active user may add an
	 * Experience. Curators may add to any Lesson, while Contributors may add only
	 * to Lessons they own. </p>
	 *
	 * @param lessonId unique identifier of the requested Lesson
	 * @param user active user requesting Experience creation
	 * @return accessible Lesson, or null when the request is not permitted
	 *
	 */
	protected static LessonsLearned getLessonForExperience(int lessonId, User user) {
		if (user == null) return null;

		LessonsLearned lesson = theDatabase.getLessonById(lessonId);
		if (lesson == null) return null;

		// Allows a Curator to add Experience information to any Lesson
		if (user.getNewCurator()) return lesson;

		// Allows a Contributor to add Experience information only to an owned Lesson
		if (user.getNewContributor()
				&& user.getUserName() != null
				&& user.getUserName().equals(lesson.getAuthor())) {
			return lesson;
		}

		return null;
	}

	/******
	 *
	 * <p> Method: createExperience() </p>
	 *
	 * <p> Description: Persists a new Experience associated with an existing
	 * contributor-owned lesson. </p>
	 *
	 * @param experience Experience entity being created
	 * @return true when the Experience is stored successfully
	 *
	 */
	protected static boolean createExperience(Experience experience) {
		return theDatabase.createExperience(experience);
	}

	/******
	 *
	 * <p> Method: getExperiencesForLesson() </p>
	 *
	 * <p> Description: Retrieves every Experience associated with a lesson for
	 * future Experience-history presentation. </p>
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
	 * <p> Method: getExperienceById() </p>
	 *
	 * <p> Description: Retrieves one Experience using its unique database ID. </p>
	 *
	 * @param experienceId unique identifier of the requested Experience
	 * @return matching Experience, or null when it does not exist
	 *
	 */
	protected static Experience getExperienceById(int experienceId) {
		return theDatabase.getExperienceById(experienceId);
	}

	/******
	 *
	 * <p> Method: updateExperience() </p>
	 *
	 * <p> Description: Persists permitted changes to an existing Experience while
	 * retaining the locking foundation for TP3. </p>
	 *
	 * @param experience Experience entity containing updated information
	 * @return true when the Experience is updated successfully
	 *
	 */
	protected static boolean updateExperience(Experience experience) {
		return theDatabase.updateExperience(experience);
	}

	/******
	 *
	 * <p> Method: deleteExperience() </p>
	 *
	 * <p> Description: Permanently deletes one Experience using its unique ID. </p>
	 *
	 * @param experienceId unique identifier of the Experience being deleted
	 * @return true when the Experience is deleted successfully
	 *
	 */
	protected static boolean deleteExperience(int experienceId) {
		return theDatabase.deleteExperience(experienceId);
	}
}
