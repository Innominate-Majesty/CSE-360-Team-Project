package guiUpdateLesson;

import aiServices.LessonTagService;
import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.User;
import guiUpdateLesson.ModelUpdateLesson.AIAssistAction;
import javafx.application.Platform;
import javafx.stage.Stage;

/*******
 *
 * <p> Title: ControllerUpdateLesson Class. </p>
 *
 * <p> Description: The Update Lesson Controller. This class verifies Contributor
 * ownership or Curator access, validates updated values, and coordinates Lesson
 * and Experience updates between the View and Model. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-10-23 Initial version after MVC refactoring
 * @version 2.0         2026-11-26 Added Curator access for AI-assisted updates
 *
 */

public class ControllerUpdateLesson {

	/******
	 *
	 * <p> Constructor: ControllerUpdateLesson() </p>
	 *
	 * <p> Description: Creates the Update Lesson Controller. Its operations are
	 * static, so the application does not need to instantiate this class. </p>
	 *
	 */
	public ControllerUpdateLesson() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: displayUpdateLesson() </p>
	 *
	 * <p> Description: Verifies access to the selected lesson, retrieves its
	 * Experiences, and opens the Update Lesson View. </p>
	 *
	 * @param owner window that owns the Update Lesson form
	 * @param user active Contributor or Curator requesting the update
	 * @param lessonId unique identifier of the lesson being updated
	 * @param onUpdated operation used to refresh the calling page
	 * @param onCancel operation used to return to the previous page
	 *
	 */
	public static void displayUpdateLesson(
			Stage owner,
			User user,
			int lessonId,
			Runnable onUpdated,
			Runnable onCancel) {

		// Retrieves the Lesson only when the active user has update access
		LessonsLearned lesson = ModelUpdateLesson.getLessonForUpdate(
				lessonId,
				user);

		// Reports an unavailable or unauthorized Lesson
		if (lesson == null) {
			ViewUpdateLesson.showMessage(
					owner,
					"Unable to Update Lesson",
					"Lesson with ID " + lessonId
					+ " does not exist or cannot be updated by this account",
					true);
			return;
		}

		// Retrieves every Experience associated with the lesson
		ExperiencesList experiences =
				ModelUpdateLesson.getExperiencesForLesson(lessonId);
		
		// Checks whether the Curator allows time and effort information to be shown
		boolean statsVisible = ModelUpdateLesson.isStatsVisible(lessonId);

		// Displays the populated Update Lesson form
		ViewUpdateLesson.displayUpdateLesson(
				owner,
				user,
				lesson,
				experiences,
				statsVisible,
				onUpdated,
				onCancel);
	}

	/******
	 *
	 * <p> Method: getExperienceById() </p>
	 *
	 * <p> Description: Retrieves an Experience for display only when it belongs to
	 * the lesson currently being updated. </p>
	 *
	 * @param experienceId unique identifier of the requested Experience
	 * @param lessonId unique identifier of the lesson being updated
	 * @return matching Experience, or null when it is unavailable
	 *
	 */

	protected static Experience getExperienceById(int experienceId, int lessonId) {
		Experience experience = ModelUpdateLesson.getExperienceById(experienceId);
		if (experience == null || experience.getLessonId() != lessonId) {
			return null;
		}
		return experience;
	}

	/******
	 *
	 * <p> Method: handleUpdateLesson() </p>
	 *
	 * <p> Description: Validates and persists the updated Lesson Details and the
	 * selected Experience information. Lessons without Experiences can still have
	 * their Lesson Details updated. </p>
	 *
	 * @param formStage window containing the Update Lesson form
	 * @param user active Contributor or Curator requesting the update
	 * @param lesson lesson entity being updated
	 * @param title updated lesson title
	 * @param category updated lesson category
	 * @param problemDescription updated problem description
	 * @param solution updated solution
	 * @param experienceId selected Experience ID, or null when none exists
	 * @param timeText updated Experience time entered as text
	 * @param whatWasDone updated description of what was completed
	 * @param howItWasDone updated description of how the work was completed
	 * @param teamEffort updated description of the team's effort
	 * @param statsVisible true when the Curator allows time and effort to be edited
	 * @param tag optional one-word tag entered or suggested for the lesson
	 * @param onUpdated operation used to refresh the calling page
	 *
	 */
	
