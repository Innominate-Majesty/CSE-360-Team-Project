package guiAIEditing;

import aiServices.AIResponse;
import entityClasses.User;
import guiAIEditing.ModelAIEditing.AIAssistAction;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/******
 *
 * <p> Title: ViewAIEditing Class. </p>
 *
 * <p> Description: The JavaFX-based AI Editing page. This class allows a
	 * Curator to select a Lesson or Experience field and chat with the AI about
	 * the desired improvement. The latest response can be returned for review
	 * without changing or saving the Lesson. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
	 * @version 1.0         2026-11-26 Initial AI editing view version
	 * @version 1.1         2026-11-29 Expanded Curator instructions to show all text
	 * @version 2.0         2026-11-29 Replaced action options with an AI chat window
 *
 */

public class ViewAIEditing {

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

	// Identifies the Lesson title field
	public static final String FIELD_TITLE = "Title";

	// Identifies the Lesson category field
	public static final String FIELD_CATEGORY = "Category";

	// Identifies the Lesson problem description field
	public static final String FIELD_PROBLEM = "Problem Description";

	// Identifies the Lesson solution field
	public static final String FIELD_SOLUTION = "Solution";

	// Identifies the Experience description of what was done
	public static final String FIELD_WHAT_WAS_DONE = "What Was Done";

	// Identifies the Experience description of how it was done
	public static final String FIELD_HOW_IT_WAS_DONE = "How It Was Done";

	// Identifies the Experience team effort field
	public static final String FIELD_TEAM_EFFORT = "Team Effort";

	/******
	 *
	 * <p> Interface: SuggestionReadyHandler </p>
	 *
	 * <p> Description: Defines the callback used to send a successful AI result
	 * to the AI Suggestion page for review. </p>
	 *
	 */
	@FunctionalInterface
	public interface SuggestionReadyHandler {

		/******
		 *
		 * <p> Method: handle() </p>
		 *
		 * <p> Description: Receives the completed AI action, selected target field,
		 * and generated suggestion text. </p>
		 *
		 * @param action completed AI assistance option
		 * @param targetField field selected for the suggestion
		 * @param generatedText text returned by the shared AI service
		 *
		 */
		void handle(
				AIAssistAction action,
				String targetField,
				String generatedText);
	}

	/******
	 *
	 * <p> Constructor: ViewAIEditing() </p>
	 *
	 * <p> Description: Creates the AI Editing View. The display operation is
	 * static, so the application does not need to create an instance. </p>
	 *
	 */
	public ViewAIEditing() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: displayAIEditing() </p>
	 *
	 * <p> Description: Displays the AI Editing page with the current Lesson and
	 * Experience information. The page returns a successful suggestion through
	 * the callback and does not save any information. </p>
	 *
	 * @param owner window that owns the AI Editing page
	 * @param curator active user requesting AI assistance
	 * @param title current Lesson title
	 * @param category current Lesson category
	 * @param problemDescription current Lesson problem description
	 * @param solution current Lesson solution
	 * @param whatWasDone current Experience description of what was done
	 * @param howItWasDone current Experience description of how it was done
	 * @param teamEffort current Experience description of team effort
	 * @param onSuggestionReady operation receiving a successful AI suggestion
	 *
	 */
	public static void displayAIEditing(
			Stage owner,
			User curator,
			String title,
			String category,
			String problemDescription,
			String solution,
			String whatWasDone,
			String howItWasDone,
			String teamEffort,
			SuggestionReadyHandler onSuggestionReady) {

		// Creates the separate AI chat window
		Stage editingStage = new Stage();
		editingStage.setTitle("AI Lesson Suggestions");
		editingStage.setMinWidth(560);
		editingStage.setMinHeight(520);

		// Keeps the AI workflow connected to its calling page
		if (owner != null) {
			editingStage.initOwner(owner);
			editingStage.initModality(Modality.WINDOW_MODAL);
		} else {
			editingStage.initModality(Modality.APPLICATION_MODAL);
		}

		// Creates the page heading
		Label heading = new Label("AI Suggestions");
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 26;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";");

