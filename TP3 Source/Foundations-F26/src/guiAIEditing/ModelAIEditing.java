package guiAIEditing;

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

/******
 *
 * <p> Title: ModelAIEditing Class. </p>
 *
 * <p> Description: The AI Editing Model. This class creates AI requests from
 * the current Lesson and Experience information and sends them through the
 * shared AI service. The request runs outside the JavaFX thread so the
 * application remains responsive while the Curator waits for a suggestion. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
	 * @version 1.0         2026-11-26 Initial AI editing model version
	 * @version 2.0         2026-11-29 Added conversational improvement requests
 *
 */

public class ModelAIEditing {

	/******
	 *
	 * <p> Enum: AIAssistAction </p>
	 *
	 * <p> Description: Identifies the types of AI assistance available to a
	 * Curator while refining a lesson. </p>
	 *
	 */
	public enum AIAssistAction {
		WRITE("Write Draft"),
		BRAINSTORM("Brainstorm"),
		EXAMPLES("Create Examples"),
		IMPROVE("Improve Lesson");

		// Stores the readable name displayed by the View
		private final String label;

		/******
		 *
		 * <p> Constructor: AIAssistAction() </p>
		 *
		 * <p> Description: Creates one AI assistance option with the label shown to
		 * the Curator. </p>
		 *
		 * @param label readable name of the AI assistance option
		 *
		 */
		AIAssistAction(String label) {
			this.label = label;
		}

		/******
		 *
		 * <p> Method: getLabel() </p>
		 *
		 * <p> Description: Returns the readable name of the AI assistance option. </p>
		 *
		 * @return readable name of the AI assistance option
		 *
		 */
		public String getLabel() {
			return label;
		}
	}

	// Defines the maximum wait for this feature before it reports a timeout
	private static final long MAX_WAIT_SECONDS = 60L;

	// Runs AI requests away from the JavaFX application thread
	private static final ExecutorService AI_EXECUTOR =
			Executors.newCachedThreadPool(runnable -> {
				Thread thread = new Thread(runnable, "AI-Editing-Worker");
				thread.setDaemon(true);
				return thread;
			});

	/******
	 *
	 * <p> Constructor: ModelAIEditing() </p>
	 *
	 * <p> Description: Creates the AI Editing Model. The Model operations are
	 * static, so the application does not need to create an instance. </p>
	 *
	 */
	public ModelAIEditing() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: requestSuggestion() </p>
	 *
	 * <p> Description: Creates an AI request from the current form information and
	 * executes it in the background. The completed response is returned through
	 * the callback without changing or saving the Lesson. </p>
	 *
	 * @param action AI assistance option selected by the Curator
	 * @param targetField Lesson or Experience field selected for assistance
	 * @param title current Lesson title
	 * @param category current Lesson category
	 * @param problemDescription current Lesson problem description
	 * @param solution current Lesson solution
	 * @param whatWasDone current Experience description of what was done
	 * @param howItWasDone current Experience description of how it was done
	 * @param teamEffort current Experience description of team effort
	 * @param curatorNotes optional instructions entered by the Curator
	 * @param onComplete operation that receives the completed AI response
	 *
	 */
	protected static void requestSuggestion(
			AIAssistAction action,
			String targetField,
			String title,
			String category,
			String problemDescription,
			String solution,
			String whatWasDone,
			String howItWasDone,
			String teamEffort,
			String curatorNotes,
			Consumer<AIResponse> onComplete) {

		// Stops when no operation is available to receive the result
		if (onComplete == null) return;

		// Rejects a missing action before starting a background request
		if (action == null) {
			onComplete.accept(AIResponse.failure("Select an AI assistance option first"));
			return;
		}

		// Creates the request from the current lesson information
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
				curatorNotes);

