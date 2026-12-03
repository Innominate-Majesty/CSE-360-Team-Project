package guiCreateLesson;

import entityClasses.User;
import guiCreateLesson.ModelCreateLesson.AIAssistAction;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.scene.Node;
import javafx.stage.Stage;

/*******
 *
 * <p> Title: ViewCreateLesson Class. </p>
 *
 * <p> Description: The JavaFX-based Create Lesson View. This class displays the
 * Lesson Details and Experience sections and forwards submitted values to the
 * Controller for validation and storage. </p>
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

public class ViewCreateLesson {

	// Defines the page background color
	private static final String PAGE_BACKGROUND = "#F1F4F0";

	// Defines the primary text color
	private static final String PRIMARY_TEXT = "#203029";

	// Defines the primary sage action color
	private static final String ACCENT_COLOR = "#405D52";

	// Defines the form border color
	private static final String BORDER_COLOR = "#CAD7D0";
	
	// Target field options available in the AI Assistant selector
	private static final String FIELD_TITLE = "Title";
	private static final String FIELD_CATEGORY = "Category";
	private static final String FIELD_PROBLEM = "Problem Description";
	private static final String FIELD_SOLUTION = "Solution";
	private static final String FIELD_WHAT_WAS_DONE = "What Was Done";
	private static final String FIELD_HOW_IT_WAS_DONE = "How It Was Done";
	private static final String FIELD_TEAM_EFFORT = "Team Effort";

	// Form controls accessed by AI Assistant helpers
	private static TextField titleField;
	private static TextField categoryField;
	private static TextArea problemArea;
	private static TextArea solutionArea;
	private static TextArea whatWasDoneArea;
	private static TextArea howItWasDoneArea;
	private static TextArea teamEffortArea;

	// Stores the lesson's one-word tag and the button that asks the AI for one
	private static TextField tagField;
	private static Button suggestTagBtn;

	// AI Assistant controls
	private static ComboBox<String> targetFieldCombo;
	private static TextField aiNotesField;
	private static TextArea aiSuggestionArea;
	private static Label aiStatusLabel;
	private static Button writeBtn;
	private static Button brainstormBtn;
	private static Button examplesBtn;
	private static Button improveBtn;
	private static Button applyBtn;
	private static Button appendBtn;

	/******
	 *
	 * <p> Constructor: ViewCreateLesson() </p>
	 *
	 * <p> Description: Creates the Create Lesson View. The display operation is
	 * static, so the application does not need to instantiate this class. </p>
	 *
	 */
	public ViewCreateLesson() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: displayCreateLesson() </p>
	 *
	 * <p> Description: Displays the Create Lesson form using the Contributor sage
	 * theme and connects its actions to the Create Lesson Controller. </p>
	 *
	 * @param owner Contributor Home window that owns this form
	 * @param user active contributor creating the lesson
	 * @param onCreated operation used to refresh the Contributor Home page
	 *
	 */
	public static void displayCreateLesson(
			Stage owner,
			User user,
			Runnable onCreated) {

		// Creates the Create Lesson window
		Stage createStage = new Stage();

		// Keeps the form associated with the Contributor Home page
		createStage.initModality(Modality.WINDOW_MODAL);

		// Sets the Contributor Home page as the owner when available
		if (owner != null) {
			createStage.initOwner(owner);
		}

		// Sets the form-window title
		createStage.setTitle("Create Lesson");

		// Creates the two-column form layout
		GridPane grid = new GridPane();
		grid.setHgap(14);
		grid.setVgap(10);
		grid.setPadding(new Insets(24));
		grid.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");

		// Creates the main form heading
		Label heading = new Label("Create a Lesson");
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 24;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";");

		// Creates the two form-section headings
		Label lessonHeading = createSectionLabel("LESSON DETAILS");
		Label experienceHeading = createSectionLabel("EXPERIENCE");
		Label aiHeading = createSectionLabel("AI ASSISTANT");

		// Creates the Lesson Details controls
		titleField = new TextField();
		categoryField = new TextField();
		TextField author = new TextField(user == null ? "" : user.getUserName());
		problemArea = createTextArea("Describe the problem or situation", 2);
		solutionArea = createTextArea("Describe the solution or lesson learned", 2);

		// Provides instructions for the Lesson Details controls
		titleField.setPromptText("A clear title between 5 and 100 characters");
		categoryField.setPromptText("Example: Testing, Teamwork, or Design");

		// Prevents the contributor from changing the Author
		author.setEditable(false);

		// Creates the optional Tag field; the AI Assistant can suggest a value for it
		tagField = new TextField();
		tagField.setPromptText("Optional: one word, such as Testing or Planning");

		// Creates the Experience controls
		TextField time = new TextField("0");
		whatWasDoneArea = createTextArea("What was done?", 2);
		howItWasDoneArea = createTextArea("How was it done?", 2);
		teamEffortArea = createTextArea("How did the team contribute?", 2);

		// Explains the expected Time Spent value
		time.setPromptText("Hours spent");

		// Styles the single-line form controls
		styleTextField(titleField);
		styleTextField(categoryField);
		styleTextField(author);
		styleTextField(time);
		styleTextField(tagField);

		// Gives the read-only Author field a distinct appearance
		author.setStyle(
				author.getStyle()
				+ "-fx-opacity: 0.75;"
				+ "-fx-background-color: #E8EDE9;");

		// Adds the headings and fields to the form
		grid.add(heading, 0, 0, 2, 1);
		grid.add(lessonHeading, 0, 1, 2, 1);
		addFormRow(grid, "Title", titleField, 2);
		addFormRow(grid, "Category", categoryField, 3);
		addFormRow(grid, "Author", author, 4);
		addFormRow(grid, "Problem Description", problemArea, 5);
		addFormRow(grid, "Solution", solutionArea, 6);
		addFormRow(grid, "Tag (Optional)", tagField, 7);
		grid.add(experienceHeading, 0, 8, 2, 1);
		addFormRow(grid, "Time Spent (hours)", time, 9);
		addFormRow(grid, "What Was Done", whatWasDoneArea, 10);
		addFormRow(grid, "How It Was Done", howItWasDoneArea, 11);
		addFormRow(grid, "Team Effort", teamEffortArea, 12);

		// Builds the AI Assistant section
		grid.add(aiHeading, 0, 13, 2, 1);

		targetFieldCombo = new ComboBox<>(FXCollections.observableArrayList(
				FIELD_TITLE,
				FIELD_CATEGORY,
				FIELD_PROBLEM,
				FIELD_SOLUTION,
				FIELD_WHAT_WAS_DONE,
				FIELD_HOW_IT_WAS_DONE,
				FIELD_TEAM_EFFORT));
		targetFieldCombo.setValue(FIELD_PROBLEM);
		targetFieldCombo.setPrefWidth(455);
		targetFieldCombo.setStyle(
				"-fx-background-color: white;"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;");
		addFormRow(grid, "Target Field", targetFieldCombo, 14);

		aiNotesField = new TextField();
		aiNotesField.setPromptText("Optional topic, focus area, or prompt for AI...");
		styleTextField(aiNotesField);
		addFormRow(grid, "AI Prompt / Notes", aiNotesField, 15);

		writeBtn = new Button("Write Draft");
		brainstormBtn = new Button("Brainstorm");
		examplesBtn = new Button("Create Examples");
		improveBtn = new Button("Improve Lesson");
		suggestTagBtn = new Button("Suggest Tag");
		styleSecondaryButton(suggestTagBtn);
		styleSecondaryButton(writeBtn);
		styleSecondaryButton(brainstormBtn);
		styleSecondaryButton(examplesBtn);
		styleSecondaryButton(improveBtn);

		aiStatusLabel = new Label("");
		aiStatusLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");

		HBox aiButtonsRow = new HBox(8, writeBtn, brainstormBtn, examplesBtn, improveBtn);
		aiButtonsRow.setAlignment(Pos.CENTER_LEFT);

		// Places Suggest Tag on its own row because it fills the Tag field directly
		HBox tagSuggestionRow = new HBox(8, suggestTagBtn);
		tagSuggestionRow.setAlignment(Pos.CENTER_LEFT);

		aiSuggestionArea = createTextArea(
				"AI suggestions appear here. You can edit them directly or apply/append to a field.",
				3);

		applyBtn = new Button("Replace Target");
		appendBtn = new Button("Append to Target");
		Button clearSuggestionBtn = new Button("Clear");
		stylePrimaryButton(applyBtn);
		styleSecondaryButton(appendBtn);
		styleSecondaryButton(clearSuggestionBtn);

		HBox suggestionActions = new HBox(8, applyBtn, appendBtn, clearSuggestionBtn);
		suggestionActions.setAlignment(Pos.CENTER_RIGHT);

		VBox aiPanel = new VBox(8, aiButtonsRow, tagSuggestionRow, aiStatusLabel,
				aiSuggestionArea, suggestionActions);
		aiPanel.setPadding(new Insets(10));
		aiPanel.setStyle(
				"-fx-background-color: #E8EFEA;"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;");
		addFormRow(grid, "AI Workspace", aiPanel, 16);

		// Connects AI Assistant buttons
		writeBtn.setOnAction((_) -> triggerAIAssist(createStage, AIAssistAction.WRITE));
		brainstormBtn.setOnAction((_) -> triggerAIAssist(createStage, AIAssistAction.BRAINSTORM));
		examplesBtn.setOnAction((_) -> triggerAIAssist(createStage, AIAssistAction.EXAMPLES));
		improveBtn.setOnAction((_) -> triggerAIAssist(createStage, AIAssistAction.IMPROVE));

		applyBtn.setOnAction((_) -> applySuggestionToTarget(false));
		appendBtn.setOnAction((_) -> applySuggestionToTarget(true));
		clearSuggestionBtn.setOnAction((_) -> aiSuggestionArea.clear());

		// Asks the AI for a one-word tag using the Lesson Details entered so far
		suggestTagBtn.setOnAction((_) -> ControllerCreateLesson.handleSuggestTag(
				createStage,
				titleField.getText(),
				categoryField.getText(),
				problemArea.getText(),
				solutionArea.getText()));

		// Creates and styles the form actions
		Button cancel = new Button("Cancel");
		Button create = new Button("Create Lesson");
		styleSecondaryButton(cancel);
		stylePrimaryButton(create);

		// Arranges the form actions on the right
		HBox actions = new HBox(10, cancel, create);
		actions.setAlignment(Pos.CENTER_RIGHT);
		grid.add(actions, 1, 17);

		// Closes the form without creating records
		cancel.setOnAction((_) -> createStage.close());

		// Sends the entered values to the Controller
		create.setOnAction((_) -> ControllerCreateLesson.handleCreateLesson(
				createStage,
				author.getText(),
				titleField.getText(),
				categoryField.getText(),
				problemArea.getText(),
				solutionArea.getText(),
				time.getText(),
				whatWasDoneArea.getText(),
				howItWasDoneArea.getText(),
				teamEffortArea.getText(),
				tagField.getText(),
				onCreated));

		// Makes the complete form scrollable
		ScrollPane formScroll = new ScrollPane(grid);
		formScroll.setFitToWidth(true);
		formScroll.setStyle(
				"-fx-background-color: " + PAGE_BACKGROUND + ";"
				+ "-fx-background: " + PAGE_BACKGROUND + ";"
				+ "-fx-border-color: transparent;");

		// Displays the Create Lesson form
		createStage.setScene(new Scene(formScroll, 730, 740));
		createStage.show();
	}
	
	/******
	 *
	 * <p> Method: triggerAIAssist() </p>
	 *
	 * <p> Description: Collects current form values and optional AI notes and
	 * forwards them to ControllerCreateLesson.handleAIAssist(). </p>
	 *
	 * @param stage window containing the Create Lesson form
	 * @param action AI assistance mode selected by the contributor
	 *
	 */
	private static void triggerAIAssist(Stage stage, AIAssistAction action) {
		ControllerCreateLesson.handleAIAssist(
				stage,
				action,
				targetFieldCombo.getValue(),
				titleField.getText(),
				categoryField.getText(),
				problemArea.getText(),
				solutionArea.getText(),
				whatWasDoneArea.getText(),
				howItWasDoneArea.getText(),
				teamEffortArea.getText(),
				aiNotesField.getText());
	}
	
	/******
	 *
	 * <p> Method: setAILoadingState() </p>
	 *
	 * <p> Description: Enables or disables AI action controls while a request is
	 * running and updates the status label without locking manual form fields. </p>
	 *
	 * @param loading true while an AI request is in progress
	 * @param statusText status message shown beside the AI action buttons
	 *
	 */
	protected static void setAILoadingState(boolean loading, String statusText) {
		if (writeBtn != null) writeBtn.setDisable(loading);
		if (brainstormBtn != null) brainstormBtn.setDisable(loading);
		if (examplesBtn != null) examplesBtn.setDisable(loading);
		if (improveBtn != null) improveBtn.setDisable(loading);
		if (suggestTagBtn != null) suggestTagBtn.setDisable(loading);
		if (applyBtn != null) applyBtn.setDisable(loading);
		if (appendBtn != null) appendBtn.setDisable(loading);
		if (aiStatusLabel != null) {
			aiStatusLabel.setText(statusText == null ? "" : statusText);
		}
	}

	/******
	 *
	 * <p> Method: setTagLoadingState() </p>
	 *
	 * <p> Description: Disables the Suggest Tag button and shows a working
	 * status in the AI Assistant section while the AI is choosing a tag. </p>
	 *
	 * @param loading true while a tag suggestion is in progress
	 *
	 */
	protected static void setTagLoadingState(boolean loading) {
		if (suggestTagBtn != null) {
			suggestTagBtn.setDisable(loading);
			suggestTagBtn.setText(loading ? "Suggesting..." : "Suggest Tag");
		}
		if (aiStatusLabel != null && loading) {
			aiStatusLabel.setText("Suggesting a tag...");
		}
	}

	/******
	 *
	 * <p> Method: displaySuggestedTag() </p>
	 *
	 * <p> Description: Places the suggested tag in the optional Tag field, where
	 * the contributor can keep, edit, or clear it before saving. </p>
	 *
	 * @param tag one-word tag suggested by the AI or built from the category
	 *
	 */
	protected static void displaySuggestedTag(String tag) {
		if (tagField != null && tag != null) {
			tagField.setText(tag);
		}
		if (aiStatusLabel != null && tag != null) {
			aiStatusLabel.setText("Tag \"" + tag + "\" added to the optional Tag field. "
					+ "Edit or clear it before saving if you like.");
		}
	}

	/******
	 *
	 * <p> Method: displayAISuggestion() </p>
	 *
	 * <p> Description: Displays generated AI text in the suggestion preview area
	 * so the contributor can review, edit, or apply it manually. </p>
	 *
	 * @param action completed AI assistance action
	 * @param targetField target field chosen in the selector
	 * @param generatedText text returned by the AI service
	 *
	 */
	protected static void displayAISuggestion(
			AIAssistAction action,
			String targetField,
			String generatedText) {

		if (aiSuggestionArea != null) {
			aiSuggestionArea.setText(generatedText);
		}
		if (aiStatusLabel != null) {
			aiStatusLabel.setText(action.getLabel() + " ready for '" + targetField
					+ "' — review, edit, or apply below.");
		}
	}

	/******
	 *
	 * <p> Method: applySuggestionToTarget() </p>
	 *
	 * <p> Description: Replaces or appends the current AI suggestion text into
	 * the selected form field. </p>
	 *
	 * @param append true to append after existing field text; false to replace
	 *
	 */
	private static void applySuggestionToTarget(boolean append) {
		if (aiSuggestionArea == null || targetFieldCombo == null) return;

		String suggestion = aiSuggestionArea.getText();
		if (suggestion == null || suggestion.isBlank()) return;

		String cleanSuggestion = suggestion.trim();
		String selectedField = targetFieldCombo.getValue();

		switch (selectedField) {
		case FIELD_TITLE:
			String singleLineTitle = cleanSuggestion.replaceAll("\\s+", " ");
			if (singleLineTitle.length() > 100) {
				singleLineTitle = singleLineTitle.substring(0, 100).trim();
			}
			titleField.setText(append && !titleField.getText().isBlank()
					? truncateTitle(titleField.getText().trim() + " " + singleLineTitle)
					: singleLineTitle);
			break;
		case FIELD_CATEGORY:
			categoryField.setText(append && !categoryField.getText().isBlank()
					? categoryField.getText().trim() + ", " + cleanSuggestion.replaceAll("\\s+", " ")
					: cleanSuggestion.replaceAll("\\s+", " "));
			break;
		case FIELD_PROBLEM:
			updateArea(problemArea, cleanSuggestion, append);
			break;
		case FIELD_SOLUTION:
			updateArea(solutionArea, cleanSuggestion, append);
			break;
		case FIELD_WHAT_WAS_DONE:
			updateArea(whatWasDoneArea, cleanSuggestion, append);
			break;
		case FIELD_HOW_IT_WAS_DONE:
			updateArea(howItWasDoneArea, cleanSuggestion, append);
			break;
		case FIELD_TEAM_EFFORT:
			updateArea(teamEffortArea, cleanSuggestion, append);
			break;
		default:
			break;
		}
	}

	/******
	 *
	 * <p> Method: updateArea() </p>
	 *
	 * <p> Description: Updates a multiline TextArea by replacing or appending text. </p>
	 *
	 * @param area target TextArea control
	 * @param text text to insert
	 * @param append true to append after existing text; false to overwrite
	 *
	 */
	private static void updateArea(TextArea area, String text, boolean append) {
		if (area == null) return;
		if (append && !area.getText().isBlank()) {
			area.setText(area.getText().trim() + "\n\n" + text);
		} else {
			area.setText(text);
		}
	}

	/******
	 *
	 * <p> Method: truncateTitle() </p>
	 *
	 * <p> Description: Clamps a title string to the 100-character limit. </p>
	 *
	 * @param value candidate title string
	 * @return title string at most 100 characters long
	 *
	 */
	private static String truncateTitle(String value) {
		return value.length() <= 100 ? value : value.substring(0, 100).trim();
	}

	/******
	 *
	 * <p> Method: addFormRow() </p>
	 *
	 * <p> Description: Adds a consistently styled label and input control to one
	 * row of the Create Lesson form. </p>
	 *
	 * @param grid form layout receiving the row
	 * @param labelText text displayed beside the field
	 * @param field input control placed into the form
	 * @param row grid row receiving the controls
	 *
	 */
	private static void addFormRow(
			GridPane grid,
			String labelText,
			Node field,
			int row) {

		// Creates and styles the field label
		Label label = new Label(labelText);
		label.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: #65736B;");

		// Places the label and control in the form row
		grid.add(label, 0, row);
		grid.add(field, 1, row);
	}

	/******
	 *
	 * <p> Method: createTextArea() </p>
	 *
	 * <p> Description: Creates a wrapped multiline field using the Create Lesson
	 * form style. </p>
	 *
	 * @param prompt instruction displayed while the field is empty
	 * @param rows preferred number of visible text rows
	 * @return configured multiline field
	 *
	 */
	private static TextArea createTextArea(String prompt, int rows) {
		TextArea area = new TextArea();
		area.setPromptText(prompt);
		area.setPrefRowCount(rows);
		area.setWrapText(true);
		area.setPrefWidth(455);
		area.setStyle(
				"-fx-control-inner-background: white;"
				+ "-fx-background-color: white;"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-focus-color: transparent;"
				+ "-fx-faint-focus-color: transparent;");
		return area;
	}

	/******
	 *
	 * <p> Method: styleTextField() </p>
	 *
	 * <p> Description: Applies the Create Lesson form style to a single-line
	 * text field. </p>
	 *
	 * @param field text field being styled
	 *
	 */
	private static void styleTextField(TextField field) {
		field.setPrefWidth(455);
		field.setStyle(
				"-fx-background-color: white;"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 8 10 8 10;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-focus-color: transparent;"
				+ "-fx-faint-focus-color: transparent;");
	}

	/******
	 *
	 * <p> Method: createSectionLabel() </p>
	 *
	 * <p> Description: Creates an uppercase heading for a Create Lesson form
	 * section. </p>
	 *
	 * @param text section heading text
	 * @return configured section label
	 *
	 */
	private static Label createSectionLabel(String text) {
		Label label = new Label(text);
		label.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";"
				+ "-fx-padding: 10 0 2 0;");
		return label;
	}

	/******
	 *
	 * <p> Method: stylePrimaryButton() </p>
	 *
	 * <p> Description: Applies the primary sage style to a Create Lesson action. </p>
	 *
	 * @param button primary action button being styled
	 *
	 */
	private static void stylePrimaryButton(Button button) {
		button.setStyle(
				"-fx-background-color: " + ACCENT_COLOR + ";"
				+ "-fx-text-fill: white;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 8 16 8 16;"
				+ "-fx-cursor: hand;");
	}

	/******
	 *
	 * <p> Method: styleSecondaryButton() </p>
	 *
	 * <p> Description: Applies the secondary style to a Create Lesson action. </p>
	 *
	 * @param button secondary action button being styled
	 *
	 */
	private static void styleSecondaryButton(Button button) {
		button.setStyle(
				"-fx-background-color: white;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 8 16 8 16;"
				+ "-fx-cursor: hand;");
	}

	/******
	 *
	 * <p> Method: showMessage() </p>
	 *
	 * <p> Description: Displays a styled success or error message associated with
	 * the Create Lesson form. </p>
	 *
	 * @param owner form that owns the message window
	 * @param title message-window title
	 * @param message information displayed to the contributor
	 * @param error true when the message reports an error
	 *
	 */
	protected static void showMessage(
			Stage owner,
			String title,
			String message,
			boolean error) {

		// Creates and configures the message window
		Stage messageStage = new Stage();
		messageStage.initModality(Modality.WINDOW_MODAL);
		messageStage.initOwner(owner);
		messageStage.setTitle(title);

		// Creates the message heading and details
		Label heading = new Label(title);
		Label details = new Label(message);
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 18;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + (error ? "#B44747" : PRIMARY_TEXT) + ";");
		details.setWrapText(true);
		details.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-text-fill: #65736B;");

		// Creates and configures the Close action
		Button close = new Button("Close");
		stylePrimaryButton(close);
		close.setDefaultButton(true);
		close.setOnAction((_) -> messageStage.close());

		// Arranges and displays the message content
		HBox actions = new HBox(close);
		actions.setAlignment(Pos.CENTER_RIGHT);
		VBox content = new VBox(14, heading, details, actions);
		content.setPadding(new Insets(24));
		content.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");
		messageStage.setScene(new Scene(content, 450, 195));
		messageStage.setResizable(false);
		messageStage.showAndWait();
	}
}
