package guiCurator;

import database.Database;
import entityClasses.LessonsLearnedList;
import entityClasses.LessonsLearned;
import entityClasses.ExperiencesList;
import entityClasses.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

public class ModelCuratorHome {

/*******
 * <p> Title: ModelCuratorHome Class. </p>
 * 
 * <p> Description: The CuratorHome Page Model.  This class is a stub for future expansion.
 * 
 * This class is not used as there is no unique data manipulation for this GUI page.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 * 
 * @version 1.00		2025-08-15 Initial version
 * @version 1.01		2025-09-13 Updated JavaDoc description
 * 
 * @version 2.0         2026-10-22 Refactored Role 2 to Curator
 * @version 2.1         2026-11-17 Added lesson publication behavior
 *  
 */

	// Provides access to the shared application database
	private static final Database theDatabase = applicationMain.FoundationsMain.database;

	// Defines the dropdown option that shows lessons with every tag
	protected static final String ALL_TAGS = "All Tags";

	/******
	 *
	 * <p> Method: getAllLessons() </p>
	 *
	 * <p> Description: Retrieves every lesson for publication review on the
	 * Curator Home page. </p>
	 *
	 * @return all lessons currently stored in the database
	 *
	 */
	protected static LessonsLearnedList getAllLessons() {
		return theDatabase.getAllLessons();
	}
	
	/******
	 *
	 * <p> Method: searchLessons() </p>
	 *
	 * <p> Description: Returns the lessons whose lesson ID, title, author, category,
	 * problem description, or solution contains every word of the search text. A
	 * blank search returns every lesson. </p>
	 *
	 * @param lessons specifies the lessons being searched
	 * @param query specifies the search text entered by the Curator
	 * @return the matching lessons
	 *
	 */
	protected static LessonsLearnedList searchLessons(LessonsLearnedList lessons, String query) {

		// Stores the lessons that match every search word
		List<LessonsLearned> matches = new ArrayList<>();

		// Splits the search text into lowercase words
		String[] words = query == null || query.isBlank()
				? new String[0]
				: query.trim().toLowerCase(Locale.ROOT).split("\\s+");

		for (LessonsLearned lesson : lessons.getLessons()) {

			// Combines every searchable field into one lowercase string
			String searchable = (lesson.getLessonId() + " "
					+ nullToEmpty(lesson.getTitle()) + " "
					+ nullToEmpty(lesson.getAuthor()) + " "
					+ nullToEmpty(lesson.getCategory()) + " "
					+ nullToEmpty(lesson.getProblemDescription()) + " "
					+ nullToEmpty(lesson.getSolution())).toLowerCase(Locale.ROOT);

			// Requires every search word to appear somewhere in the lesson
			boolean matchesAll = true;
			for (String word : words) {
				if (!searchable.contains(word)) {
					matchesAll = false;
					break;
				}
			}

			if (matchesAll) {
				matches.add(lesson);
			}
		}

		return new LessonsLearnedList(matches);
	}
	
	/******
	 *
	 * <p> Method: getLessonSummaries() </p>
	 *
	 * <p> Description: Builds a "Title (Category)" summary for every lesson so AI
	 * search suggestions can relate to lessons that actually exist. </p>
	 *
	 * @param lessons specifies the lessons to summarize
	 * @return one summary string for each lesson
	 *
	 */
	protected static List<String> getLessonSummaries(LessonsLearnedList lessons) {
		List<String> summaries = new ArrayList<>();
		for (LessonsLearned lesson : lessons.getLessons()) {
			summaries.add(lesson.getTitle() + " (" + lesson.getCategory() + ")");
		}
		return summaries;
	}

