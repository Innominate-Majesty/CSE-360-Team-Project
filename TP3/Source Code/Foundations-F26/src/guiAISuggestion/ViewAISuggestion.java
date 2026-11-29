package guiAISuggestion;

import entityClasses.User;
import guiAIEditing.ModelAIEditing.AIAssistAction;
import guiAISuggestion.ModelAISuggestion.ApplicationMode;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/******
 *
 * <p> Title: ViewAISuggestion Class. </p>
 *
 * <p> Description: The JavaFX-based AI Suggestion page. This class displays a
 * generated suggestion, allows the Curator to review or edit it, and returns
 * accepted text to the selected field in the existing Update Lesson form. The
 * page does not save the Lesson or Experience information. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
	 * @version 1.0         2026-11-26 Initial AI suggestion view version
	 * @version 1.1         2026-11-29 Expanded review fields to show all text
 *
 */

public class ViewAISuggestion {

	// Defines the muted sage page background
	private static final String PAGE_BACKGROUND = "#F1F4F0";

	// Defines the white surface color used by cards and controls
	private static final String SURFACE_COLOR = "#FFFFFF";

	// Defines the dark sage accent color
	private static final String ACCENT_COLOR = "#405D52";

	// Defines the darker sage color displayed on primary button hover
	private static final String ACCENT_HOVER = "#334C43";

	// Defines the soft sage hover color
	private static final String HOVER_BACKGROUND = "#E1E9E4";

	// Defines the primary text color
	private static final String PRIMARY_TEXT = "#203029";

	// Defines the secondary text color
	private static final String SECONDARY_TEXT = "#65736B";

	// Defines the subtle border color
	private static final String BORDER_COLOR = "#CAD7D0";

	// Defines the error text color
	private static final String ERROR_COLOR = "#B33A3A";

	/******
	 *
	 * <p> Interface: SuggestionAppliedHandler </p>
	 *
	 * <p> Description: Defines the callback used to return accepted suggestion
	 * text to the selected field in the existing Update Lesson form. </p>
	 *
	 */
	@FunctionalInterface
	public interface SuggestionAppliedHandler {

		/******
		 *
		 * <p> Method: handle() </p>
		 *
		 * <p> Description: Receives the selected field and prepared value after the
		 * Curator accepts the suggestion. </p>
		 *
		 * @param targetField Lesson or Experience field receiving the suggestion
		 * @param updatedValue prepared text returned to the Update Lesson form
		 *
		 */
		void handle(String targetField, String updatedValue);
	}

	/******
	 *
	 * <p> Constructor: ViewAISuggestion() </p>
	 *
	 * <p> Description: Creates the AI Suggestion View. The display operation is
	 * static, so the application does not need to create an instance. </p>
	 *
	 */
	public ViewAISuggestion() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: displayAISuggestion() </p>
	 *
	 * <p> Description: Displays a completed AI suggestion for Curator review. The
	 * Curator can edit the suggestion and choose whether it replaces or is added
	 * to the current field. Accepted text is returned through a callback and is
	 * not saved by this page. </p>
	 *
	 * @param owner window that owns the AI Suggestion page
	 * @param curator active user reviewing the AI suggestion
	 * @param action AI assistance option that produced the suggestion
	 * @param targetField Lesson or Experience field selected by the Curator
	 * @param currentValue current text in the selected Update Lesson field
	 * @param generatedText text returned by the shared AI service
	 * @param onSuggestionApplied operation receiving the accepted field value
	 *
	 */
	public static void displayAISuggestion(
			Stage owner,
			User curator,
			AIAssistAction action,
			String targetField,
			String currentValue,
			String generatedText,
			SuggestionAppliedHandler onSuggestionApplied) {

		// Creates the separate AI Suggestion window
		Stage suggestionStage = new Stage();
		suggestionStage.setTitle("Review AI Suggestion");
		suggestionStage.setMinWidth(700);
		suggestionStage.setMinHeight(650);

		// Keeps the AI workflow connected to the Update Lesson page
		if (owner != null) {
			suggestionStage.initOwner(owner);
			suggestionStage.initModality(Modality.WINDOW_MODAL);
		} else {
			suggestionStage.initModality(Modality.APPLICATION_MODAL);
		}

		// Creates the page heading
		Label heading = new Label("Review AI Suggestion");
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 26;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";");

