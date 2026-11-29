package guiCuratorFunctions;

import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import aiServices.ExperienceInsightService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/*******
 *
 * <p> Title: ViewCuratorFunctions Class. </p>
 *
 * <p> Description: The JavaFX-based Lesson Details View for Curators. This class displays the
 * selected Lesson Details and every associated Experience and provides Update, Delete, Close,
 * Lock/Unlock, and Get Insights actions. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-11-27 Initial version
 *
 */

public class ViewCuratorFunctions {

	// Defines the page background color
	private static final String PAGE_BACKGROUND = "#F1F4F0";

	// Defines the white surface color
	private static final String SURFACE_COLOR = "#FFFFFF";

	// Defines the primary text color
	private static final String PRIMARY_TEXT = "#203029";

	// Defines the secondary text color
	private static final String SECONDARY_TEXT = "#65736B";

	// Defines the primary sage action color
	private static final String ACCENT_COLOR = "#405D52";

	// Defines the soft sage hover color
	private static final String HOVER_BACKGROUND = "#E4ECE7";

	// Defines the form border color
	private static final String BORDER_COLOR = "#CAD7D0";
	
	// Popup: This prepares a popup that will appear to display experience insights.
    protected static Alert alertInsights = new Alert(AlertType.INFORMATION);

	/******
	 *
	 * <p> Constructor: ViewCuratorFunctions() </p>
	 *
	 * <p> Description: Creates the Lesson Details View for Curators. The display operation is
	 * static, so the application does not need to instantiate this class. </p>
	 *
	 */
	public ViewCuratorFunctions() {
		// Default constructor
	}

	/******
	 *
	 * <p> Method: displayLessonDetails() </p>
	 *
	 * <p> Description: Displays the selected lesson and its Experience history in
	 * a scrollable popup using the Curator sage theme. </p>
	 *
	 * @param owner window that owns the Lesson Details popup
	 * @param lesson lesson whose information is displayed
	 * @param experiences Experiences associated with the lesson
	 * @param onUpdate operation used to open the Update Lesson form
	 * @param onDeleted operation used to refresh the calling page after deletion
	 *
	 */
	protected static void displayLessonDetails(
			Stage owner,
			LessonsLearned lesson,
			ExperiencesList experiences,
			Runnable onUpdate,
			Runnable onDeleted) {

		// Creates and configures the Lesson Details window
		Stage detailStage = new Stage();
		detailStage.initModality(Modality.WINDOW_MODAL);
		if (owner != null) {
			detailStage.initOwner(owner);
		}
		detailStage.setTitle("Lesson Details");

		// Creates and styles the lesson-title heading
		Label heading = new Label(lesson.getTitle());
		heading.setWrapText(true);
		heading.setMaxWidth(Double.MAX_VALUE);
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 22;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";");
		
		// Creates and styles the insight button and alert
		alertInsights.setTitle("Insights");
		alertInsights.setContentText("Check again as more experience data is added.");
		
		Button insightButton = new Button("Insights");
		stylePrimaryButton(insightButton);
		insightButton.setOnAction((_) -> {
			String aiResponse = ExperienceInsightService.analyze(lesson, experiences);
			alertInsights.setHeaderText(aiResponse);
			alertInsights.showAndWait();
		});
		
		// Creates the control that decides whether Contributors can see time and effort
		Label statsLabel = new Label("Contributors can see time and effort:");
		statsLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 10;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");

		boolean[] statsVisible = { ControllerCuratorFunctions.isStatsVisible(lesson.getLessonId()) };
		Button statsButton = new Button();
		updateStatsButton(statsButton, statsVisible[0]);
		statsButton.setOnAction((_) -> {
			boolean next = !statsVisible[0];
			if (ControllerCuratorFunctions.handleSetStatsVisible(
					detailStage, lesson.getLessonId(), next)) {
				statsVisible[0] = next;
				updateStatsButton(statsButton, next);
			}
		});

		// Creates and styles the lock/unlock buttons and labels
		Label lessonLockedLabel = new Label("Lock/Unlock Lesson:");
		lessonLockedLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 10;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");
		
		Button lessonLockButton = new Button("");
		Button titleLockButton = new Button("");
		Button categoryLockButton = new Button("");
		Button problemLockButton = new Button("");
		Button solutionLockButton = new Button("");
		
		updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
				problemLockButton, solutionLockButton);
		
		lessonLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "lesson");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					problemLockButton, solutionLockButton);
		});
		
		titleLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "title");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					problemLockButton, solutionLockButton);
		});
		
		categoryLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "category");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					problemLockButton, solutionLockButton);
		});
		
		problemLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "problem");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					problemLockButton, solutionLockButton);
		});
		
		solutionLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "solution");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					problemLockButton, solutionLockButton);
		});
		
		// Button lessonLockButton = setupLessonLockButton(lesson, "lesson", lesson.isLocked());
		//Button lessonLockButton = new Button("");
		
		//if (lesson.isLocked()) {
		//	lessonLockButton.setText("Unlock");
		//	stylePrimaryButton(lessonLockButton);
		//}
		//else {
		//	lessonLockButton.setText("Lock");
		//	styleSecondaryButton(lessonLockButton);
		//}
		
		//lessonLockButton.setOnAction((_) -> {
		//	ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "lesson");
		//});
		
		Label titleLockedLabel = new Label("Lock/Unlock Title:");
		titleLockedLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 10;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");
		
		//Button titleLockButton = setupLessonLockButton(lesson, "title", lesson.isTitleLocked());
		
		//Button categoryLockButton = setupLessonLockButton(lesson, "category",
		//		lesson.isCategoryLocked());
		
		//Button problemLockButton = setupLessonLockButton(lesson, "problem",
		//		lesson.isProblemDescriptionLocked());
		
		//Button solutionLockButton = setupLessonLockButton(lesson, "solution",
		//		lesson.isSolutionLocked());
		
		// Creates the Lesson Details section
		VBox lessonDetails = new VBox(
				11,
				createDetailLabel("Lesson ID", String.valueOf(lesson.getLessonId())),
				createDetailLabel("Category", lesson.getCategory()),
				categoryLockButton,
				createDetailLabel("Author", lesson.getAuthor()),
				createDetailLabel("Problem Description", lesson.getProblemDescription()),
				problemLockButton,
				createDetailLabel("Solution", lesson.getSolution()),
				solutionLockButton);

		// Creates the complete Experience-history section
		VBox experienceHistory = createExperienceHistory(experiences);

		// Creates and styles the Update action
		Button update = new Button("Update");
		styleSecondaryButton(update);

		// Opens the Update feature supplied by the calling page
		update.setOnAction((_) -> {
			detailStage.close();
			if (onUpdate != null) {
				onUpdate.run();
			}
		});

		// Creates and styles the Delete action
		Button delete = new Button("Delete");
		styleDeleteButton(delete);

		// Opens the deletion confirmation popup
		delete.setOnAction((_) -> showDeleteConfirmation(
				detailStage,
				lesson,
				onDeleted));

		// Allows the heading to use the remaining header width
		HBox.setHgrow(heading, Priority.ALWAYS);

		// Places Update and Delete in the upper-right corner
		HBox header = new HBox(10, heading, update, delete);
		header.setAlignment(Pos.TOP_RIGHT);

		// Creates and styles the Close action
		Button close = new Button("Close");
		stylePrimaryButton(close);
		close.setDefaultButton(true);
		close.setOnAction((_) -> detailStage.close());

		// Places Close in its own lower-right row
		HBox closeAction = new HBox(close);
		closeAction.setAlignment(Pos.CENTER_RIGHT);

		// Arranges the complete popup content
		VBox content = new VBox(
				16,
				header,
				insightButton,
				lessonLockedLabel,
				lessonLockButton,
				titleLockedLabel,
				titleLockButton,
				statsLabel,
				statsButton,
				lessonDetails,
				experienceHistory,
				closeAction);
		content.setPadding(new Insets(24));
		content.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");

		// Makes long details and Experience histories scrollable
		ScrollPane scroll = new ScrollPane(content);
		scroll.setFitToWidth(true);
		scroll.setStyle(
				"-fx-background: " + PAGE_BACKGROUND + ";"
				+ "-fx-background-color: " + PAGE_BACKGROUND + ";");

		// Displays the Lesson Details popup
		detailStage.setScene(new Scene(scroll, 570, 500));
		detailStage.setResizable(false);
		detailStage.showAndWait();
	}

	/******
	 *
	 * <p> Method: updateStatsButton() </p>
	 *
	 * <p> Description: Shows whether Contributors can currently see the lesson's time
	 * and effort information. </p>
	 *
	 * @param button the visibility button being updated
	 * @param visible true when the information is visible to Contributors
	 *
	 */
	private static void updateStatsButton(Button button, boolean visible) {
		if (visible) {
			button.setText("Visible - click to hide");
			stylePrimaryButton(button);
		} else {
			button.setText("Hidden - click to show");
			styleSecondaryButton(button);
		}
	}
	
	/******
	 *
	 * <p> Method: createExperienceHistory() </p>
	 *
	 * <p> Description: Creates the Experiences section and displays each associated
	 * Experience in its own card. </p>
	 *
	 * @param experiences collection of Experiences associated with the lesson
	 * @return vertically arranged Experience heading and cards
	 *
	 */
	private static VBox createExperienceHistory(ExperiencesList experiences) {
		Label heading = new Label("EXPERIENCES");
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");

		VBox cards = new VBox(12);
		if (experiences == null || experiences.isEmpty()) {
			Label emptyMessage = new Label("No Experiences have been added to this lesson");
			emptyMessage.setStyle(
					"-fx-font-family: 'Helvetica';"
					+ "-fx-font-size: 12;"
					+ "-fx-text-fill: " + SECONDARY_TEXT + ";");
			cards.getChildren().add(emptyMessage);
		} else {
			for (Experience experience : experiences.getExperiences()) {
				Label experienceHeading = new Label(
						"Experience " + experience.getExperienceId());
				experienceHeading.setStyle(
						"-fx-font-family: 'Helvetica';"
						+ "-fx-font-size: 14;"
						+ "-fx-font-weight: bold;"
						+ "-fx-text-fill: " + PRIMARY_TEXT + ";");
				
				Button expLockButton = new Button("");
				Button timeLockButton = new Button("");
				Button whatLockButton = new Button ("");
				Button howLockButton = new Button ("");
				Button effortLockButton = new Button("");
				
				updateExperienceButtons(experience, expLockButton, timeLockButton, whatLockButton,
						howLockButton, effortLockButton);
				
				expLockButton.setOnAction((_) -> {
					ControllerCuratorFunctions.handleLockUnlockExperience(experience, "experience");
					updateExperienceButtons(experience, expLockButton, timeLockButton,
							whatLockButton, howLockButton, effortLockButton);
				});
				
				timeLockButton.setOnAction((_) -> {
					ControllerCuratorFunctions.handleLockUnlockExperience(experience, "time");
					updateExperienceButtons(experience, expLockButton, timeLockButton,
							whatLockButton, howLockButton, effortLockButton);
				});
				
				whatLockButton.setOnAction((_) -> {
					ControllerCuratorFunctions.handleLockUnlockExperience(experience, "what");
					updateExperienceButtons(experience, expLockButton, timeLockButton,
							whatLockButton, howLockButton, effortLockButton);
				});
				
				howLockButton.setOnAction((_) -> {
					ControllerCuratorFunctions.handleLockUnlockExperience(experience, "how");
					updateExperienceButtons(experience, expLockButton, timeLockButton,
							whatLockButton, howLockButton, effortLockButton);
				});
				
				effortLockButton.setOnAction((_) -> {
					ControllerCuratorFunctions.handleLockUnlockExperience(experience, "effort");
					updateExperienceButtons(experience, expLockButton, timeLockButton,
							whatLockButton, howLockButton, effortLockButton);
				});
				
				//Button expLockButton = setupExperienceLockButton(experience, "experience",
				//		experience.getExpLocked());
				
				//Button timeLockButton = setupExperienceLockButton(experience, "time",
				//		experience.getTimeLocked());
				
				//Button whatLockButton = setupExperienceLockButton(experience, "what",
				//		experience.getWhatLocked());
				
				//Button howLockButton = setupExperienceLockButton(experience, "how",
				//		experience.getHowLocked());
				
				//Button effortLockButton = setupExperienceLockButton(experience, "effort",
				//		experience.getEffortLocked());

				VBox card = new VBox(
						9,
						experienceHeading,
						expLockButton,
						createDetailLabel("Author", experience.getAuthor()),
						createDetailLabel("Time Spent", experience.getTime() + " hours"),
						timeLockButton,
						createDetailLabel("What Was Done", experience.getWhat()),
						whatLockButton,
						createDetailLabel("How It Was Done", experience.getHow()),
						howLockButton,
						createDetailLabel("Team Effort", experience.getEffort()),
						effortLockButton);
				card.setPadding(new Insets(16));
				card.setStyle(
						"-fx-background-color: " + SURFACE_COLOR + ";"
						+ "-fx-border-color: " + BORDER_COLOR + ";"
						+ "-fx-border-width: 1;"
						+ "-fx-border-radius: 10;"
						+ "-fx-background-radius: 10;");
				cards.getChildren().add(card);
			}
		}

		return new VBox(10, heading, cards);
	}

	/******
	 *
	 * <p> Method: createDetailLabel() </p>
	 *
	 * <p> Description: Creates one labeled and wrapped information block for the
	 * Lesson Details popup. </p>
	 *
	 * @param name field name displayed above the value
	 * @param value information displayed beneath the field name
	 * @param locked lock status of the field
	 * @return vertically arranged field name and value
	 *
	 */
	private static VBox createDetailLabel(String name, String value) {
		Label nameLabel = new Label(name.toUpperCase());
		nameLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 10;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");

		Label valueLabel = new Label(value == null || value.isBlank() ? "Not provided" : value);
		valueLabel.setWrapText(true);
		valueLabel.setMaxWidth(Double.MAX_VALUE);
		valueLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";");
		return new VBox(3, nameLabel, valueLabel);
	}

	/******
	 *
	 * <p> Method: showDeleteConfirmation() </p>
	 *
	 * <p> Description: Asks the contributor to confirm permanent lesson deletion
	 * before sending the action to the Controller. </p>
	 *
	 * @param detailStage Lesson Details window associated with the deletion
	 * @param lesson lesson selected for deletion
	 * @param onDeleted operation used to refresh the calling page
	 *
	 */
	private static void showDeleteConfirmation(
			Stage detailStage,
			LessonsLearned lesson,
			Runnable onDeleted) {
		Stage confirmation = new Stage();
		confirmation.initModality(Modality.WINDOW_MODAL);
		confirmation.initOwner(detailStage);
		confirmation.setTitle("Confirm Deletion");

		Label heading = new Label("Delete this lesson?");
		Label details = new Label(
				"This permanently deletes \"" + lesson.getTitle()
				+ "\" and all of its Experiences.");
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 18;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";");
		details.setWrapText(true);
		details.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-text-fill: " + SECONDARY_TEXT + ";");

		Button cancel = new Button("Cancel");
		Button delete = new Button("Delete");
		styleSecondaryButton(cancel);
		styleDeleteButton(delete);
		cancel.setOnAction((_) -> confirmation.close());
		delete.setOnAction((_) -> {
			confirmation.close();
			ControllerCuratorFunctions.handleDeleteLesson(
					detailStage,
					lesson,
					onDeleted);
		});

		HBox actions = new HBox(10, cancel, delete);
		actions.setAlignment(Pos.CENTER_RIGHT);
		VBox content = new VBox(14, heading, details, actions);
		content.setPadding(new Insets(24));
		content.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");
		confirmation.setScene(new Scene(content, 450, 185));
		confirmation.setResizable(false);
		confirmation.showAndWait();
	}

	/******
	 *
	 * <p> Method: stylePrimaryButton() </p>
	 *
	 * <p> Description: Applies the primary sage style to a Lesson Details action. </p>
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
	 * <p> Description: Applies the bordered sage-hover style to a Lesson Details
	 * action. </p>
	 *
	 * @param button secondary action button being styled
	 *
	 */
	private static void styleSecondaryButton(Button button) {
		String base =
				"-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 8 14 8 14;"
				+ "-fx-cursor: hand;";
		String hover =
				"-fx-background-color: " + HOVER_BACKGROUND + ";"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-border-color: " + ACCENT_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 8 14 8 14;"
				+ "-fx-cursor: hand;";
		button.setStyle(base);
		button.setOnMouseEntered((_) -> button.setStyle(hover));
		button.setOnMouseExited((_) -> button.setStyle(base));
	}

	/******
	 *
	 * <p> Method: styleDeleteButton() </p>
	 *
	 * <p> Description: Applies the destructive red style to a lesson-deletion
	 * action. </p>
	 *
	 * @param button destructive action button being styled
	 *
	 */
	private static void styleDeleteButton(Button button) {
		button.setStyle(
				"-fx-background-color: white;"
				+ "-fx-text-fill: #B44747;"
				+ "-fx-border-color: #E7B9B9;"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 8 14 8 14;"
				+ "-fx-cursor: hand;");
	}

	/******
	 *
	 * <p> Method: showMessage() </p>
	 *
	 * <p> Description: Displays a styled success or error message associated with
	 * the Lesson Details popup. </p>
	 *
	 * @param owner window that owns the message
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
				+ "-fx-text-fill: " + SECONDARY_TEXT + ";");

		Button close = new Button("Close");
		stylePrimaryButton(close);
		close.setDefaultButton(true);
		close.setOnAction((_) -> messageStage.close());

		HBox actions = new HBox(close);
		actions.setAlignment(Pos.CENTER_RIGHT);
		VBox content = new VBox(14, heading, details, actions);
		content.setPadding(new Insets(24));
		content.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");
		messageStage.setScene(new Scene(content, 460, 185));
		messageStage.setResizable(false);
		messageStage.showAndWait();
	}
	
//	/******
//	 * 
//	 * <p> Method: protected static Button setupLessonLockButton(LessonsLearned lesson, String
//	 * field, boolean currentStatus) </p>
//	 * 
//	 * <p> Description: Creates a button that toggles the lock status of the selected field and
//	 * changes appearance to indicate its current status. </p>
//	 * 
//	 * @param lesson the lesson the field belongs to
//	 * @param field the field to update
//	 * @param currentStatus the current lock status
//	 * @param lessonLockButton
//	 * @return a button
//	 * 
//	 */
//	protected static Button setupLessonLockButton(LessonsLearned lesson, String field,
//			boolean currentStatus) {
//		Button resultButton = new Button("");
//		
//		if (currentStatus) {
//			resultButton.setText("Unlock");
//			stylePrimaryButton(resultButton);
//		}
//		else {
//			resultButton.setText("Lock");
//			styleSecondaryButton(resultButton);
//		}
//		
//		resultButton.setOnAction((_) -> {
//			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, field);
//			
//			//updateLessonButtons();
//		});
//		
//		return resultButton;
//	}
	
