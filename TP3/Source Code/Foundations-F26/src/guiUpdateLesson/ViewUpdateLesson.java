package guiUpdateLesson;

import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.User;
import guiAIEditing.ViewAIEditing;
import guiAISuggestion.ViewAISuggestion;
import guiUpdateLesson.ModelUpdateLesson.AIAssistAction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

/*******
 *
 * <p> Title: ViewUpdateLesson Class. </p>
 *
 * <p> Description: The JavaFX-based Update Lesson View. This class displays the
 * existing Lesson Details, allows one associated Experience to be selected, and
 * forwards the updated values to the Controller. Curators can also open the AI
 * Editing and AI Suggestion pages before saving an update. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
	 * @version 1.0         2026-10-23 Initial version after MVC refactoring
	 * @version 2.0         2026-11-26 Connected the Curator AI suggestion workflow
	 * @version 2.1         2026-11-29 Expanded multiline fields to show all text
	 * @version 2.2         2026-11-29 Moved AI Suggestions into the top action header
 *
 */

public class ViewUpdateLesson {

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

	// Form controls referenced by AI Assistant helpers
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
	private static Label tagStatusLabel;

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
	 * <p> Constructor: ViewUpdateLesson() </p>
	 *
	 * <p> Description: Creates the Update Lesson View. The display operation is
	 * static, so the application does not need to instantiate this class. </p>
	 *
	 */
	public ViewUpdateLesson() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: displayUpdateLesson() </p>
	 *
	 * <p> Description: Displays a populated Update Lesson form using the Contributor
	 * sage theme and connects its controls to the Update Lesson Controller. </p>
	 *
	 * @param owner window that owns the Update Lesson form
	 * @param user active Contributor or Curator using the Update Lesson form
	 * @param lesson lesson whose details are being updated
	 * @param experiences Experiences associated with the lesson
	 * @param statsVisible true when the Curator allows time and effort to be shown
	 * @param onUpdated operation used to refresh the calling page
	 * @param onCancel operation used to return to the previous page
	 *
	 */
	protected static void displayUpdateLesson(
			Stage owner,
			User user,
			LessonsLearned lesson,
			ExperiencesList experiences,
			boolean statsVisible,
			Runnable onUpdated,
			Runnable onCancel) {

		// Creates and configures the Update Lesson window
		Stage updateStage = new Stage();
		updateStage.initModality(Modality.WINDOW_MODAL);
		if (owner != null) {
			updateStage.initOwner(owner);
		}
		updateStage.setTitle("Update Lesson #" + lesson.getLessonId());

		// Creates the two-column form layout
		GridPane grid = new GridPane();
		grid.setHgap(14);
		grid.setVgap(10);
		grid.setPadding(new Insets(24));
		grid.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");

		// Creates and styles the main heading
		Label heading = new Label("Update Lesson");
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 24;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";");

		// Places the page heading and Curator AI action in the top header
		HBox header = new HBox(16, heading);
		header.setAlignment(Pos.CENTER_LEFT);
		HBox.setHgrow(heading, Priority.ALWAYS);

		// Adds the AI workflow entry point only for an active Curator
		if (user != null && user.getNewCurator()) {
			Button openAIButton = new Button("AI Suggestions");
			stylePrimaryButton(openAIButton);
			openAIButton.setMinWidth(145);
			openAIButton.setPrefWidth(145);
			openAIButton.setMinHeight(36);
			openAIButton.setPrefHeight(36);
			openAIButton.setOnAction((_) -> openAIEditing(updateStage, user));
			header.getChildren().add(openAIButton);
		}

		// Creates the form-section headings
		Label lessonHeading = createSectionLabel("LESSON DETAILS");
		Label experienceHeading = createSectionLabel("EXPERIENCE");

		// Creates and populates the Lesson Details controls

		titleField = new TextField(lesson.getTitle());
		categoryField = new TextField(lesson.getCategory());
		TextField author = new TextField(lesson.getAuthor());
		problemArea = createTextArea("Describe the problem or situation", 2);
		solutionArea = createTextArea("Describe the solution or lesson learned", 2);
		problemArea.setText(lesson.getProblemDescription());
		solutionArea.setText(lesson.getSolution());
		author.setEditable(false);

		// Creates the optional Tag field, filled with the saved tag
		tagField = new TextField(lesson.getTag());
		tagField.setPromptText("Optional: one word, such as Testing or Planning");