		// Explains that the Curator keeps control of the final wording
		Label description = new Label(
				"Review and edit the generated text before returning it to the lesson");
		description.setWrapText(true);
		description.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 13;"
				+ "-fx-text-fill: " + SECONDARY_TEXT + ";");

		// Displays the selected action and target field
		Label actionContext = new Label(
				readableAction(action) + "  •  " + readableValue(targetField, "Unknown Field"));
		actionContext.setWrapText(true);
		actionContext.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");

		// Displays the current field text without allowing changes in this copy
		Label currentLabel = createFieldLabel("CURRENT FIELD TEXT");
		TextArea currentText = new TextArea(readableValue(currentValue, "No current text"));
		currentText.setEditable(false);
		currentText.setWrapText(true);
		currentText.setPrefRowCount(4);
		currentText.setStyle(createReadOnlyTextAreaStyle());
		configureExpandingTextArea(currentText, 4);

		// Displays the generated suggestion for Curator review and editing
		Label suggestionLabel = createFieldLabel("AI SUGGESTION");
		TextArea suggestionText = new TextArea(generatedText);
		suggestionText.setPromptText("Review or edit the generated suggestion");
		suggestionText.setWrapText(true);
		suggestionText.setPrefRowCount(9);
		suggestionText.setStyle(createTextAreaStyle());
		configureExpandingTextArea(suggestionText, 9);

		// Groups the current and suggested text inside a white card
		VBox reviewCard = new VBox(
				9,
				currentLabel,
				currentText,
				suggestionLabel,
				suggestionText);
		reviewCard.setPadding(new Insets(18));
		reviewCard.setStyle(createCardStyle());

		// Creates the application mode selector
		Label modeLabel = createFieldLabel("HOW TO APPLY");
		ComboBox<ApplicationMode> applicationMode = new ComboBox<>();
		applicationMode.getItems().addAll(ApplicationMode.values());
		applicationMode.setValue(ApplicationMode.REPLACE);
		applicationMode.setMaxWidth(Double.MAX_VALUE);
		applicationMode.setStyle(createInputStyle());
		applicationMode.setConverter(createModeConverter());

		// Explains that accepting a suggestion does not save the lesson
		Label saveNotice = new Label(
				"The suggestion will return to Update Lesson. Use the Update button there to save it");
		saveNotice.setWrapText(true);
		saveNotice.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-text-fill: " + SECONDARY_TEXT + ";");

		// Groups the application choice and save notice
		VBox applicationCard = new VBox(9, modeLabel, applicationMode, saveNotice);
		applicationCard.setPadding(new Insets(18));
		applicationCard.setStyle(createCardStyle());

		// Displays readable validation errors
		Label status = new Label("");
		status.setWrapText(true);
		status.setMinHeight(28);
		status.setStyle(createStatusStyle(ERROR_COLOR));

		// Creates the page actions
		Button cancelButton = new Button("Cancel");
		Button applyButton = new Button("Apply Suggestion");
		styleSecondaryButton(cancelButton);
		stylePrimaryButton(applyButton);

		// Arranges the actions in the lower-right corner
		HBox footer = new HBox(10, cancelButton, applyButton);
		footer.setAlignment(Pos.CENTER_RIGHT);

		// Arranges the complete AI Suggestion page
		VBox content = new VBox(
				15,
				heading,
				description,
				actionContext,
				reviewCard,
				applicationCard,
				status,
				footer);
		content.setPadding(new Insets(28));
		content.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");

		// Allows the review page to remain usable on a smaller screen
		ScrollPane scrollPane = new ScrollPane(content);
		scrollPane.setFitToWidth(true);
		scrollPane.setStyle(
				"-fx-background-color: " + PAGE_BACKGROUND + ";"
				+ "-fx-background: " + PAGE_BACKGROUND + ";");
		VBox.setVgrow(reviewCard, Priority.ALWAYS);

		// Attempts to create the immutable suggestion result
		ModelAISuggestion suggestion = createSuggestion(
				curator,
				action,
				targetField,
				generatedText,
				status,
				applyButton);

		// Returns the reviewed suggestion to the existing Update Lesson form
		applyButton.setOnAction((_) -> applySuggestion(
				suggestionStage,
				curator,
				suggestion,
				currentValue,
				suggestionText,
				applicationMode,
				status,
				onSuggestionApplied));

		// Closes the review page without changing the Update Lesson form
		cancelButton.setOnAction((_) -> suggestionStage.close());

		// Displays the completed page
		suggestionStage.setScene(new Scene(scrollPane, 760, 720));
		suggestionStage.show();
	}

	/******
	 *
	 * <p> Method: createSuggestion() </p>
	 *
	 * <p> Description: Asks the Controller to create the immutable suggestion
	 * result and displays a readable error when the result is invalid. </p>
	 *
	 * @param curator active user reviewing the AI suggestion
	 * @param action AI assistance option that produced the suggestion
	 * @param targetField Lesson or Experience field selected by the Curator
	 * @param generatedText text returned by the shared AI service
	 * @param status label displaying validation errors
	 * @param applyButton button disabled when the suggestion is invalid
	 *
	 * @return completed suggestion Model or null when validation fails
	 *
	 */
	private static ModelAISuggestion createSuggestion(
			User curator,
			AIAssistAction action,
			String targetField,
			String generatedText,
			Label status,
			Button applyButton) {

		try {
			// Delegates suggestion validation and creation to the Controller
			return ControllerAISuggestion.createSuggestion(
					curator,
					action,
					targetField,
					generatedText);

		} catch (IllegalArgumentException exception) {
			// Keeps an invalid suggestion from being applied
			status.setText(exception.getMessage());
			applyButton.setDisable(true);
			return null;
		}
	}

	/******
	 *
	 * <p> Method: applySuggestion() </p>
	 *
	 * <p> Description: Sends the reviewed suggestion and application choice to the
	 * Controller. A valid result closes this page and is returned to the existing
	 * Update Lesson form without saving it. </p>
	 *
	 * @param suggestionStage window containing the AI Suggestion page
	 * @param curator active user applying the AI suggestion
	 * @param suggestion Model containing the completed AI suggestion
	 * @param currentValue current text in the selected Update Lesson field
	 * @param suggestionText field containing the Curator-reviewed suggestion
	 * @param applicationMode selected replacement or addition option
	 * @param status label displaying validation errors
	 * @param onSuggestionApplied operation receiving the accepted field value
	 *
	 */
	private static void applySuggestion(
			Stage suggestionStage,
			User curator,
			ModelAISuggestion suggestion,
			String currentValue,
			TextArea suggestionText,
			ComboBox<ApplicationMode> applicationMode,
			Label status,
			SuggestionAppliedHandler onSuggestionApplied) {

		// Prevents accepted text from being lost without a connected Update form
		if (onSuggestionApplied == null) {
			status.setText("The Update Lesson form is not connected");
			return;
		}

		// Delegates validation and field preparation to the Controller
		ControllerAISuggestion.handleApplySuggestion(
				curator,
				suggestion,
				currentValue,
				suggestionText.getText(),
				applicationMode.getValue(),
				updatedValue -> {
					// Closes this page before returning text to the Update Lesson form
					suggestionStage.close();
					onSuggestionApplied.handle(suggestion.getTargetField(), updatedValue);
				},
				status::setText);
	}

	/******
	 *
	 * <p> Method: createFieldLabel() </p>
	 *
	 * <p> Description: Creates a consistent label for an AI Suggestion field. </p>
	 *
	 * @param text field name displayed by the label
	 * @return styled field label
	 *
	 */
	private static Label createFieldLabel(String text) {
		Label label = new Label(text);
		label.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");
		return label;
	}

	/******
	 *
	 * <p> Method: stylePrimaryButton() </p>
	 *
	 * <p> Description: Applies the primary sage style and hover behavior to a
	 * button. </p>
	 *
	 * @param button button receiving the primary style
	 *
	 */
	private static void stylePrimaryButton(Button button) {
		button.setStyle(createPrimaryButtonStyle(ACCENT_COLOR));
		button.setOnMouseEntered(
				(_) -> button.setStyle(createPrimaryButtonStyle(ACCENT_HOVER)));
		button.setOnMouseExited(
				(_) -> button.setStyle(createPrimaryButtonStyle(ACCENT_COLOR)));
	}

	/******
	 *
	 * <p> Method: styleSecondaryButton() </p>
	 *
	 * <p> Description: Applies the secondary sage style and hover behavior to a
	 * button. </p>
	 *
	 * @param button button receiving the secondary style
	 *
	 */
	private static void styleSecondaryButton(Button button) {
		button.setStyle(createSecondaryButtonStyle(SURFACE_COLOR));
		button.setOnMouseEntered(
				(_) -> button.setStyle(createSecondaryButtonStyle(HOVER_BACKGROUND)));
		button.setOnMouseExited(
				(_) -> button.setStyle(createSecondaryButtonStyle(SURFACE_COLOR)));
	}

	/******
	 *
	 * <p> Method: createPrimaryButtonStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by a primary button. </p>
	 *
	 * @param background background color used by the button
	 * @return completed primary button style
	 *
	 */
	private static String createPrimaryButtonStyle(String background) {
		return "-fx-background-color: " + background + ";"
				+ "-fx-text-fill: white;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 10 14 10 14;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-cursor: hand;";
	}

	/******
	 *
	 * <p> Method: createSecondaryButtonStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by a secondary button. </p>
	 *
	 * @param background background color used by the button
	 * @return completed secondary button style
	 *
	 */
	private static String createSecondaryButtonStyle(String background) {
		return "-fx-background-color: " + background + ";"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 10 14 10 14;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-cursor: hand;";
	}

	/******
	 *
	 * <p> Method: createInputStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by the application mode
	 * selector. </p>
	 *
	 * @return completed application mode selector style
	 *
	 */
	private static String createInputStyle() {
		return "-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 5 8 5 8;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;";
	}

	/******
	 *
	 * <p> Method: createTextAreaStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by the editable suggestion
	 * field. </p>
	 *
	 * @return completed editable text-area style
	 *
	 */
	private static String createTextAreaStyle() {
		return "-fx-control-inner-background: " + SURFACE_COLOR + ";"
				+ "-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-focus-color: transparent;"
				+ "-fx-faint-focus-color: transparent;";
	}

	/******
	 *
	 * <p> Method: createReadOnlyTextAreaStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by the read-only current-text
	 * field. </p>
	 *
	 * @return completed read-only text-area style
	 *
	 */
	private static String createReadOnlyTextAreaStyle() {
		return "-fx-control-inner-background: " + PAGE_BACKGROUND + ";"
				+ "-fx-background-color: " + PAGE_BACKGROUND + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-text-fill: " + SECONDARY_TEXT + ";"
				+ "-fx-focus-color: transparent;"
				+ "-fx-faint-focus-color: transparent;";
	}

	/******
	 *
	 * <p> Method: configureExpandingTextArea() </p>
	 *
	 * <p> Description: Expands a review field to display all wrapped text so the
	 * AI Suggestion page scrolls instead of the individual text field. </p>
	 *
	 * @param area review field being configured
	 * @param minimumRows minimum number of visible text rows
	 *
	 */
	private static void configureExpandingTextArea(TextArea area, int minimumRows) {
		double minimumHeight = 18 + minimumRows * 20.0;
		area.setMinHeight(minimumHeight);
		area.setMaxHeight(Double.MAX_VALUE);

		// Measures the wrapped text and gives the field enough vertical space
		Runnable resize = () -> {
			String content = area.getText();
			if (content == null || content.isEmpty()) {
				content = area.getPromptText() == null ? "" : area.getPromptText();
			}

			Text measurement = new Text(content);
			measurement.setFont(area.getFont());
			double wrappingWidth = area.getWidth() > 80
					? area.getWidth() - 28
					: 600;
			measurement.setWrappingWidth(Math.max(120, wrappingWidth));
			area.setPrefHeight(Math.max(
					minimumHeight,
					measurement.getLayoutBounds().getHeight() + 30));
			area.setScrollTop(0);
		};

		// Recalculates the height when either the text or available width changes
		area.textProperty().addListener((_, _, _) -> resize.run());
		area.widthProperty().addListener((_, _, _) -> resize.run());
		resize.run();
	}

	/******
	 *
	 * <p> Method: createCardStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by a review card. </p>
	 *
	 * @return completed review-card style
	 *
	 */
	private static String createCardStyle() {
		return "-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 10;"
				+ "-fx-background-radius: 10;";
	}

	/******
	 *
	 * <p> Method: createStatusStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by validation errors. </p>
	 *
	 * @param textColor color used to display the status message
	 * @return completed status-label style
	 *
	 */
	private static String createStatusStyle(String textColor) {
		return "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + textColor + ";";
	}

	/******
	 *
	 * <p> Method: createModeConverter() </p>
	 *
	 * <p> Description: Creates the converter that displays readable application
	 * option names in the selector. </p>
	 *
	 * @return converter for application mode values
	 *
	 */
	private static StringConverter<ApplicationMode> createModeConverter() {
		return new StringConverter<>() {
			@Override
			public String toString(ApplicationMode mode) {
				return mode == null ? "" : mode.getLabel();
			}

			@Override
			public ApplicationMode fromString(String text) {
				return null;
			}
		};
	}

	/******
	 *
	 * <p> Method: readableAction() </p>
	 *
	 * <p> Description: Returns the readable AI action name or a fallback when the
	 * action is missing. </p>
	 *
	 * @param action AI assistance option being displayed
	 * @return readable action name or fallback text
	 *
	 */
	private static String readableAction(AIAssistAction action) {
		return action == null ? "AI Suggestion" : action.getLabel();
	}

	/******
	 *
	 * <p> Method: readableValue() </p>
	 *
	 * <p> Description: Returns trimmed text or a readable fallback when the value
	 * is empty. </p>
	 *
	 * @param value text being displayed
	 * @param fallback text displayed when the value is empty
	 * @return trimmed value or the fallback text
	 *
	 */
	private static String readableValue(String value, String fallback) {
		return value == null || value.isBlank() ? fallback : value.trim();
	}
}
