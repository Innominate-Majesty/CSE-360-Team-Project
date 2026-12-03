package guiAISuggestion;

import java.util.function.Consumer;

import entityClasses.User;
import guiAIEditing.ModelAIEditing.AIAssistAction;
import guiAISuggestion.ModelAISuggestion.ApplicationMode;

/******
 *
 * <p> Title: ControllerAISuggestion Class. </p>
 *
 * <p> Description: The AI Suggestion Controller. This class verifies that the
 * active user is a Curator, creates a suggestion result for review, and asks
 * the Model to prepare accepted text for the existing Update Lesson form. It
 * does not save changes to the database. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-11-26 Initial AI suggestion controller version
 *
 */

public class ControllerAISuggestion {

	/******
	 *
	 * <p> Constructor: ControllerAISuggestion() </p>
	 *
	 * <p> Description: Creates the AI Suggestion Controller. The Controller
	 * operations are static, so the application does not need to create an
	 * instance. </p>
	 *
	 */
	public ControllerAISuggestion() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: createSuggestion() </p>
	 *
	 * <p> Description: Verifies the active Curator and creates the Model that
	 * stores a completed AI suggestion for review. </p>
	 *
	 * @param curator active user reviewing the AI suggestion
	 * @param action AI assistance option that produced the suggestion
	 * @param targetField Lesson or Experience field selected by the Curator
	 * @param generatedText text returned by the shared AI service
	 *
	 * @return Model containing the completed AI suggestion
	 *
	 * @throws IllegalArgumentException when the user or suggestion is invalid
	 *
	 */
	protected static ModelAISuggestion createSuggestion(
			User curator,
			AIAssistAction action,
			String targetField,
			String generatedText) {

		// Allows only an account with the Curator role to review AI suggestions
		requireCurator(curator);

		// Creates the immutable result after the Model validates its information
		return new ModelAISuggestion(action, targetField, generatedText);
	}

	/******
	 *
	 * <p> Method: handleApplySuggestion() </p>
	 *
	 * <p> Description: Verifies the Curator's application choice and asks the
	 * Model to prepare the reviewed suggestion. The prepared text is returned to
	 * the existing Update Lesson form through a callback and is not saved by this
	 * Controller. </p>
	 *
	 * @param curator active user applying the AI suggestion
	 * @param suggestion Model containing the completed AI suggestion
	 * @param currentValue current text in the selected Update Lesson field
	 * @param reviewedSuggestion suggestion after any Curator changes
	 * @param mode selected replacement or addition option
	 * @param onApply operation receiving the prepared field value
	 * @param onError operation receiving a readable validation error
	 *
	 */
	protected static void handleApplySuggestion(
			User curator,
			ModelAISuggestion suggestion,
			String currentValue,
			String reviewedSuggestion,
			ApplicationMode mode,
			Consumer<String> onApply,
			Consumer<String> onError) {

		// Stops when no operation is available to receive the prepared text
		if (onApply == null) {
			deliverError(onError, "The Update Lesson form is not connected");
			return;
		}

		try {
			// Confirms that the active user still has the Curator role
			requireCurator(curator);

			// Requires a completed suggestion before text can be applied
			if (suggestion == null) {
				throw new IllegalArgumentException("No AI suggestion is available to apply");
			}

			// Prepares the reviewed text without changing or saving the Lesson
			String updatedValue = suggestion.buildUpdatedValue(
					currentValue,
					reviewedSuggestion,
					mode);

			// Returns the prepared value to the existing Update Lesson form
			onApply.accept(updatedValue);

		} catch (IllegalArgumentException exception) {
			// Displays a readable validation message while keeping the page open
			deliverError(onError, exception.getMessage());
		}
	}

	/******
	 *
	 * <p> Method: requireCurator() </p>
	 *
	 * <p> Description: Verifies that the active user has the Curator role before
	 * allowing access to the AI suggestion workflow. </p>
	 *
	 * @param curator active user being checked
	 *
	 * @throws IllegalArgumentException when the active user is not a Curator
	 *
	 */
	private static void requireCurator(User curator) {
		if (curator == null || !curator.getNewCurator()) {
			throw new IllegalArgumentException(
					"AI lesson suggestions are available only to Curators");
		}
	}

	/******
	 *
	 * <p> Method: deliverError() </p>
	 *
	 * <p> Description: Sends a readable validation message to the View when an
	 * error callback is available. </p>
	 *
	 * @param onError operation receiving the validation message
	 * @param message readable validation message
	 *
	 */
	private static void deliverError(
			Consumer<String> onError,
			String message) {

		// Sends the message only when the View provides an error receiver
		if (onError != null) onError.accept(message);
	}
}