	protected static void handleUpdateLesson(
			Stage formStage,
			User user,
			LessonsLearned lesson,
			String title,
			String category,
			String problemDescription,
			String solution,
			Integer experienceId,
			String timeText,
			String whatWasDone,
			String howItWasDone,
			String teamEffort,
			boolean statsVisible,
			String tag,
			Runnable onUpdated) {

		// Rejects a missing Lesson before checking update access
		if (lesson == null) {
			ViewUpdateLesson.showMessage(
					formStage,
					"Unable to Update Lesson",
					"No Lesson was selected for this update",
					true);
			return;
		}

		// Confirms update access again when the sensitive action is executed
		LessonsLearned authorizedLesson = ModelUpdateLesson.getLessonForUpdate(
				lesson.getLessonId(),
				user);

		// Prevents an unauthorized account from submitting Lesson changes
		if (authorizedLesson == null) {
			ViewUpdateLesson.showMessage(
					formStage,
					"Unable to Update Lesson",
					"This account does not have permission to update the selected Lesson",
					true);
			return;
		}

		// Applies validated changes to the current database version of the Lesson
		lesson = authorizedLesson;

		// Removes unnecessary outer spacing from the Lesson Details
		String cleanTitle = title == null ? "" : title.trim();
		String cleanCategory = category == null ? "" : category.trim();
		String cleanProblem = problemDescription == null ? "" : problemDescription.trim();
		String cleanSolution = solution == null ? "" : solution.trim();

		// Validates the Title length
		if (cleanTitle.length() < 5 || cleanTitle.length() > 100) {
			ViewUpdateLesson.showMessage(
					formStage,
					"Unable to Update Lesson",
					"Title must be between 5 and 100 characters",
					true);
			return;
		}

		// Validates the required Lesson Details
		if (cleanCategory.isEmpty() || cleanProblem.isEmpty() || cleanSolution.isEmpty()) {
			ViewUpdateLesson.showMessage(
					formStage,
					"Unable to Update Lesson",
					"Category, problem description, and solution are required",
					true);
			return;
		}

		// Stores the selected Experience when one is available
		Experience selectedExperience = null;

		// Validates and updates the selected Experience values
		if (experienceId != null) {
			double timeSpentHours;
			try {
				// Hidden time values are never read, so they cannot be overwritten
				timeSpentHours = statsVisible
						? Double.parseDouble(timeText == null ? "" : timeText.trim())
						: 0;
				if (timeSpentHours < 0) {
					throw new NumberFormatException();
				}
			} catch (NumberFormatException exception) {
				ViewUpdateLesson.showMessage(
						formStage,
						"Unable to Update Lesson",
						"Time spent must be a non-negative number",
						true);
				return;
			}

			// Retrieves and verifies the selected Experience
			selectedExperience = getExperienceById(
					experienceId,
					lesson.getLessonId());

			if (selectedExperience == null) {
				ViewUpdateLesson.showMessage(
						formStage,
						"Unable to Update Experience",
						"The selected Experience does not exist",
						true);
				return;
			}

			// Applies the permitted Experience updates
			if (statsVisible) {
				selectedExperience.setTimeSpentHours(timeSpentHours);
			}
			selectedExperience.setWhatWasDone(whatWasDone == null ? "" : whatWasDone.trim());
			selectedExperience.setHowItWasDone(howItWasDone == null ? "" : howItWasDone.trim());
			if (statsVisible) {
				selectedExperience.setTeamEffort(teamEffort == null ? "" : teamEffort.trim());
			}
		}

		// Applies the permitted Lesson Details updates
		lesson.setTitle(cleanTitle);
		lesson.setCategory(cleanCategory);
		lesson.setProblemDescription(cleanProblem);
		lesson.setSolution(cleanSolution);

		// Typed tags are cleaned like AI tags so the Curator filter groups them
		// together; a blank tag clears it because the field is optional
		lesson.setTag(LessonTagService.toOneWordTag(tag));

		// Persists the updated Lesson Details
		if (!ModelUpdateLesson.updateLesson(lesson)) {
			ViewUpdateLesson.showMessage(
					formStage,
					"Unable to Update Lesson",
					"The Lesson Details could not be updated",
					true);
			return;
		}

		// Persists the selected Experience when one exists
		if (selectedExperience != null
				&& !ModelUpdateLesson.updateExperience(selectedExperience)) {
			ViewUpdateLesson.showMessage(
					formStage,
					"Unable to Update Experience",
					"The Lesson Details were updated, but the selected Experience could not be updated",
					true);
			return;
		}

		// Reports the successful update
		ViewUpdateLesson.showMessage(
				formStage,
				"Lesson Updated",
				selectedExperience == null
						? "The Lesson Details were updated successfully"
						: "The Lesson Details and selected Experience were updated successfully",
				false);

		// Refreshes the calling page when a callback is available
		if (onUpdated != null) {
			onUpdated.run();
		}

		// Closes the completed Update Lesson form
		formStage.close();
	}
	