		// Explains how the Curator can request an improvement in plain language
		Label description = new Label(
				"Tell the AI what you want to improve. You can ask for grammar, clearer "
				+ "wording, better organization, or another specific change");
		description.setWrapText(true);
		description.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 13;"
				+ "-fx-text-fill: " + SECONDARY_TEXT + ";");

		// Shows which lesson is being refined
		Label lessonContext = new Label(
				"LESSON: " + readableValue(title, "Untitled Lesson"));
		lessonContext.setWrapText(true);
		lessonContext.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");

		// Creates the field selector
		Label targetLabel = createFieldLabel("TARGET FIELD");
		ComboBox<String> targetField = new ComboBox<>();
		targetField.getItems().addAll(
				FIELD_TITLE,
				FIELD_CATEGORY,
				FIELD_PROBLEM,
				FIELD_SOLUTION,
				FIELD_WHAT_WAS_DONE,
				FIELD_HOW_IT_WAS_DONE,
				FIELD_TEAM_EFFORT);
		targetField.setValue(FIELD_SOLUTION);
		targetField.setMaxWidth(Double.MAX_VALUE);
		targetField.setStyle(createInputStyle());

		// Keeps the target selector in a compact white card
		VBox targetCard = new VBox(8, targetLabel, targetField);
		targetCard.setPadding(new Insets(14));
		targetCard.setStyle(createCardStyle());

		// Stores the visible chat messages and the context sent with follow-ups
		VBox chatMessages = new VBox(10);
		chatMessages.setPadding(new Insets(14));
		StringBuilder conversationHistory = new StringBuilder();
		String[] latestSuggestion = { "" };
		String[] latestTarget = { targetField.getValue() };

		// Starts the conversation with a short instruction from the assistant
		chatMessages.getChildren().add(createChatBubble(
				"AI",
				"What would you like to improve? For example, ask me to fix grammar, "
				+ "make the wording clearer, or organize the selected field",
				false));

		// Makes longer conversations scroll inside the chat area
		ScrollPane chatScroll = new ScrollPane(chatMessages);
		chatScroll.setFitToWidth(true);
		chatScroll.setPrefHeight(270);
		chatScroll.setStyle(
				"-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-background: " + SURFACE_COLOR + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 10;"
				+ "-fx-background-radius: 10;");
		VBox.setVgrow(chatScroll, Priority.ALWAYS);

		// Creates the message field and Send action
		TextArea messageInput = new TextArea();
		messageInput.setPromptText("Describe what you want the AI to change");
		messageInput.setWrapText(true);
		messageInput.setPrefRowCount(3);
		messageInput.setStyle(createTextAreaStyle());

		Button sendButton = new Button("Send");
		stylePrimaryButton(sendButton);
		sendButton.setMinWidth(90);
		sendButton.setPrefHeight(62);

		HBox composer = new HBox(10, messageInput, sendButton);
		composer.setAlignment(Pos.CENTER);
		HBox.setHgrow(messageInput, Priority.ALWAYS);

		// Displays request progress and readable errors
		Label status = new Label("");
		status.setWrapText(true);
		status.setMinHeight(34);
		status.setStyle(createStatusStyle(ACCENT_COLOR));

		// Creates the cancellation and suggestion-review actions
		Button cancelButton = new Button("Cancel");
		Button reviewButton = new Button("Review Suggestion");
		styleSecondaryButton(cancelButton);
		stylePrimaryButton(reviewButton);
		reviewButton.setDisable(true);
		HBox footer = new HBox(10, cancelButton, reviewButton);
		footer.setAlignment(Pos.CENTER_RIGHT);

		// Arranges the complete AI Editing page
		VBox root = new VBox(
				15,
				heading,
				description,
				lessonContext,
				targetCard,
				chatScroll,
				composer,
				status,
				footer);
		root.setPadding(new Insets(22));
		root.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");

		// Sends one message while preserving earlier chat context
		sendButton.setOnAction((_) -> sendChatMessage(
				curator,
				targetField,
				messageInput,
				chatMessages,
				chatScroll,
				status,
				sendButton,
				reviewButton,
				conversationHistory,
				latestSuggestion,
				latestTarget,
				title,
				category,
				problemDescription,
				solution,
				whatWasDone,
				howItWasDone,
				teamEffort));

		// Clears the conversation when the Curator selects a different field
		targetField.setOnAction((_) -> {
			conversationHistory.setLength(0);
			latestSuggestion[0] = "";
			latestTarget[0] = targetField.getValue();
			reviewButton.setDisable(true);
			status.setText("");
			chatMessages.getChildren().setAll(createChatBubble(
					"AI",
					"What would you like to improve in " + targetField.getValue() + "?",
					false));
		});

		// Sends the latest AI reply to the existing review page
		reviewButton.setOnAction((_) -> {
			if (latestSuggestion[0].isBlank() || onSuggestionReady == null) return;
			editingStage.close();
			onSuggestionReady.handle(
					AIAssistAction.IMPROVE,
					latestTarget[0],
					latestSuggestion[0]);
		});

		// Closes the AI Editing page without changing the lesson
		cancelButton.setOnAction((_) -> editingStage.close());

		// Displays the completed page
		editingStage.setScene(new Scene(root, 620, 600));
		editingStage.show();
	}

	/******
	 *
	 * <p> Method: sendChatMessage() </p>
	 *
	 * <p> Description: Sends one Curator message with the current lesson and prior
	 * conversation context, then displays the live AI response in the chat. </p>
	 *
	 * @param curator active user requesting AI assistance
	 * @param targetField field selector used by the Curator
	 * @param messageInput field containing the new Curator message
	 * @param chatMessages container displaying the conversation
	 * @param chatScroll scrollable conversation area
	 * @param status label displaying request progress and errors
	 * @param sendButton action that submits a message
	 * @param reviewButton action that opens the latest suggestion for review
	 * @param conversationHistory text from earlier chat messages
	 * @param latestSuggestion latest successful AI response
	 * @param latestTarget field associated with the latest AI response
	 * @param title current Lesson title
	 * @param category current Lesson category
	 * @param problemDescription current Lesson problem description
	 * @param solution current Lesson solution
	 * @param whatWasDone current Experience description of what was done
	 * @param howItWasDone current Experience description of how it was done
	 * @param teamEffort current Experience description of team effort
	 *
	 */
	private static void sendChatMessage(
			User curator,
			ComboBox<String> targetField,
			TextArea messageInput,
			VBox chatMessages,
			ScrollPane chatScroll,
			Label status,
			Button sendButton,
			Button reviewButton,
			StringBuilder conversationHistory,
			String[] latestSuggestion,
			String[] latestTarget,
			String title,
			String category,
			String problemDescription,
			String solution,
			String whatWasDone,
			String howItWasDone,
			String teamEffort) {

		String message = messageInput.getText() == null ? "" : messageInput.getText().trim();
		if (message.isEmpty()) {
			status.setText("Enter a message describing the change you want");
			status.setStyle(createStatusStyle("#B33A3A"));
			return;
		}

		// Displays and records the Curator's new message
		String selectedTarget = targetField.getValue();
		chatMessages.getChildren().add(createChatBubble("You", message, true));
		conversationHistory.append("Curator: ").append(message).append("\n");
		messageInput.clear();
		scrollChatToBottom(chatScroll);

		// Prevents another message while the AI request is running
		targetField.setDisable(true);
		messageInput.setDisable(true);
		sendButton.setDisable(true);
		reviewButton.setDisable(true);
		status.setText("AI is responding...");
		status.setStyle(createStatusStyle(ACCENT_COLOR));

		// Sends the lesson context and complete conversation to the shared AI service
		ControllerAIEditing.handleSuggestionRequest(
				curator,
				AIAssistAction.IMPROVE,
				selectedTarget,
				title,
				category,
				problemDescription,
				solution,
				whatWasDone,
				howItWasDone,
				teamEffort,
				"Conversation about the requested change:\n" + conversationHistory,
				response -> {

					// Restores the message controls after the request finishes
					targetField.setDisable(false);
					messageInput.setDisable(false);
					sendButton.setDisable(false);

					// Displays a readable error while preserving the conversation
					if (response == null || !response.isSuccessful()) {
						String errorMessage = response == null
								? "The AI service returned no response"
								: response.getErrorMessage();
						status.setText(errorMessage);
						status.setStyle(createStatusStyle("#B33A3A"));
						return;
					}

					// Displays and records the live AI response
					String generatedText = response.getGeneratedText();
					chatMessages.getChildren().add(
							createChatBubble("AI", generatedText, false));
					conversationHistory.append("AI: ")
							.append(generatedText)
							.append("\n");
					latestSuggestion[0] = generatedText;
					latestTarget[0] = selectedTarget;
					reviewButton.setDisable(false);
					status.setText("");
					scrollChatToBottom(chatScroll);
					messageInput.requestFocus();
				});
	}

	/******
	 *
	 * <p> Method: createChatBubble() </p>
	 *
	 * <p> Description: Creates one aligned message bubble for the Curator or AI. </p>
	 *
	 * @param speaker readable sender name
	 * @param message message displayed in the chat
	 * @param curatorMessage true when the message was entered by the Curator
	 * @return aligned chat-message container
	 *
	 */
	private static HBox createChatBubble(
			String speaker,
			String message,
			boolean curatorMessage) {
		Label speakerLabel = new Label(speaker);
		speakerLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 10;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + (curatorMessage ? "white" : ACCENT_COLOR) + ";");

		Label messageLabel = new Label(readableValue(message, "No response"));
		messageLabel.setWrapText(true);
		messageLabel.setMaxWidth(430);
		messageLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-text-fill: " + (curatorMessage ? "white" : PRIMARY_TEXT) + ";");

		VBox bubble = new VBox(4, speakerLabel, messageLabel);
		bubble.setPadding(new Insets(10, 12, 10, 12));
		bubble.setMaxWidth(455);
		bubble.setStyle(
				"-fx-background-color: "
				+ (curatorMessage ? ACCENT_COLOR : HOVER_BACKGROUND) + ";"
				+ "-fx-background-radius: 10;");

		HBox wrapper = new HBox(bubble);
		wrapper.setAlignment(curatorMessage ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
		return wrapper;
	}

	/******
	 *
	 * <p> Method: scrollChatToBottom() </p>
	 *
	 * <p> Description: Moves the conversation to its newest message after the
	 * layout has been updated. </p>
	 *
	 * @param chatScroll scrollable conversation being moved
	 *
	 */
	private static void scrollChatToBottom(ScrollPane chatScroll) {
		Platform.runLater(() -> chatScroll.setVvalue(1.0));
	}

	/******
	 *
	 * <p> Method: createFieldLabel() </p>
	 *
	 * <p> Description: Creates a consistent label for an AI Editing field. </p>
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
	 * <p> Description: Creates the inline style used by the target-field selector. </p>
	 *
	 * @return completed target-field selector style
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
	 * <p> Description: Creates the inline style used by the chat message field. </p>
	 *
	 * @return completed text-area style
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
	 * <p> Method: createCardStyle() </p>
	 *
	 * <p> Description: Creates the inline style used by the request card. </p>
	 *
	 * @return completed request-card style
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
	 * <p> Description: Creates the inline style used by request progress and error
	 * messages. </p>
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