		// Creates the Experience controls
		ComboBox<Integer> experienceId = new ComboBox<>();
		TextField time = new TextField();
		whatWasDoneArea = createTextArea("What was done?", 2);
		howItWasDoneArea = createTextArea("How was it done?", 2);
		teamEffortArea = createTextArea("How did the team contribute?", 2);
		experienceId.setPromptText("Select an Experience");
		time.setPromptText("Hours spent");

		// Styles the Lesson and Experience controls
		styleTextField(titleField);
		styleTextField(categoryField);
		styleTextField(author);
		styleTextField(time);
		styleTextField(tagField);
		styleComboBox(experienceId);
		author.setStyle(
				author.getStyle()
				+ "-fx-opacity: 0.75;"
				+ "-fx-background-color: #E8EDE9;");

		// Applies the existing Lesson locking behavior
		if (lesson.isTitleLocked()) {
			lockField(titleField);
		}
		if (lesson.isCategoryLocked()) {
			lockField(categoryField);
		}
		if (lesson.isProblemDescriptionLocked()) {
			lockField(problemArea);
		}
		if (lesson.isSolutionLocked()) {
			lockField(solutionArea);
		}

		// Adds every associated Experience ID to the selector
		if (experiences != null) {
			for (Experience experience : experiences.getExperiences()) {
				experienceId.getItems().add(experience.getExperienceId());
			}
		}

		// Loads the selected Experience into the form
		experienceId.setOnAction((_) -> populateExperienceFields(
				experienceId.getValue(),
				lesson.getLessonId(),
				time,
				whatWasDoneArea,
				howItWasDoneArea,
				teamEffortArea,
				statsVisible));

		// Selects the first Experience or disables unavailable controls
		if (!experienceId.getItems().isEmpty()) {
			experienceId.getSelectionModel().selectFirst();
			populateExperienceFields(
					experienceId.getValue(),
					lesson.getLessonId(),
					time,
					whatWasDoneArea,
					howItWasDoneArea,
					teamEffortArea,
					statsVisible);
		} else {
			experienceId.setPromptText("No Experiences available");
			experienceId.setDisable(true);
			time.setDisable(true);
			whatWasDoneArea.setDisable(true);
			howItWasDoneArea.setDisable(true);
			teamEffortArea.setDisable(true);
		}

		// Hides time and effort from the Contributor when the Curator has not allowed it
				if (!statsVisible) {
					time.clear();
					teamEffortArea.clear();
					time.setDisable(true);
					teamEffortArea.setDisable(true);
					time.setPromptText("Hidden by the Curator");
					teamEffortArea.setPromptText("Hidden by the Curator");
				}

		// Adds the headings and controls to the form
		grid.add(header, 0, 0, 2, 1);
		grid.add(lessonHeading, 0, 1, 2, 1);
		addFormRow(grid, "Title", titleField, 2);
		addFormRow(grid, "Category", categoryField, 3);
		addFormRow(grid, "Author", author, 4);
		addFormRow(grid, "Problem Description", problemArea, 5);
		addFormRow(grid, "Solution", solutionArea, 6);
		addFormRow(grid, "Tag (Optional)", tagField, 7);
		grid.add(experienceHeading, 0, 8, 2, 1);
		addFormRow(grid, "Experience ID", experienceId, 9);
		addFormRow(grid, "Time Spent (hours)", time, 10);
		addFormRow(grid, "What Was Done", whatWasDoneArea, 11);
		addFormRow(grid, "How It Was Done", howItWasDoneArea, 12);
		addFormRow(grid, "Team Effort", teamEffortArea, 13);

