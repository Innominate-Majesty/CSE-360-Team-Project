package guiUpdateLesson;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

import aiServices.AIRequest;
import aiServices.AIResponse;
import aiServices.AIService;
import aiServices.LessonTagService;
import database.Database;
import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.User;

/*******
 *
 * <p> Title: ModelUpdateLesson Class. </p>
 *
 * <p> Description: The Update Lesson Model. This class retrieves role-approved
 * lessons and their Experiences and persists permitted updates outside of the
 * JavaFX View and Controller. Contributors can retrieve their own Lessons while
 * Curators can retrieve Lessons selected for refinement. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-10-23 Initial version after MVC refactoring
 * @version 2.0         2026-11-26 Added role-aware Lesson retrieval for Curators
 *
 */

public class ModelUpdateLesson {
	
	/******
	 *
	 * <p> Enum: AIAssistAction </p>
	 *
	 * <p> Description: Identifies the AI assistance actions available while
	 * updating a lesson. </p>
	 *
	 */
	public enum AIAssistAction {
		WRITE("Write Draft"),
		BRAINSTORM("Brainstorm"),
		EXAMPLES("Create Examples"),
		IMPROVE("Improve Lesson");

		private final String label;

		AIAssistAction(String label) {
			this.label = label;
		}

		/******
		 *
		 * <p> Method: getLabel() </p>
		 *
		 * <p> Description: Returns the display label for this AI action. </p>
		 *
		 * @return readable label for the action
		 *
		 */
		public String getLabel() {
			return label;
		}
	}

	// Maximum seconds allowed to wait for an AI response before timing out
	private static final long MAX_WAIT_SECONDS = 60L;

	// Provides access to the shared application database
	private static Database theDatabase = applicationMain.FoundationsMain.database;
	
	// Daemon thread pool for executing AI requests off the JavaFX UI thread
		private static final ExecutorService AI_EXECUTOR = Executors.newCachedThreadPool(runnable -> {
			Thread thread = new Thread(runnable, "UpdateLesson-AI-Worker");
			thread.setDaemon(true);
			return thread;
		});