		// Sends the request without blocking the JavaFX application thread
		CompletableFuture
				.supplyAsync(() -> AIService.execute(request), AI_EXECUTOR)
				.orTimeout(MAX_WAIT_SECONDS, TimeUnit.SECONDS)
				.handle((response, throwable) -> createCompletedResponse(response, throwable))
				.thenAccept(onComplete);
	}

	/******
	 *
	 * <p> Method: buildAIRequest() </p>
	 *
	 * <p> Description: Builds the shared AI request using the selected assistance
	 * option, target field, current Lesson information, current Experience
	 * information, and optional Curator instructions. </p>
	 *
	 * @param action AI assistance option selected by the Curator
	 * @param targetField Lesson or Experience field selected for assistance
	 * @param title current Lesson title
	 * @param category current Lesson category
	 * @param problemDescription current Lesson problem description
	 * @param solution current Lesson solution
	 * @param whatWasDone current Experience description of what was done
	 * @param howItWasDone current Experience description of how it was done
	 * @param teamEffort current Experience description of team effort
	 * @param curatorNotes optional instructions entered by the Curator
	 * @return completed request ready for the shared AI service
	 *
	 */
	protected static AIRequest buildAIRequest(
			AIAssistAction action,
			String targetField,
			String title,
			String category,
			String problemDescription,
			String solution,
			String whatWasDone,
			String howItWasDone,
			String teamEffort,
			String curatorNotes) {

		// Rejects a request that does not identify an assistance option
		if (action == null) {
			throw new IllegalArgumentException("AI assistance option is missing");
		}

		// Uses a general target when a specific field has not been selected
		String safeTarget = targetField == null || targetField.isBlank()
				? "Lesson Details and Experience"
				: targetField.trim();

		// Defines how the AI should refine lesson information
		String systemPrompt =
				"You are a concise and practical assistant helping a Curator refine "
				+ "lessons learned. Follow the Curator's requested grammar, wording, "
				+ "clarity, or organization changes. Preserve the original meaning and "
				+ "facts supplied by the Contributor. Do not invent, remove, or reinterpret facts. "
				+ "Do not claim that the suggestion has been approved, published, or saved. "
				+ "Return only clear and useful suggestion text without a long introduction.";

		// Begins the prompt with the selected action and target field
		StringBuilder userPrompt = new StringBuilder();
		userPrompt.append("Action: ").append(action.getLabel()).append("\n");
		userPrompt.append("Target Field: ").append(safeTarget).append("\n");

		// Adds available Lesson information as context
		appendIfPresent(userPrompt, "Title", title);
		appendIfPresent(userPrompt, "Category", category);
		appendIfPresent(userPrompt, "Problem Description", problemDescription);
		appendIfPresent(userPrompt, "Solution", solution);

		// Adds available Experience information as context
		appendIfPresent(userPrompt, "What Was Done", whatWasDone);
		appendIfPresent(userPrompt, "How It Was Done", howItWasDone);
		appendIfPresent(userPrompt, "Team Effort", teamEffort);

		// Adds any optional instructions supplied by the Curator
		appendIfPresent(userPrompt, "Curator Instructions", curatorNotes);

		// Adds instructions for drafting new text
		switch (action) {
		case WRITE:
			userPrompt.append("\nInstruction: Draft clear and concise content for '")
					.append(safeTarget)
					.append("' using the supplied context and Curator instructions");
			break;

		// Adds instructions for exploring several possible improvements
		case BRAINSTORM:
			userPrompt.append("\nInstruction: Suggest three to five brief and actionable ideas ")
					.append("for improving '").append(safeTarget).append("'");
			break;

		// Adds instructions for producing concrete examples
		case EXAMPLES:
			userPrompt.append("\nInstruction: Provide two or three realistic examples for '")
					.append(safeTarget)
					.append("' using only the supplied lesson context");
			break;

		// Adds instructions for refining the existing field information
		case IMPROVE:
			userPrompt.append("\nInstruction: Follow the Curator's latest request to improve '")
					.append(safeTarget)
					.append("' while preserving its original meaning and Contributor facts");
			break;
		}

		// Returns the completed shared AI request
		return new AIRequest(systemPrompt, userPrompt.toString(), safeTarget);
	}

	/******
	 *
	 * <p> Method: createCompletedResponse() </p>
	 *
	 * <p> Description: Converts a completed background request into one AIResponse.
	 * A timeout or unexpected error becomes a readable failure response so manual
	 * lesson editing remains available. </p>
	 *
	 * @param response response returned by the shared AI service
	 * @param throwable error produced while completing the background request
	 * @return successful AI response or a readable failure response
	 *
	 */
	private static AIResponse createCompletedResponse(
			AIResponse response,
			Throwable throwable) {

		// Returns the shared service response when the background request succeeded
		if (throwable == null) {
			return response == null
					? AIResponse.failure("The AI service returned no response")
					: response;
		}

		// Reads the original error wrapped by the asynchronous request
		Throwable cause = throwable instanceof CompletionException
				&& throwable.getCause() != null
				? throwable.getCause()
				: throwable;

		// Reports when the request exceeded this feature's wait limit
		if (cause instanceof TimeoutException) {
			return AIResponse.failure(
					"AI assistance took longer than " + MAX_WAIT_SECONDS
					+ " seconds and timed out. Manual editing is still available");
		}

		// Uses a readable fallback when the error has no message
		String message = cause.getMessage() == null || cause.getMessage().isBlank()
				? "unexpected error"
				: cause.getMessage().trim();

		// Returns an error that can be displayed by the Controller and View
		return AIResponse.failure(
				"AI assistance encountered an error (" + message
				+ "). Manual editing is still available");
	}

	/******
	 *
	 * <p> Method: appendIfPresent() </p>
	 *
	 * <p> Description: Adds one labeled value to the AI prompt when the supplied
	 * text is not empty. </p>
	 *
	 * @param prompt prompt receiving the labeled value
	 * @param label readable name of the value
	 * @param value current text stored for the value
	 *
	 */
	private static void appendIfPresent(
			StringBuilder prompt,
			String label,
			String value) {

		// Adds only useful non-empty context to the request
		if (value != null && !value.isBlank()) {
			prompt.append(label).append(": ").append(value.trim()).append("\n");
		}
	}

}