		// Builds the AI Assistant section with the tag suggestion action
		Label aiHeading = createSectionLabel("AI ASSISTANT");
		suggestTagBtn = new Button("Suggest Tag");
		styleSecondaryButton(suggestTagBtn);
		tagStatusLabel = new Label("Suggests a value for the optional Tag field.");
		tagStatusLabel.setWrapText(true);
		tagStatusLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");
		VBox aiPanel = new VBox(8, suggestTagBtn, tagStatusLabel);
		aiPanel.setPadding(new Insets(10));
		aiPanel.setStyle(
				"-fx-background-color: #E8EFEA;"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;");
		grid.add(aiHeading, 0, 14, 2, 1);
		addFormRow(grid, "AI Workspace", aiPanel, 15);

		// Creates and styles the form actions
		Button cancel = new Button("Cancel");
		Button update = new Button("Update Lesson");
		styleSecondaryButton(cancel);
		stylePrimaryButton(update);

		// Arranges the form actions on the right
		HBox actions = new HBox(10, cancel, update);
		actions.setAlignment(Pos.CENTER_RIGHT);
		grid.add(actions, 1, 16);

		// Asks the AI for a one-word tag using the Lesson Details in the form
		suggestTagBtn.setOnAction((_) -> ControllerUpdateLesson.handleSuggestTag(
				updateStage,
				titleField.getText(),
				categoryField.getText(),
				problemArea.getText(),
				solutionArea.getText()));

		// Closes the form and returns to the previous page
		cancel.setOnAction((_) -> {
			updateStage.close();
			if (onCancel != null) {
				onCancel.run();
			}
		});

		// Sends the updated values to the Controller
		update.setOnAction((_) -> ControllerUpdateLesson.handleUpdateLesson(
				updateStage,
				user,
				lesson,
				titleField.getText(),
				categoryField.getText(),
				problemArea.getText(),
				solutionArea.getText(),
				experienceId.getValue(),
				time.getText(),
				whatWasDoneArea.getText(),
				howItWasDoneArea.getText(),
				teamEffortArea.getText(),
				statsVisible,
				tagField.getText(),
				onUpdated));

		// Makes the complete form scrollable and displays it
		ScrollPane formScroll = new ScrollPane(grid);
		formScroll.setFitToWidth(true);
		formScroll.setStyle(
				"-fx-background-color: " + PAGE_BACKGROUND + ";"
				+ "-fx-background: " + PAGE_BACKGROUND + ";"
				+ "-fx-border-color: transparent;");
		updateStage.setScene(new Scene(formScroll, 730, 760));
		updateStage.show();
	}

	/******
	 *
	 * <p> Method: openAIEditing() </p>
	 *
	 * <p> Description: Opens the dedicated AI Editing page with the current Lesson
	 * and Experience form values. A successful request is forwarded to the AI
	 * Suggestion review page without changing or saving the Lesson. </p>
	 *
	 * @param updateStage window containing the Update Lesson form
	 * @param curator active Curator requesting AI assistance
	 *
	 */
	private static void openAIEditing(
			Stage updateStage,
			User curator) {

		// Opens the AI request page with the latest values from this form
		ViewAIEditing.displayAIEditing(
				updateStage,
				curator,
				titleField.getText(),
				categoryField.getText(),
				problemArea.getText(),
				solutionArea.getText(),
				whatWasDoneArea.getText(),
				howItWasDoneArea.getText(),
				teamEffortArea.getText(),
				(action, targetField, generatedText) -> openAISuggestionReview(
						updateStage,
						curator,
						action,
						targetField,
						generatedText));
	}

	/******
	 *
	 * <p> Method: openAISuggestionReview() </p>
	 *
	 * <p> Description: Opens the dedicated AI Suggestion page with the generated
	 * text and current value of the selected field. Accepted text is returned to
	 * this form and is not saved until the Curator presses Update Lesson. </p>
	 *
	 * @param updateStage window containing the Update Lesson form
	 * @param curator active Curator reviewing the AI suggestion
	 * @param action AI assistance option that produced the suggestion
	 * @param targetField Lesson or Experience field selected by the Curator
	 * @param generatedText text returned by the shared AI service
	 *
	 */
	private static void openAISuggestionReview(
			Stage updateStage,
			User curator,
			guiAIEditing.ModelAIEditing.AIAssistAction action,
			String targetField,
			String generatedText) {

		// Prevents a locked or unavailable field from receiving AI text
		if (!isTargetEditable(targetField)) {
			showMessage(
					updateStage,
					"Unable to Apply AI Suggestion",
					"The selected field is locked or unavailable in this form",
					true);
			return;
		}

		// Opens the review page with the current selected-field value
		ViewAISuggestion.displayAISuggestion(
				updateStage,
				curator,
				action,
				targetField,
				getTargetValue(targetField),
				generatedText,
				(returnedTarget, updatedValue) -> applyAIValueToForm(
						updateStage,
						returnedTarget,
						updatedValue));
	}