	/******
	 *
	 * <p> Method: handleAIAssist() </p>
	 *
	 * <p> Description: Validates that prompt context exists, sets AI loading
	 * state on ViewUpdateLesson, delegates the async AI call to ModelUpdateLesson,
	 * and displays either the suggestion or a warning dialog on the FX thread. </p>
	 *
	 * @param formStage window containing the Update Lesson form
	 * @param action AI assistance mode requested by the contributor
	 * @param targetField form field selected for AI focus or application
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 * @param whatWasDone current experience "what was done" text
	 * @param howItWasDone current experience "how it was done" text
	 * @param teamEffort current experience "team effort" text
	 * @param contributorNotes optional prompt or notes from the contributor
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
			ViewUpdateLesson.showMessage(
					formStage,
					"AI Assistant Warning",
					"Please enter a topic, rough notes, or any existing field text first, "
					+ "or edit your details manually in the form.",
					true);
			return;
		}

		ViewUpdateLesson.setAILoadingState(
				true,
				"Working (" + action.getLabel() + ", max 5s)...");

		ModelUpdateLesson.requestAIAssistance(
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
					ViewUpdateLesson.setAILoadingState(false, "");

					if (response == null || !response.isSuccessful()) {
						String warning = (response == null || response.getErrorMessage().isBlank())
								? "AI assistance is currently unavailable. You can still enter or edit any remaining information manually."
								: response.getErrorMessage();

						ViewUpdateLesson.showMessage(
								formStage,
								"AI Assistant Warning",
								warning,
								true);
						return;
					}

					ViewUpdateLesson.displayAISuggestion(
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
	 * @param formStage window containing the Update Lesson form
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
			ViewUpdateLesson.showMessage(
					formStage,
					"AI Assistant Warning",
					"Enter a title, category, problem, or solution before suggesting a tag.",
					true);
			return;
		}

		ViewUpdateLesson.setTagLoadingState(true);

		ModelUpdateLesson.requestTagSuggestion(
				title,
				category,
				problemDescription,
				solution,
				tag -> Platform.runLater(() -> {
					ViewUpdateLesson.setTagLoadingState(false);
					ViewUpdateLesson.displaySuggestedTag(tag);
				}));
	}

	/******
	 *
	 * <p> Method: hasText() </p>
	 *
	 * <p> Description: Returns true when a string is non-null and non-blank. </p>
	 *
	 * @param value text string to check
	 * @return true if non-blank text exists
	 *
	 */
	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}
}
