package guiAISuggestion;

import guiAIEditing.ModelAIEditing.AIAssistAction;

/******
 *
 * <p> Title: ModelAISuggestion Class. </p>
 *
 * <p> Description: The AI Suggestion Model. This class stores one generated
 * suggestion and prepares the reviewed text to replace or be added to the
 * selected Lesson or Experience field. It does not update the JavaFX form or
 * save information to the database. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-11-26 Initial AI suggestion model version
 *
 */

public class ModelAISuggestion {

	/******
	 *
	 * <p> Enum: ApplicationMode </p>
	 *
	 * <p> Description: Identifies whether the reviewed suggestion replaces the
	 * selected field or is added after its current information. </p>
	 *
	 */
	public enum ApplicationMode {
		REPLACE("Replace Current Text"),
		APPEND("Add to Current Text");

		// Stores the readable name displayed by the View
		private final String label;

		/******
		 *
		 * <p> Constructor: ApplicationMode() </p>
		 *
		 * <p> Description: Creates one suggestion application option with the label
		 * shown to the Curator. </p>
		 *
		 * @param label readable name of the application option
		 *
		 */
		ApplicationMode(String label) {
			this.label = label;
		}

		/******
		 *
		 * <p> Method: getLabel() </p>
		 *
		 * <p> Description: Returns the readable name of the application option. </p>
		 *
		 * @return readable name of the application option
		 *
		 */
		public String getLabel() {
			return label;
		}
	}

	// Identifies the Title field for single-line formatting and length checking
	private static final String FIELD_TITLE = "Title";

	// Identifies the Category field for single-line formatting
	private static final String FIELD_CATEGORY = "Category";

	// Defines the maximum length accepted by the Lesson title field
	private static final int MAX_TITLE_LENGTH = 100;

	// Stores the AI assistance option that produced this suggestion
	private final AIAssistAction action;

	// Stores the Lesson or Experience field selected by the Curator
	private final String targetField;

	// Stores the original text returned by the shared AI service
	private final String generatedText;

	/******
	 *
	 * <p> Constructor: ModelAISuggestion() </p>
	 *
	 * <p> Description: Creates an immutable suggestion result from the selected AI
	 * action, target field, and generated text. </p>
	 *
	 * @param action AI assistance option that produced the suggestion
	 * @param targetField Lesson or Experience field selected by the Curator
	 * @param generatedText text returned by the shared AI service
	 *
	 * @throws IllegalArgumentException when the action or required text is missing
	 *
	 */
	public ModelAISuggestion(
			AIAssistAction action,
			String targetField,
			String generatedText) {

		// Requires a known AI action for the displayed result
		if (action == null) {
			throw new IllegalArgumentException("The AI assistance option is required");
		}

		this.action = action;
		this.targetField = requireText(targetField, "The target field is required");
		this.generatedText = requireText(generatedText, "The AI suggestion is empty");
	}

	/******
	 *
	 * <p> Method: getAction() </p>
	 *
	 * <p> Description: Returns the AI assistance option that produced the
	 * suggestion. </p>
	 *
	 * @return AI assistance option that produced the suggestion
	 *
	 */
	public AIAssistAction getAction() {
		return action;
	}

	/******
	 *
	 * <p> Method: getTargetField() </p>
	 *
	 * <p> Description: Returns the Lesson or Experience field selected by the
	 * Curator. </p>
	 *
	 * @return selected Lesson or Experience field
	 *
	 */
	public String getTargetField() {
		return targetField;
	}

	/******
	 *
	 * <p> Method: getGeneratedText() </p>
	 *
	 * <p> Description: Returns the original text created by the shared AI
	 * service. </p>
	 *
	 * @return original generated suggestion
	 *
	 */
	public String getGeneratedText() {
		return generatedText;
	}

	/******
	 *
	 * <p> Method: buildUpdatedValue() </p>
	 *
	 * <p> Description: Prepares the Curator-reviewed suggestion for the selected
	 * field. The suggestion can replace the current text or be added after it.
	 * This method only returns the prepared value and does not save it. </p>
	 *
	 * @param currentValue current text in the selected form field
	 * @param reviewedSuggestion suggestion after any Curator changes
	 * @param mode selected replacement or addition option
	 *
	 * @return prepared field value for the existing Update Lesson form
	 *
	 * @throws IllegalArgumentException when the mode or reviewed suggestion is missing
	 *
	 */
	public String buildUpdatedValue(
			String currentValue,
			String reviewedSuggestion,
			ApplicationMode mode) {

		// Requires the Curator to select how the suggestion will be applied
		if (mode == null) {
			throw new IllegalArgumentException("Select how the suggestion should be applied");
		}

		// Cleans the reviewed text according to the selected field type
		String cleanedSuggestion = cleanSuggestion(reviewedSuggestion);

		// Replaces the current field when the Curator selects Replace
		if (mode == ApplicationMode.REPLACE) return cleanedSuggestion;

		// Treats a missing current value as an empty field
		String cleanedCurrent = currentValue == null ? "" : currentValue.trim();

		// Returns only the suggestion when the current field is empty
		if (cleanedCurrent.isEmpty()) return cleanedSuggestion;

		// Keeps an appended Title on one line and within its allowed length
		if (FIELD_TITLE.equals(targetField)) {
			return truncateTitle(cleanedCurrent + " " + cleanedSuggestion);
		}

		// Separates appended Category values with a comma
		if (FIELD_CATEGORY.equals(targetField)) {
			return cleanedCurrent + ", " + cleanedSuggestion;
		}

		// Separates longer field content into readable paragraphs
		return cleanedCurrent + "\n\n" + cleanedSuggestion;
	}

	/******
	 *
	 * <p> Method: cleanSuggestion() </p>
	 *
	 * <p> Description: Validates the reviewed suggestion and applies the formatting
	 * required by the selected field. </p>
	 *
	 * @param suggestion Curator-reviewed suggestion
	 *
	 * @return validated and formatted suggestion
	 *
	 */
	private String cleanSuggestion(String suggestion) {
		String cleanedText = requireText(suggestion, "The reviewed suggestion is empty");

		// Keeps Title and Category values on one line
		if (FIELD_TITLE.equals(targetField) || FIELD_CATEGORY.equals(targetField)) {
			cleanedText = cleanedText.replaceAll("\\s+", " ");
		}

		// Applies the Lesson title length limit before returning the value
		return FIELD_TITLE.equals(targetField) ? truncateTitle(cleanedText) : cleanedText;
	}

	/******
	 *
	 * <p> Method: truncateTitle() </p>
	 *
	 * <p> Description: Keeps a prepared Lesson title within the title length
	 * accepted by the current Lesson implementation. </p>
	 *
	 * @param title prepared Lesson title
	 *
	 * @return title limited to the supported length
	 *
	 */
	private String truncateTitle(String title) {
		if (title.length() <= MAX_TITLE_LENGTH) return title;
		return title.substring(0, MAX_TITLE_LENGTH).trim();
	}

	/******
	 *
	 * <p> Method: requireText() </p>
	 *
	 * <p> Description: Verifies that a required value contains readable text. </p>
	 *
	 * @param value text being checked
	 * @param message error message used when the text is missing
	 *
	 * @return trimmed required text
	 *
	 */
	private static String requireText(String value, String message) {
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalArgumentException(message);
		}
		return value.trim();
	}
}