	/******
	 *
	 * <p> Constructor: ModelUpdateLesson() </p>
	 *
	 * <p> Description: Creates the Update Lesson Model. Its operations are static,
	 * so the application does not need to instantiate this class. </p>
	 *
	 */
	public ModelUpdateLesson() {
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
	 * <p> Method: getLessonForUpdate() </p>
	 *
	 * <p> Description: Retrieves a Lesson for the Update Lesson workflow only when
	 * the active user has access. A Curator can retrieve any selected Lesson for
	 * refinement. A Contributor can retrieve only a Lesson that they own. </p>
	 *
	 * @param lessonId unique identifier of the requested Lesson
	 * @param user active user requesting access to the Lesson
	 * @return accessible Lesson, or null when it is unavailable or unauthorized
	 *
	 */
	protected static LessonsLearned getLessonForUpdate(
			int lessonId,
			User user) {

		// Rejects a request that has no active user
		if (user == null) return null;

		// Retrieves the selected Lesson from the database
		LessonsLearned lesson = theDatabase.getLessonById(lessonId);

		// Stops when the selected Lesson does not exist
		if (lesson == null) return null;

		// Allows a Curator to refine a Lesson from any Contributor
		if (user.getNewCurator()) return lesson;

		// Allows a Contributor to update only a Lesson they own
		if (user.getNewContributor()
				&& user.getUserName() != null
				&& user.getUserName().equals(lesson.getAuthor())) {
			return lesson;
		}

		// Rejects every other role or ownership combination
		return null;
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
	 * <p> Method: getExperienceById() </p>
	 *
	 * <p> Description: Retrieves one Experience by its unique database ID. </p>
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
	 * <p> Method: updateLesson() </p>
	 *
	 * <p> Description: Persists permitted changes to the selected lesson. </p>
	 *
	 * @param lesson lesson entity containing the updated Lesson Details
	 * @return true when the lesson is updated successfully
	 *
	 */
	protected static boolean updateLesson(LessonsLearned lesson) {
		return theDatabase.updateLesson(lesson);
	}

	/******
	 *
	 * <p> Method: updateExperience() </p>
	 *
	 * <p> Description: Persists permitted changes to the selected Experience. The
	 * existing locking mechanism remains available for future TP3 behavior. </p>
	 *
	 * @param experience Experience entity containing the updated information
	 * @return true when the Experience is updated successfully
	 *
	 */
	protected static boolean updateExperience(Experience experience) {
		return theDatabase.updateExperience(experience);
	}
	
	/******
	 *
	 * <p> Method: isStatsVisible() </p>
	 *
	 * <p> Description: Reports whether the Curator has made the lesson's time and
	 * effort information visible to Contributors. </p>
	 *
	 * @param lessonId unique identifier of the lesson
	 * @return true when the information may be displayed and edited
	 *
	 */
	protected static boolean isStatsVisible(int lessonId) {
		return theDatabase.isLessonStatsVisible(lessonId);
	}
	
	/******
	 *
	 * <p> Method: requestAIAssistance() </p>
	 *
	 * <p> Description: Builds an AIRequest from the current update form values
	 * and executes it asynchronously via AIService within a 5-second limit. </p>
	 *
	 * @param action AI assistance mode requested by the contributor
	 * @param targetField field name targeted for drafting or improvement
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 * @param whatWasDone current experience "what was done" text
	 * @param howItWasDone current experience "how it was done" text
	 * @param teamEffort current experience "team effort" text
	 * @param contributorNotes optional prompt or notes from the contributor
	 * @param onComplete callback invoked with the resulting AIResponse
	 *
	 */
	protected static void requestAIAssistance(
			AIAssistAction action,
			String targetField,
			String title,
			String category,
			String problemDescription,
			String solution,
			String whatWasDone,
			String howItWasDone,
			String teamEffort,
			String contributorNotes,
			Consumer<AIResponse> onComplete) {

		AIRequest request = buildAIRequest(
				action,
				targetField,
				title,
				category,
				problemDescription,
				solution,
				whatWasDone,
				howItWasDone,
				teamEffort,
				contributorNotes);

		CompletableFuture
				.supplyAsync(() -> AIService.execute(request), AI_EXECUTOR)
				.orTimeout(MAX_WAIT_SECONDS, TimeUnit.SECONDS)
				.handle((response, throwable) -> {
					if (throwable != null) {
						Throwable cause = (throwable instanceof CompletionException && throwable.getCause() != null)
								? throwable.getCause()
								: throwable;

						if (cause instanceof TimeoutException) {
							return AIResponse.failure(
									"AI assistance took more than 5 seconds and timed out. "
									+ "You can still enter or edit any fields manually.");
						}

						return AIResponse.failure(
								"AI assistance encountered an error ("
								+ (cause.getMessage() == null ? "unexpected error" : cause.getMessage())
								+ "). You can still enter or edit any fields manually.");
					}
					return response;
				})
				.thenAccept(result -> {
					if (onComplete != null) {
						onComplete.accept(result);
					}
				});
	}

	/******
	 *
	 * <p> Method: requestTagSuggestion() </p>
	 *
	 * <p> Description: Asks LessonTagService for a one-word tag on a background
	 * thread and delivers the tag to the callback. The callback always receives
	 * a tag because the service falls back to the category. </p>
	 *
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 * @param onComplete callback receiving the suggested tag
	 *
	 */
	protected static void requestTagSuggestion(
			String title,
			String category,
			String problemDescription,
			String solution,
			Consumer<String> onComplete) {

		CompletableFuture
				.supplyAsync(() -> LessonTagService.suggestTag(
						title, category, problemDescription, solution), AI_EXECUTOR)
				.thenAccept(tag -> {
					if (onComplete != null) {
						onComplete.accept(tag);
					}
				});
	}

	/******
	 *
	 * <p> Method: buildAIRequest() </p>
	 *
	 * <p> Description: Constructs an AIRequest with system and user prompts
	 * tailored to the selected AIAssistAction and lesson update context. </p>
	 *
	 * @param action AI assistance mode requested by the contributor
	 * @param targetField field name targeted by the request
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 * @param whatWasDone current experience "what was done" text
	 * @param howItWasDone current experience "how it was done" text
	 * @param teamEffort current experience "team effort" text
	 * @param contributorNotes optional prompt or notes from the contributor
	 * @return configured AIRequest for AIService
	 *
	 */
	private static AIRequest buildAIRequest(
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

		String safeTarget = (targetField == null || targetField.isBlank())
				? "Lesson Details & Experience"
				: targetField.trim();

		String systemPrompt =
				"You are a concise, practical assistant helping software/project contributors "
				+ "write, brainstorm, create examples for, and improve lessons learned. "
				+ "Keep responses clear, direct, and well-structured so they fit in under 5 seconds. "
				+ "Do not use filler or long preambles.";

		StringBuilder userPrompt = new StringBuilder();
		userPrompt.append("Action: ").append(action.getLabel()).append("\n");
		userPrompt.append("Target Field: ").append(safeTarget).append("\n");
		appendIfPresent(userPrompt, "Title", title);
		appendIfPresent(userPrompt, "Category", category);
		appendIfPresent(userPrompt, "Problem Description", problemDescription);
		appendIfPresent(userPrompt, "Solution", solution);
		appendIfPresent(userPrompt, "What Was Done", whatWasDone);
		appendIfPresent(userPrompt, "How It Was Done", howItWasDone);
		appendIfPresent(userPrompt, "Team Effort", teamEffort);
		appendIfPresent(userPrompt, "Contributor Prompt / Notes", contributorNotes);

		switch (action) {
		case WRITE:
			userPrompt.append("\nInstruction: Draft clear, concise content for '")
					.append(safeTarget)
					.append("' based on the provided notes and lesson context.");
			break;
		case BRAINSTORM:
			userPrompt.append("\nInstruction: Brainstorm 3-5 brief, actionable angles, root causes, "
					+ "or reusable lesson points related to the context.");
			break;
		case EXAMPLES:
			userPrompt.append("\nInstruction: Provide 2-3 concrete, realistic examples or scenarios "
					+ "illustrating the problem, solution, or takeaway.");
			break;
		case IMPROVE:
			userPrompt.append("\nInstruction: Improve clarity, structure, and specificity of the "
					+ "existing draft in '").append(safeTarget)
					.append("' while preserving the contributor's facts.");
			break;
		}

		return new AIRequest(systemPrompt, userPrompt.toString(), safeTarget);
	}

	/******
	 *
	 * <p> Method: appendIfPresent() </p>
	 *
	 * <p> Description: Appends a labeled field line when the value is non-blank. </p>
	 *
	 * @param sb string builder receiving the line
	 * @param label field label
	 * @param value field content
	 *
	 */
	private static void appendIfPresent(StringBuilder sb, String label, String value) {
		if (value != null && !value.isBlank()) {
			sb.append(label).append(": ").append(value.trim()).append("\n");
		}
	}
}