	/******
	 *
	 * <p> Method: getTargetValue() </p>
	 *
	 * <p> Description: Returns the current Update Lesson form value for the field
	 * selected on the AI Editing page. </p>
	 *
	 * @param targetField selected Lesson or Experience field
	 * @return current text stored in the selected form field
	 *
	 */
	private static String getTargetValue(String targetField) {
		if (targetField == null) return "";

		return switch (targetField) {
		case FIELD_TITLE -> titleField.getText();
		case FIELD_CATEGORY -> categoryField.getText();
		case FIELD_PROBLEM -> problemArea.getText();
		case FIELD_SOLUTION -> solutionArea.getText();
		case FIELD_WHAT_WAS_DONE -> whatWasDoneArea.getText();
		case FIELD_HOW_IT_WAS_DONE -> howItWasDoneArea.getText();
		case FIELD_TEAM_EFFORT -> teamEffortArea.getText();
		default -> "";
		};
	}

	/******
	 *
	 * <p> Method: isTargetEditable() </p>
	 *
	 * <p> Description: Checks whether the AI target exists and can currently be
	 * edited in the Update Lesson form. This keeps locked Lesson fields and
	 * unavailable Experience fields unchanged. </p>
	 *
	 * @param targetField selected Lesson or Experience field
	 * @return true when the selected form field can receive text
	 *
	 */
	private static boolean isTargetEditable(String targetField) {
		if (targetField == null) return false;

		return switch (targetField) {
		case FIELD_TITLE -> isEditable(titleField);
		case FIELD_CATEGORY -> isEditable(categoryField);
		case FIELD_PROBLEM -> isEditable(problemArea);
		case FIELD_SOLUTION -> isEditable(solutionArea);
		case FIELD_WHAT_WAS_DONE -> isEditable(whatWasDoneArea);
		case FIELD_HOW_IT_WAS_DONE -> isEditable(howItWasDoneArea);
		case FIELD_TEAM_EFFORT -> isEditable(teamEffortArea);
		default -> false;
		};
	}

	/******
	 *
	 * <p> Method: isEditable() </p>
	 *
	 * <p> Description: Checks whether a text control exists and is enabled for
	 * editing. </p>
	 *
	 * @param field text control being checked
	 * @return true when the text control can be edited
	 *
	 */
	private static boolean isEditable(javafx.scene.control.TextInputControl field) {
		return field != null && !field.isDisabled() && field.isEditable();
	}

	/******
	 *
	 * <p> Method: applyAIValueToForm() </p>
	 *
	 * <p> Description: Places accepted AI text into the selected Update Lesson
	 * form field. This operation changes only the visible form and does not save
	 * information to the database. </p>
	 *
	 * @param updateStage window containing the Update Lesson form
	 * @param targetField selected Lesson or Experience field
	 * @param updatedValue reviewed text returned by the AI Suggestion page
	 *
	 */
	private static void applyAIValueToForm(
			Stage updateStage,
			String targetField,
			String updatedValue) {

		// Confirms the selected field is still editable when the review finishes
		if (!isTargetEditable(targetField)) {
			showMessage(
					updateStage,
					"Unable to Apply AI Suggestion",
					"The selected field is locked or unavailable in this form",
					true);
			return;
		}

		// Places the reviewed text into its matching Update Lesson field
		switch (targetField) {
		case FIELD_TITLE -> titleField.setText(updatedValue);
		case FIELD_CATEGORY -> categoryField.setText(updatedValue);
		case FIELD_PROBLEM -> problemArea.setText(updatedValue);
		case FIELD_SOLUTION -> solutionArea.setText(updatedValue);
		case FIELD_WHAT_WAS_DONE -> whatWasDoneArea.setText(updatedValue);
		case FIELD_HOW_IT_WAS_DONE -> howItWasDoneArea.setText(updatedValue);
		case FIELD_TEAM_EFFORT -> teamEffortArea.setText(updatedValue);
		default -> showMessage(
				updateStage,
				"Unable to Apply AI Suggestion",
				"The selected AI target is not recognized",
				true);
		}
	}