//	/******
//	 * 
//	 * <p> Method: Button setupExperienceLockButton(LessonsLearned lesson, String
//	 * field, boolean currentStatus) </p>
//	 * 
//	 * <p> Description: Creates a button that toggles the lock status of the selected field and
//	 * changes appearance to indicate its current status. </p>
//	 * 
//	 * @param experience the experience the field belongs to
//	 * @param field the field to update
//	 * @param currentStatus the current lock status
//	 * @return a button
//	 * 
//	 */
//	protected static Button setupExperienceLockButton(Experience experience, String field,
//			boolean currentStatus) {
//		Button resultButton = new Button("");
//		
//		if (currentStatus) {
//			resultButton.setText("Unlock");
//			stylePrimaryButton(resultButton);
//		}
//		else {
//			resultButton.setText("Lock");
//			styleSecondaryButton(resultButton);
//		}
//		
//		resultButton.setOnAction((_) -> {
//			ControllerCuratorFunctions.handleLockUnlockExperience(experience, field);
//			
//			switch (field) {
//			case "time":
//				if (experience.getTimeLocked()) {
//					resultButton.setText("Unlock");
//					stylePrimaryButton(resultButton);
//				}
//				else {
//					resultButton.setText("Lock");
//					styleSecondaryButton(resultButton);
//				}
//				break;
//				
//			case "what":
//				if (experience.getWhatLocked()) {
//					resultButton.setText("Unlock");
//					stylePrimaryButton(resultButton);
//				}
//				else {
//					resultButton.setText("Lock");
//					styleSecondaryButton(resultButton);
//				}
//				break;
//				
//			case "how":
//				if (experience.getHowLocked()) {
//					resultButton.setText("Unlock");
//					stylePrimaryButton(resultButton);
//				}
//				else {
//					resultButton.setText("Lock");
//					styleSecondaryButton(resultButton);
//				}
//				break;
//				
//			case "effort":
//				if (experience.getEffortLocked()) {
//					resultButton.setText("Unlock");
//					stylePrimaryButton(resultButton);
//				}
//				else {
//					resultButton.setText("Lock");
//					styleSecondaryButton(resultButton);
//				}
//				break;
//			}
//		});
//		
//		return resultButton;
//	}
	
	/******
	 * 
	 * <p>Method: void updateLessonButtons (LessonsLearned lesson, Button LessonLockButton, Button
	 * titleLockButton, Button categoryLockButton, Button problemLockButton, Button
	 * solutionLockButtton) </p>
	 * 
	 * <p> Description: Updates the appearances of all buttons for a given lesson. </p>
	 * 
	 * @param lesson
	 * @param lessonLockButton
	 * @param titleLockButton
	 * @param categoryLockButton
	 * @param problemLockButton
	 * @param solutionLockButton
	 * 
	 */
	protected static void updateLessonButtons(LessonsLearned lesson, Button lessonLockButton,
			Button titleLockButton, Button categoryLockButton, Button problemLockButton,
			Button solutionLockButton) {
		if (lesson.isLocked()) {
			lessonLockButton.setText("Unlock");
			stylePrimaryButton(lessonLockButton);
		}
		else {
			lessonLockButton.setText("Lock");
			styleSecondaryButton(lessonLockButton);
		}
		
		if (lesson.isTitleLocked()) {
			titleLockButton.setText("Unlock");
			stylePrimaryButton(titleLockButton);
		}
		else {
			titleLockButton.setText("Lock");
			styleSecondaryButton(titleLockButton);
		}
		
		if (lesson.isCategoryLocked()) {
			categoryLockButton.setText("Unlock");
			stylePrimaryButton(categoryLockButton);
		}
		else {
			categoryLockButton.setText("Lock");
			styleSecondaryButton(categoryLockButton);
		}
		
		if (lesson.isProblemDescriptionLocked()) {
			problemLockButton.setText("Unlock");
			stylePrimaryButton(problemLockButton);
		}
		else {
			problemLockButton.setText("Lock");
			styleSecondaryButton(problemLockButton);
		}
		
		if (lesson.isSolutionLocked()) {
			solutionLockButton.setText("Unlock");
			stylePrimaryButton(solutionLockButton);
		}
		else {
			solutionLockButton.setText("Lock");
			styleSecondaryButton(solutionLockButton);
		}
	}
	
	/******
	 * 
	 * <p>Method: void updateExperienceButtons (Experience experience, Button expLockButton, Button
	 * timeLockButton, Button whatLockButton, Button howLockButton, Button effortLockButtton) </p>
	 * 
	 * <p> Description: Updates the appearances of all buttons for a given experience. </p>
	 * 
	 * @param experience
	 * @param expLockButton
	 * @param timeLockButton
	 * @param whatLockButton
	 * @param howLockButton
	 * @param effortLockButton
	 * 
	 */
	protected static void updateExperienceButtons(Experience experience, Button expLockButton,
			Button timeLockButton, Button whatLockButton, Button howLockButton,
			Button effortLockButton) {
		if (experience.getExpLocked()) {
			expLockButton.setText("Unlock");
			stylePrimaryButton(expLockButton);
		}
		else {
			expLockButton.setText("Lock");
			styleSecondaryButton(expLockButton);
		}
		
		if (experience.getTimeLocked()) {
			timeLockButton.setText("Unlock");
			stylePrimaryButton(timeLockButton);
		}
		else {
			timeLockButton.setText("Lock");
			styleSecondaryButton(timeLockButton);
		}
		
		if (experience.getWhatLocked()) {
			whatLockButton.setText("Unlock");
			stylePrimaryButton(whatLockButton);
		}
		else {
			whatLockButton.setText("Lock");
			styleSecondaryButton(whatLockButton);
		}
		
		if (experience.getHowLocked()) {
			howLockButton.setText("Unlock");
			stylePrimaryButton(howLockButton);
		}
		else {
			howLockButton.setText("Lock");
			styleSecondaryButton(howLockButton);
		}
		
		if (experience.getEffortLocked()) {
			effortLockButton.setText("Unlock");
			stylePrimaryButton(effortLockButton);
		}
		else {
			effortLockButton.setText("Lock");
			styleSecondaryButton(effortLockButton);
		}
	}
}
