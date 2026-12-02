package guiCreateLesson;

import aiServices.LessonTagService;
import entityClasses.LessonsLearned;
import guiCreateLesson.ModelCreateLesson.AIAssistAction;
import javafx.application.Platform;
import javafx.stage.Stage;

/*******
 *
 * <p> Title: ControllerCreateLesson Class. </p>
 *
 * <p> Description: The Create Lesson Controller. This class validates the
 * contributor's form values, creates the lesson entity, and asks the Model to
 * store the Lesson Details and initial Experience. </p>
 *
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-10-23 Initial version after MVC refactoring
 * @version 1.1			2026-11-28 Added AI assistance
 *
 */

public class ControllerCreateLesson {

	/******
	 *
	 * <p> Constructor: ControllerCreateLesson() </p>
	 *
	 * <p> Description: Creates the Create Lesson Controller. Its operations are
	 * static, so the application does not need to instantiate this class. </p>
	 *
	 */
	public ControllerCreateLesson() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: handleCreateLesson() </p>
	 *
	 * <p> Description: Validates the Create Lesson form, creates the lesson and
	 * initial Experience, reports the result, and refreshes the caller after a
	 * successful operation. </p>
	 *
	 * @param formStage window containing the Create Lesson form
	 * @param author username of the contributor creating the lesson
	 * @param title lesson title entered by the contributor
	 * @param category lesson category entered by the contributor
	 * @param problemDescription problem or situation being documented
	 * @param solution solution or lesson learned
	 * @param timeText number of Experience hours entered as text
	 * @param whatWasDone description of what was completed
	 * @param howItWasDone description of how the work was completed
	 * @param teamEffort description of the team's effort
	 * @param tag optional one-word tag entered or suggested for the lesson
	 * @param onCreated operation used to refresh the Contributor Home page
	 *
	 */
	protected static void handleCreateLesson(
			Stage formStage,
			String author,
			String title,
			String category,
			String problemDescription,
			String solution,
			String timeText,
			String whatWasDone,
			String howItWasDone,
			String teamEffort,
			String tag,
			Runnable onCreated) {

		// Removes unnecessary outer spacing from the entered values
		String cleanTitle = title == null ? "" : title.trim();
		String cleanCategory = category == null ? "" : category.trim();
		String cleanProblem = problemDescription == null ? "" : problemDescription.trim();
		String cleanSolution = solution == null ? "" : solution.trim();

		// Validates the Title length
		if (cleanTitle.length() < 5 || cleanTitle.length() > 100) {
			ViewCreateLesson.showMessage(
					formStage,
					"Unable to Create Lesson",
					"Title must be between 5 and 100 characters",
					true);
			return;
		}

		// Validates the required Lesson Details
		if (cleanCategory.isEmpty()
				|| cleanProblem.isEmpty()
				|| cleanSolution.isEmpty()) {
			ViewCreateLesson.showMessage(
					formStage,
					"Unable to Create Lesson",
					"Category, problem description, and solution are required",
					true);
			return;
		}

		// Stores the parsed Time Spent value
		double timeSpentHours;

		// Validates the Time Spent value
		try {
			timeSpentHours = Double.parseDouble(timeText == null ? "" : timeText.trim());

			// Rejects negative Time Spent values
			if (timeSpentHours < 0) {
				throw new NumberFormatException();
			}
		} catch (NumberFormatException exception) {
			ViewCreateLesson.showMessage(
					formStage,
					"Unable to Create Lesson",
					"Time spent must be a non-negative number",
					true);
			return;
		}

		// Creates the Lesson Details entity
		LessonsLearned lesson;

		try {
			lesson = new LessonsLearned(
					0,
					cleanTitle,
					cleanCategory,
					author,
					cleanProblem,
					cleanSolution,
					0,
					"",
					"",
					"",
					false);

			// Typed tags are cleaned like AI tags so the Curator filter groups them
			// together; a blank tag stays empty because the field is optional
			lesson.setTag(LessonTagService.toOneWordTag(tag));
		} catch (IllegalArgumentException exception) {
			ViewCreateLesson.showMessage(
					formStage,
					"Unable to Create Lesson",
					exception.getMessage(),
					true);
			return;
		}

		// Attempts to create the lesson and its initial Experience
		boolean created = ModelCreateLesson.createLessonWithExperience(
				lesson,
				timeSpentHours,
				whatWasDone == null ? "" : whatWasDone.trim(),
				howItWasDone == null ? "" : howItWasDone.trim(),
				teamEffort == null ? "" : teamEffort.trim());

		// Reports a database failure
		if (!created) {
			ViewCreateLesson.showMessage(
					formStage,
					"Unable to Create Lesson",
					"The lesson and its initial Experience could not be created",
					true);
			return;
		}

		// Displays the generated Lesson ID
		ViewCreateLesson.showMessage(
				formStage,
				"Lesson Created",
				"Lesson and initial Experience created successfully with Lesson ID "
						+ lesson.getLessonId(),
				false);

		// Refreshes the calling page when a callback is available
		if (onCreated != null) {
			onCreated.run();
		}

		// Closes the completed Create Lesson form
		formStage.close();
	}
	