	/******
	 *
	 * <p> Method: triggerAIAssist() </p>
	 *
	 * <p> Description: Collects current Update Lesson form fields and notes and
	 * forwards them to ControllerUpdateLesson.handleAIAssist(). </p>
	 *
	 * @param stage window containing the Update Lesson form
	 * @param action AI assistance mode selected by the contributor
	 *
	 */
	private static void triggerAIAssist(Stage stage, AIAssistAction action) {
		ControllerUpdateLesson.handleAIAssist(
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
	 * <p> Description: Enables or disables AI buttons while a request runs and
	 * updates the status message without locking manual editing. </p>
	 *
	 * @param loading true while an AI request is running
	 * @param statusText status message shown beside AI controls
	 *
	 */
	protected static void setAILoadingState(boolean loading, String statusText) {
		if (writeBtn != null) writeBtn.setDisable(loading);
		if (brainstormBtn != null) brainstormBtn.setDisable(loading);
		if (examplesBtn != null) examplesBtn.setDisable(loading);
		if (improveBtn != null) improveBtn.setDisable(loading);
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
		if (tagStatusLabel != null && loading) {
			tagStatusLabel.setText("Suggesting a tag...");
		}
	}

	/******
	 *
	 * <p> Method: displaySuggestedTag() </p>
	 *
	 * <p> Description: Places the suggested tag in the optional Tag field, where
	 * the user can keep, edit, or clear it before saving. </p>
	 *
	 * @param tag one-word tag suggested by the AI or built from the category
	 *
	 */
	protected static void displaySuggestedTag(String tag) {
		if (tagField != null && tag != null) {
			tagField.setText(tag);
		}
		if (tagStatusLabel != null && tag != null) {
			tagStatusLabel.setText("Tag \"" + tag + "\" added to the optional Tag field. "
					+ "Edit or clear it before saving if you like.");
		}
	}

	/******
	 *
	 * <p> Method: displayAISuggestion() </p>
	 *
	 * <p> Description: Displays generated AI text in the suggestion box so the
	 * contributor can review, edit, or apply it manually. </p>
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
	 * <p> Description: Replaces or appends the AI suggestion text into the
	 * selected editable form field. </p>
	 *
	 * @param append true to append after existing text; false to overwrite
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
			if (!titleField.isDisabled()) {
				String singleLineTitle = cleanSuggestion.replaceAll("\\s+", " ");
				if (singleLineTitle.length() > 100) {
					singleLineTitle = singleLineTitle.substring(0, 100).trim();
				}
				titleField.setText(append && !titleField.getText().isBlank()
						? truncateTitle(titleField.getText().trim() + " " + singleLineTitle)
						: singleLineTitle);
			}
			break;
		case FIELD_CATEGORY:
			if (!categoryField.isDisabled()) {
				categoryField.setText(append && !categoryField.getText().isBlank()
						? categoryField.getText().trim() + ", " + cleanSuggestion.replaceAll("\\s+", " ")
						: cleanSuggestion.replaceAll("\\s+", " "));
			}
			break;
		case FIELD_PROBLEM:
			if (!problemArea.isDisabled()) {
				updateArea(problemArea, cleanSuggestion, append);
			}
			break;
		case FIELD_SOLUTION:
			if (!solutionArea.isDisabled()) {
				updateArea(solutionArea, cleanSuggestion, append);
			}
			break;
		case FIELD_WHAT_WAS_DONE:
			if (!whatWasDoneArea.isDisabled()) {
				updateArea(whatWasDoneArea, cleanSuggestion, append);
			}
			break;
		case FIELD_HOW_IT_WAS_DONE:
			if (!howItWasDoneArea.isDisabled()) {
				updateArea(howItWasDoneArea, cleanSuggestion, append);
			}
			break;
		case FIELD_TEAM_EFFORT:
			if (!teamEffortArea.isDisabled()) {
				updateArea(teamEffortArea, cleanSuggestion, append);
			}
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
	 * <p> Description: Clamps a title string to at most 100 characters. </p>
	 *
	 * @param value candidate title string
	 * @return title string within 100 characters
	 *
	 */
	private static String truncateTitle(String value) {
		return value.length() <= 100 ? value : value.substring(0, 100).trim();
	}

	/******
	 *
	 * <p> Method: populateExperienceFields() </p>
	 *
	 * <p> Description: Loads the selected Experience into the Experience fields. </p>
	 *
	 * @param experienceId selected Experience ID
	 * @param lessonId lesson that must own the selected Experience
	 * @param time Time Spent field
	 * @param whatWasDone What Was Done field
	 * @param howItWasDone How It Was Done field
	 * @param teamEffort Team Effort field
	 * @param statsVisible true when time and effort may be displayed
	 *
	 */
	private static void populateExperienceFields(
			Integer experienceId,
			int lessonId,
			TextField time,
			TextArea whatWasDone,
			TextArea howItWasDone,
			TextArea teamEffort,
			boolean statsVisible) {
		if (experienceId == null) {
			return;
		}
		Experience experience = ControllerUpdateLesson.getExperienceById(
				experienceId,
				lessonId);
		if (experience == null) {
			return;
		}
		time.setText(String.valueOf(experience.getTime()));
		whatWasDone.setText(experience.getWhat());
		howItWasDone.setText(experience.getHow());
		if (statsVisible) {
			time.setText(String.valueOf(experience.getTime()));
			teamEffort.setText(experience.getEffort());
		}
	}

	/******
	 *
	 * <p> Method: addFormRow() </p>
	 *
	 * <p> Description: Adds a consistently styled label and control to one row of
	 * the Update Lesson form. </p>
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
		Label label = new Label(labelText);
		label.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: #65736B;");
		grid.add(label, 0, row);
		grid.add(field, 1, row);
	}

	/******
	 *
	 * <p> Method: createTextArea() </p>
	 *
	 * <p> Description: Creates a wrapped multiline Update Lesson field. </p>
	 *
	 * @param prompt instruction displayed while the field is empty
	 * @param rows preferred number of visible rows
	 * @return configured multiline field
	 *
	 */
	private static TextArea createTextArea(String prompt, int rows) {
		TextArea area = new TextArea();
		area.setPromptText(prompt);
		area.setPrefRowCount(rows);
		area.setWrapText(true);
		area.setPrefWidth(455);
		area.setStyle(fieldStyle(true));
		configureExpandingTextArea(area, rows);
		return area;
	}

	/******
	 *
	 * <p> Method: configureExpandingTextArea() </p>
	 *
	 * <p> Description: Expands a multiline field to display all wrapped text so
	 * the complete Update Lesson page scrolls instead of the individual field. </p>
	 *
	 * @param area multiline field being configured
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
					: area.getPrefWidth() - 28;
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
	 * <p> Method: styleTextField() </p>
	 *
	 * <p> Description: Applies the Update Lesson style to a text field. </p>
	 *
	 * @param field text field being styled
	 *
	 */
	private static void styleTextField(TextField field) {
		field.setPrefWidth(455);
		field.setStyle(fieldStyle(false));
	}

	/******
	 *
	 * <p> Method: styleComboBox() </p>
	 *
	 * <p> Description: Applies the Update Lesson style to an Experience selector. </p>
	 *
	 * @param comboBox Experience selector being styled
	 *
	 */
	private static void styleComboBox(ComboBox<Integer> comboBox) {
		comboBox.setPrefWidth(455);
		comboBox.setStyle(
				"-fx-background-color: white;"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-focus-color: transparent;"
				+ "-fx-faint-focus-color: transparent;");
	}

	/******
	 *
	 * <p> Method: fieldStyle() </p>
	 *
	 * <p> Description: Builds the shared style used by Update Lesson text fields
	 * and text areas. </p>
	 *
	 * @param textArea true when the control is a multiline text area
	 * @return JavaFX style used by the requested control
	 *
	 */
	private static String fieldStyle(boolean textArea) {
		return (textArea ? "-fx-control-inner-background: white;" : "")
				+ "-fx-background-color: white;"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 8 10 8 10;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-focus-color: transparent;"
				+ "-fx-faint-focus-color: transparent;";
	}

	/******
	 *
	 * <p> Method: createSectionLabel() </p>
	 *
	 * <p> Description: Creates an uppercase Update Lesson section heading. </p>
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
	 * <p> Method: lockField() </p>
	 *
	 * <p> Description: Disables a locked Lesson field while preserving the
	 * existing locking foundation for TP3. </p>
	 *
	 * @param field locked control
	 *
	 */
	private static void lockField(Control field) {
		field.setDisable(true);
		field.setStyle(
				field.getStyle()
				+ "-fx-opacity: 0.70;"
				+ "-fx-background-color: #E8EDE9;");
	}

	/******
	 *
	 * <p> Method: stylePrimaryButton() </p>
	 *
	 * <p> Description: Applies the primary sage style to an Update Lesson action. </p>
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
	 * <p> Description: Applies the secondary style to an Update Lesson action. </p>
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
	 * the Update Lesson form. </p>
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
		Stage messageStage = new Stage();
		messageStage.initModality(Modality.WINDOW_MODAL);
		if (owner != null) {
			messageStage.initOwner(owner);
		}
		messageStage.setTitle(title);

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

		Button close = new Button("Close");
		stylePrimaryButton(close);
		close.setDefaultButton(true);
		close.setOnAction((_) -> messageStage.close());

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
