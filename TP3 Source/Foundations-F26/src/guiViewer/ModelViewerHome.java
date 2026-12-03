package guiViewer;

import java.util.ArrayList;
import java.util.List;

import database.Database;
import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;

/******
 *
 * <p> Title: ModelViewerHome Class. </p>
 *
 * <p> Description: Provides the data operations required by the Viewer Home
 * page. This class retrieves published lessons and performs partial keyword
 * searches without exposing unpublished lessons to the Viewer interface. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-11-14 Initial Viewer Home page version
 * @version 1.1 2026-11-25 Added published lesson retrieval and search operations
 *
 */

public class ModelViewerHome {

	// Provides access to the shared application database
	private static Database theDatabase = applicationMain.FoundationsMain.database;

	/******
	 *
	 * <p> Constructor: ModelViewerHome() </p>
	 *
	 * <p> Description: Creates the Viewer Home model. The model operations are
	 * static, so the application does not need to instantiate this class. </p>
	 *
	 */

	public ModelViewerHome() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: getAllPublishedLessons() </p>
	 *
	 * <p> Description: Retrieves every lesson that a Curator has published for
	 * Viewer access. Unpublished lessons are excluded by the database query. </p>
	 *
	 * @return collection containing every published lesson
	 *
	 */

	protected static LessonsLearnedList getAllPublishedLessons() {

		// Retrieves only lessons marked as published in the database
		return theDatabase.getAllPublishedLessons();
	}

	/******
	 *
	 * <p> Method: getLessonSummaries() </p>
	 *
	 * <p> Description: Builds a title and category summary for each published
	 * lesson so search suggestions only use content available to Viewers. </p>
	 *
	 * @param lessons published lessons being summarized
	 * @return one summary string for each published lesson
	 *
	 */

	protected static List<String> getLessonSummaries(LessonsLearnedList lessons) {

		// Stores the published lesson summaries shared with the suggestion service
		List<String> summaries = new ArrayList<>();

		if (lessons == null) {
			return summaries;
		}

		// Combines each published lesson title and category
		for (LessonsLearned lesson : lessons.getLessons()) {
			summaries.add(lesson.getTitle() + " (" + lesson.getCategory() + ")");
		}

		return summaries;
	}

	/******
	 *
	 * <p> Method: getPublishedLessonById() </p>
	 *
	 * <p> Description: Retrieves the lesson associated with the specified ID only
	 * when that lesson is published. This check prevents the Viewer page from
	 * opening an unpublished lesson through its numeric identifier. </p>
	 *
	 * @param lessonId unique identifier of the requested lesson
	 * @return matching published lesson, or null when Viewer access is unavailable
	 *
	 */

	protected static LessonsLearned getPublishedLessonById(int lessonId) {

		// Retrieves the requested lesson from the database
		LessonsLearned lesson = theDatabase.getLessonById(lessonId);

		// Rejects missing and unpublished lessons
		if (lesson == null || !lesson.isPublished()) {
			return null;
		}

		// Returns the published lesson to the Viewer controller
		return lesson;
	}

	/******
	 *
	 * <p> Method: searchPublishedLessons() </p>
	 *
	 * <p> Description: Performs a case-insensitive partial keyword search across
	 * published lesson IDs, titles, categories, authors, problem descriptions,
	 * solutions, and associated Experience information. An empty query returns
	 * every published lesson. </p>
	 *
	 * @param query title, keyword, category, author, or ID entered by the Viewer
	 * @return collection containing every published lesson that matches the query
	 *
	 */

	protected static LessonsLearnedList searchPublishedLessons(String query) {

		// Retrieves the complete collection that Viewers are allowed to access
		LessonsLearnedList publishedLessons = getAllPublishedLessons();

		// Creates the collection for matching published lessons
		LessonsLearnedList matches = new LessonsLearnedList();

		// Normalizes the entered text for case-insensitive comparison
		String normalizedQuery = query == null ? "" : query.trim().toLowerCase();

		// Returns every published lesson when no search text was entered
		if (normalizedQuery.isEmpty()) {
			return publishedLessons;
		}

		// Checks every lesson that the Viewer is allowed to access
		for (LessonsLearned lesson : publishedLessons.getLessons()) {

			// Checks the searchable lesson fields and numeric lesson ID
			boolean lessonMatches =
					containsKeyword(
							String.valueOf(lesson.getLessonId()),
							normalizedQuery)
					|| containsKeyword(
							lesson.getTitle(),
							normalizedQuery)
					|| containsKeyword(
							lesson.getCategory(),
							normalizedQuery)
					|| containsKeyword(
							lesson.getAuthor(),
							normalizedQuery)
					|| containsKeyword(
							lesson.getProblemDescription(),
							normalizedQuery)
					|| containsKeyword(
							lesson.getSolution(),
							normalizedQuery);

			// Retrieves Experiences only when the lesson fields do not match
			if (!lessonMatches) {
				ExperiencesList experiences =
						getAllExperiencesForLesson(lesson.getLessonId());

				// Checks each Experience associated with the published lesson
				for (Experience experience : experiences.getExperiences()) {

					// Checks the searchable Experience fields
					boolean experienceMatches =
							containsKeyword(
									experience.getAuthor(),
									normalizedQuery)
							|| containsKeyword(
									experience.getWhat(),
									normalizedQuery)
							|| containsKeyword(
									experience.getHow(),
									normalizedQuery)
							|| containsKeyword(
									experience.getEffort(),
									normalizedQuery);

					// Stops checking after the first matching Experience
					if (experienceMatches) {
						lessonMatches = true;
						break;
					}
				}
			}

			// Adds each matching published lesson only once
			if (lessonMatches) {
				matches.addLesson(lesson);
			}
		}

		// Returns all matching published lessons
		return matches;
	}

	/******
	 *
	 * <p> Method: getAllExperiencesForLesson() </p>
	 *
	 * <p> Description: Retrieves every Experience associated with the specified
	 * published lesson so its information can be included in Viewer searches. </p>
	 *
	 * @param lessonId unique identifier of the associated lesson
	 * @return collection containing the lesson's Experiences
	 *
	 */

	protected static ExperiencesList getAllExperiencesForLesson(int lessonId) {

		// Delegates Experience retrieval to the shared database
		return theDatabase.getAllExperiencesForLesson(lessonId);
	}

	/******
	 *
	 * <p> Method: containsKeyword() </p>
	 *
	 * <p> Description: Performs a null-safe and case-insensitive partial keyword
	 * comparison for one searchable value. </p>
	 *
	 * @param value lesson or Experience text being searched
	 * @param query normalized keyword entered by the Viewer
	 * @return true when the available value contains the keyword
	 *
	 */

	private static boolean containsKeyword(String value, String query) {

		// Compares the available value with the normalized partial keyword
		return value != null && value.toLowerCase().contains(query);
	}
}
