package guiCreateLesson;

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
import entityClasses.LessonsLearned;

/*******
 *
 * <p> Title: ModelCreateLesson Class. </p>
 *
 * <p> Description: The Create Lesson Model. This class creates the lesson record
 * and its initial Experience record while keeping database access outside of the
 * JavaFX View and Controller. </p>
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

public class ModelCreateLesson {
	
	/******
	 *
	 * <p> Enum: AIAssistAction </p>
	 *
	 * <p> Description: Identifies the AI assistance modes available to a
	 * contributor while creating or editing a lesson. </p>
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
		 * @return readable action label
		 *
		 */
		public String getLabel() {
			return label;
		}
	}
	
	// Maximum wait time for the AI response
	private static final long MAX_WAIT_SECONDS = 60L;

	// Provides access to the shared application database
	private static Database theDatabase = applicationMain.FoundationsMain.database;
	
	// Daemon thread pool used to run AI requests off the JavaFX UI thread
	private static final ExecutorService AI_EXECUTOR = Executors.newCachedThreadPool(runnable -> {
		Thread thread = new Thread(runnable, "CreateLesson-AI-Worker");
		thread.setDaemon(true);
		return thread;
	});

	/******
	 *
	 * <p> Constructor: ModelCreateLesson() </p>
	 *
	 * <p> Description: Creates the Create Lesson Model. Its operations are static,
	 * so the application does not need to instantiate this class. </p>
	 *
	 */
	public ModelCreateLesson() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: createLessonWithExperience() </p>
	 *
	 * <p> Description: Creates a lesson and then creates its initial Experience
	 * using the generated Lesson ID. The lesson is removed if its initial
	 * Experience cannot be saved. </p>
	 *
	 * @param lesson lesson entity containing the Lesson Details
	 * @param timeSpentHours number of hours recorded for the initial Experience
	 * @param whatWasDone description of what was completed
	 * @param howItWasDone description of how the work was completed
	 * @param teamEffort description of the team's effort
	 * @return true when both records are created successfully
	 *
	 */
	protected static boolean createLessonWithExperience(
			LessonsLearned lesson,
			double timeSpentHours,
			String whatWasDone,
			String howItWasDone,
			String teamEffort) {

		// Attempts to create the Lesson Details record
		if (!theDatabase.createLesson(lesson)) {
			return false;
		}

		// Creates the initial Experience using the generated Lesson ID
		Experience experience = new Experience(
				0,
				lesson.getLessonId(),
				lesson.getAuthor(),
				timeSpentHours,
				whatWasDone,
				howItWasDone,
				teamEffort,
				false,
				false,
				false,
				false);

		// Returns success when the initial Experience is saved
		if (theDatabase.createExperience(experience)) {
			return true;
		}

		// Removes the incomplete lesson when its Experience cannot be saved
		theDatabase.deleteLesson(lesson.getLessonId());
		return false;
	}
	
	/******
	 *
	 * <p> Method: requestAIAssistance() </p>
	 *
	 * <p> Description: Builds an AIRequest for the selected action and form
	 * context, executes it asynchronously via AIService within a 5-second limit,
	 * and delivers the resulting AIResponse to the callback. </p>
	 *
	 * @param action AI assistance mode requested by the contributor
	 * @param targetField form field being targeted or focused on
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 * @param whatWasDone current experience "what was done" text
	 * @param howItWasDone current experience "how it was done" text
	 * @param teamEffort current experience "team effort" text
	 * @param contributorNotes optional prompt or notes supplied by the contributor
	 * @param onComplete callback receiving the AIResponse when finished or timed out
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
	 * <p> Description: Constructs a system and user prompt payload tailored to
	 * the selected AIAssistAction and current lesson context. </p>
	 *
	 * @param action AI assistance mode requested by the contributor
	 * @param targetField form field being targeted
	 * @param title current lesson title text
	 * @param category current lesson category text
	 * @param problemDescription current problem description text
	 * @param solution current solution text
	 * @param whatWasDone current experience "what was done" text
	 * @param howItWasDone current experience "how it was done" text
	 * @param teamEffort current experience "team effort" text
	 * @param contributorNotes optional prompt or notes supplied by the contributor
	 * @return configured AIRequest ready for AIService execution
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
	 * <p> Description: Appends a labeled field value to the prompt builder when
	 * the value is non-null and non-blank. </p>
	 *
	 * @param sb prompt string builder receiving the line
	 * @param label field label included in the prompt
	 * @param value field content to include if non-blank
	 *
	 */
	private static void appendIfPresent(StringBuilder sb, String label, String value) {
		if (value != null && !value.isBlank()) {
			sb.append(label).append(": ").append(value.trim()).append("\n");
		}
	}
}