	/******
	 *
	 * <p> Method: handleAIAssist() </p>
	 *
	 * <p> Description: Validates that prompt context exists, disables AI buttons
	 * during the request, delegates the asynchronous AI call to ModelCreateLesson,
	 * and updates ViewCreateLesson on the JavaFX Application Thread. </p>
	 *
	 * @param formStage window containing the Create Lesson form
	 * @param action AI assistance mode requested by the contributor
	 * @param targetField form field selected for AI focus or application
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 * @param whatWasDone current experience "what was done" text
	 * @param howItWasDone current experience "how it was done" text
	 * @param teamEffort current experience "team effort" text
	 * @param contributorNotes optional prompt or notes entered by the contributor
	 *
	 */
	protected static void handleAIAssist(
			Stage formStage,
			AIAssistAction action,
			String targetField,
			String title,
			String category,
			String problemDescription,
			String solution,
			String whatWasDone,
			String howItWasDone,
			String teamEffort,
			String contributorNotes) {

		boolean hasAnyContext = hasText(title)
				|| hasText(category)
				|| hasText(problemDescription)
				|| hasText(solution)
				|| hasText(whatWasDone)
				|| hasText(howItWasDone)
				|| hasText(teamEffort)
				|| hasText(contributorNotes);

		if (!hasAnyContext) {
			ViewCreateLesson.showMessage(
					formStage,
					"AI Assistant Warning",
					"Please enter a topic, rough notes, or any existing field text first, "
					+ "or type your details manually in the form.",
					true);
			return;
		}

		ViewCreateLesson.setAILoadingState(
				true,
				"Working (" + action.getLabel() + ", max 5s)...");

		ModelCreateLesson.requestAIAssistance(
				action,
				targetField,
				title,
				category,
				problemDescription,
				solution,
				whatWasDone,
				howItWasDone,
				teamEffort,
				contributorNotes,
				response -> Platform.runLater(() -> {
					ViewCreateLesson.setAILoadingState(false, "");

					if (response == null || !response.isSuccessful()) {
						String warning = (response == null || response.getErrorMessage().isBlank())
								? "AI assistance is currently unavailable. You can still enter any remaining information manually."
								: response.getErrorMessage();

						ViewCreateLesson.showMessage(
								formStage,
								"AI Assistant Warning",
								warning,
								true);
						return;
					}

					ViewCreateLesson.displayAISuggestion(
							action,
							targetField,
							response.getGeneratedText());
				}));
	}

	/******
	 *
	 * <p> Method: handleSuggestTag() </p>
	 *
	 * <p> Description: Checks that the form has enough text to describe the
	 * lesson, then requests a one-word tag suggestion in the background and
	 * places it in the Tag field on the JavaFX Application Thread. </p>
	 *
	 * @param formStage window containing the Create Lesson form
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 *
	 */
	protected static void handleSuggestTag(
			Stage formStage,
			String title,
			String category,
			String problemDescription,
			String solution) {

		// Requires some lesson text so the suggestion describes this lesson
		if (!hasText(title) && !hasText(category)
				&& !hasText(problemDescription) && !hasText(solution)) {
			ViewCreateLesson.showMessage(
					formStage,
					"AI Assistant Warning",
					"Enter a title, category, problem, or solution before suggesting a tag.",
					true);
			return;
		}

		ViewCreateLesson.setTagLoadingState(true);

		ModelCreateLesson.requestTagSuggestion(
				title,
				category,
				problemDescription,
				solution,
				tag -> Platform.runLater(() -> {
					ViewCreateLesson.setTagLoadingState(false);
					ViewCreateLesson.displaySuggestedTag(tag);
				}));
	}

	/******
	 *
	 * <p> Method: hasText() </p>
	 *
	 * <p> Description: Checks whether a string is non-null and contains at least
	 * one non-whitespace character. </p>
	 *
	 * @param value text value to check
	 * @return true when non-blank text is present
	 *
	 */
	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}
}