	/******
	 *
	 * <p> Method: filterLessonsByTag() </p>
	 *
	 * <p> Description: Returns the lessons whose AI-generated tag matches the tag
	 * selected in the dropdown. A blank tag or "All Tags" returns every lesson. </p>
	 *
	 * @param lessons specifies the lessons being filtered
	 * @param lessonTags specifies the tag assigned to each lesson ID
	 * @param tag specifies the tag selected by the Curator
	 * @return the lessons with the selected tag
	 *
	 */
	protected static LessonsLearnedList filterLessonsByTag(
			LessonsLearnedList lessons,
			Map<Integer, String> lessonTags,
			String tag) {

		// Every lesson is shown when no specific tag is selected
		if (tag == null || tag.isBlank() || tag.equals(ALL_TAGS)) {
			return lessons;
		}

		// Keeps only the lessons whose tag matches the selection
		List<LessonsLearned> matches = new ArrayList<>();
		for (LessonsLearned lesson : lessons.getLessons()) {
			if (tag.equalsIgnoreCase(lessonTags.get(lesson.getLessonId()))) {
				matches.add(lesson);
			}
		}

		return new LessonsLearnedList(matches);
	}

	/******
	 *
	 * <p> Method: getSavedTags() </p>
	 *
	 * <p> Description: Collects the tag saved with each lesson, keyed by lesson
	 * ID. Lessons without a saved tag are left out. </p>
	 *
	 * @param lessons specifies the lessons being checked
	 * @return a map from lesson ID to its saved tag
	 *
	 */
	protected static Map<Integer, String> getSavedTags(List<LessonsLearned> lessons) {
		Map<Integer, String> tags = new HashMap<>();
		for (LessonsLearned lesson : lessons) {
			if (!lesson.getTag().isBlank()) {
				tags.put(lesson.getLessonId(), lesson.getTag());
			}
		}
		return tags;
	}

	/******
	 *
	 * <p> Method: getUntaggedLessons() </p>
	 *
	 * <p> Description: Returns the lessons that have no saved tag, so only those
	 * are sent to the AI. </p>
	 *
	 * @param lessons specifies the lessons being checked
	 * @return the lessons without a saved tag
	 *
	 */
	protected static List<LessonsLearned> getUntaggedLessons(List<LessonsLearned> lessons) {
		List<LessonsLearned> untagged = new ArrayList<>();
		for (LessonsLearned lesson : lessons) {
			if (lesson.getTag().isBlank()) {
				untagged.add(lesson);
			}
		}
		return untagged;
	}

	/******
	 *
	 * <p> Method: getTagOptions() </p>
	 *
	 * <p> Description: Builds the dropdown options: "All Tags" followed by each
	 * distinct lesson tag in alphabetical order. </p>
	 *
	 * @param lessonTags specifies the tag assigned to each lesson ID
	 * @return the options displayed in the tag dropdown
	 *
	 */
	protected static List<String> getTagOptions(Map<Integer, String> lessonTags) {
		List<String> options = new ArrayList<>();
		options.add(ALL_TAGS);
		options.addAll(new TreeSet<>(lessonTags.values()));
		return options;
	}

	/******
	 *
	 * <p> Method: nullToEmpty() </p>
	 *
	 * <p> Description: Converts a missing text value into an empty string so a
	 * search never matches the word "null". </p>
	 *
	 * @param value specifies the text being checked
	 * @return the original text or an empty string
	 *
	 */
	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}

	/******
	 * 
	 * <p> Method: getLessonById() </p>
	 * 
	 * <p> Description: Retrieves the lesson associated with the specified database ID. </p>
	 * 
	 * @param lessonId unique identifier of the requested lesson
	 * @return matching lesson, or null when the lesson does not exist
	 * 
	 */
	protected static LessonsLearned getLessonById(int lessonId) {
		return theDatabase.getLessonById(lessonId);
	}
	
	/******
	 * 
	 * <p> Method: getExperiencesByLesson() </p>
	 * 
	 * <p> Description: Retrieves the experiences associated with the lesson with the specified
	 * database ID. </p>
	 * 
	 * @param lessonId unique identifier of the requested lesson
	 * @return ExperiencesList, or null when the lesson does not exist
	 * 
	 */
	protected static ExperiencesList getExperiencesByLesson(int lessonId) {
		return theDatabase.getAllExperiencesForLesson(lessonId);
	}

}
