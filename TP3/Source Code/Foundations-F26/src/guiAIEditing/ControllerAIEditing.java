package guiAIEditing;

import java.util.function.Consumer;

import aiServices.AIResponse;
import entityClasses.User;
import guiAIEditing.ModelAIEditing.AIAssistAction;
import javafx.application.Platform;

/******
 *
 * <p> Title: ControllerAIEditing Class. </p>
 *
 * <p> Description: The AI Editing Controller. This class verifies that the
 * active user is a Curator, validates the selected AI action and lesson
 * information, and coordinates AI suggestion requests between the View and
 * Model. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-11-26 Initial AI editing controller version
 *
 */

public class ControllerAIEditing {

	/******
	 *
	 * <p> Constructor: ControllerAIEditing() </p>
	 *
	 * <p> Description: Creates the AI Editing Controller. The Controller
	 * operations are static, so the application does not need to create an
	 * instance. </p>
	 *
	 */
	public ControllerAIEditing() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: handleSuggestionRequest() </p>
	 *
	 * <p> Description: Verifies the Curator and request information before asking
	 * the Model for an AI suggestion. The completed response is returned on the
	 * JavaFX application thread so the View can safely display it. </p>
	 *
	 * @param curator active user requesting AI assistance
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
	protected static void handleSuggestionRequest(
			User curator,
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

		// Stops when no operation is available to receive the response
		if (onComplete == null) return;

		// Allows only an account with the Curator role to request suggestions
		if (curator == null || !curator.getNewCurator()) {
			deliverResponse(
					onComplete,
					AIResponse.failure("AI lesson suggestions are available only to Curators"));
			return;
		}

		// Requires the Curator to select an AI assistance option
		if (action == null) {
			deliverResponse(
					onComplete,
					AIResponse.failure("Select an AI assistance option first"));
			return;
		}

		// Requires a specific field before the suggestion can be applied later
		if (targetField == null || targetField.isBlank()) {
			deliverResponse(
					onComplete,
					AIResponse.failure("Select a Lesson or Experience field first"));
			return;
		}

		// Confirms that the request contains useful lesson context or instructions
		boolean hasContext = hasText(title)
				|| hasText(category)
				|| hasText(problemDescription)
				|| hasText(solution)
				|| hasText(whatWasDone)
				|| hasText(howItWasDone)
				|| hasText(teamEffort)
				|| hasText(curatorNotes);

		// Prevents an empty request from being sent to the shared AI service
		if (!hasContext) {
			deliverResponse(
					onComplete,
					AIResponse.failure(
							"Enter lesson information or Curator instructions before requesting a suggestion"));
			return;
		}

		// Delegates the valid request to the AI Editing Model
		ModelAIEditing.requestSuggestion(
				action,
				targetField,
				title,
				category,
				problemDescription,
				solution,
				whatWasDone,
				howItWasDone,
				teamEffort,
				curatorNotes,
				response -> deliverResponse(onComplete, response));
	}

	/******
	 *
	 * <p> Method: deliverResponse() </p>
	 *
	 * <p> Description: Delivers an AI response on the JavaFX application thread
	 * so the receiving View can safely update its controls. </p>
	 *
	 * @param onComplete operation receiving the completed response
	 * @param response completed AI response
	 *
	 */
	private static void deliverResponse(
			Consumer<AIResponse> onComplete,
			AIResponse response) {

		// Sends the response immediately when already on the JavaFX thread
		if (Platform.isFxApplicationThread()) {
			onComplete.accept(response);
			return;
		}

		// Moves a background response onto the JavaFX application thread
		Platform.runLater(() -> onComplete.accept(response));
	}

	/******
	 *
	 * <p> Method: hasText() </p>
	 *
	 * <p> Description: Checks whether a value contains non-blank text. </p>
	 *
	 * @param value text being checked
	 * @return true when the value contains non-blank text
	 *
	 */
	private static boolean hasText(String value) {
		return value != null && !value.isBlank();
	}

}
