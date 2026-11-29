package guiCuratorFunctions;

import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.User;
import aiServices.ExperienceInsightService;
import guiExperience.ControllerExperience;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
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
 * selected Lesson Details and every associated Experience and provides Publish, Update, Delete,
 * Close, Lock/Unlock, and Get Insights actions. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0         2026-11-27 Initial version
 * @version 1.1         2026-11-29 Added lesson publication controls
 * @version 1.2         2026-11-29 Improved the Lesson Details action layout
 * @version 1.3         2026-11-29 Aligned lock controls with their fields
 * @version 1.4         2026-11-29 Enlarged the Lesson Details popup
 * @version 1.5         2026-11-29 Added Experience creation from Lesson Details
 * @version 1.6         2026-11-29 Right-aligned the Add Experience action
 * @version 1.7         2026-11-29 Refined lesson lock and insight controls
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
	 * @param user active Curator reviewing the lesson
	 * @param lesson lesson whose information is displayed
	 * @param experiences Experiences associated with the lesson
	 * @param onUpdate operation used to open the Update Lesson form
	 * @param onLessonChanged operation used to refresh the calling page after a change
	 * @param onExperienceAdded operation used to reload details after adding an Experience
	 *
	 */
	protected static void displayLessonDetails(
			Stage owner,
			User user,
			LessonsLearned lesson,
			ExperiencesList experiences,
			Runnable onUpdate,
			Runnable onLessonChanged,
			Runnable onExperienceAdded) {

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
		configureHeaderActionSize(insightButton);
		insightButton.setOnAction((_) -> {
			String aiResponse = ExperienceInsightService.analyze(lesson, experiences);
			alertInsights.setHeaderText(aiResponse);
			alertInsights.showAndWait();
		});

		// Creates the control that decides whether Contributors can see time and effort
		Label statsLabel = new Label("Contributors can see time and effort:");
		statsLabel.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");
		statsLabel.setMaxWidth(Double.MAX_VALUE);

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

		// Places the Contributor visibility setting on one consistent row
		HBox.setHgrow(statsLabel, Priority.ALWAYS);
		HBox statsRow = new HBox(16, statsLabel, statsButton);
		statsRow.setAlignment(Pos.CENTER_LEFT);

		// Creates the complete lesson and field lock controls
		Button lessonLockButton = new Button("");
		Button titleLockButton = new Button("");
		Button categoryLockButton = new Button("");
		Button authorLockButton = new Button("");
		Button problemLockButton = new Button("");
		Button solutionLockButton = new Button("");

		updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
				authorLockButton, problemLockButton, solutionLockButton);
		configureHeaderActionSize(lessonLockButton);
		Tooltip lessonLockTooltip = new Tooltip(
				lesson.isLocked()
						? "Unlock the entire lesson"
						: "Lock the entire lesson");
		lessonLockButton.setTooltip(lessonLockTooltip);

		lessonLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "lesson");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					authorLockButton, problemLockButton, solutionLockButton);
			configureHeaderActionSize(lessonLockButton);
			lessonLockTooltip.setText(
					lesson.isLocked()
							? "Unlock the entire lesson"
							: "Lock the entire lesson");
		});

		titleLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "title");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					authorLockButton, problemLockButton, solutionLockButton);
		});

		categoryLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "category");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					authorLockButton, problemLockButton, solutionLockButton);
		});

		authorLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "author");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					authorLockButton, problemLockButton, solutionLockButton);
		});

		problemLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "problem");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					authorLockButton, problemLockButton, solutionLockButton);
		});

		solutionLockButton.setOnAction((_) -> {
			ControllerCuratorFunctions.handleLockUnlockLesson(lesson, "solution");
			updateLessonButtons(lesson, lessonLockButton, titleLockButton, categoryLockButton,
					authorLockButton, problemLockButton, solutionLockButton);
		});
		// Creates the Lesson Details section
		VBox lessonDetails = new VBox(
				14,
				createDetailLabel("Lesson ID", String.valueOf(lesson.getLessonId())),
				createLockableDetailRow("Category", lesson.getCategory(), categoryLockButton),
				createLockableDetailRow("Author", lesson.getAuthor(), authorLockButton),
				createLockableDetailRow(
						"Problem Description",
						lesson.getProblemDescription(),
						problemLockButton),
				createLockableDetailRow("Solution", lesson.getSolution(), solutionLockButton));

		// Creates the complete Experience-history section
		VBox experienceHistory = createExperienceHistory(
				detailStage,
				user,
				lesson,
				experiences,
				onExperienceAdded);

		// Creates the publication action using the lesson's current status
		Button publish = new Button(lesson.isPublished() ? "Unpublish" : "Publish");
		stylePrimaryButton(publish);
		configureHeaderActionSize(publish);

		// Publishes or unpublishes the lesson after the Curator reviews its details
		publish.setOnAction((_) -> {
			try {
				boolean updated = ControllerCuratorFunctions.handleTogglePublication(
						user,
						lesson);

				if (!updated) {
					showMessage(
							detailStage,
							"Unable to Update Lesson",
							"The lesson publication status could not be changed",
							true);
					return;
				}

				publish.setText(lesson.isPublished() ? "Unpublish" : "Publish");
				showMessage(
						detailStage,
						lesson.isPublished() ? "Lesson Published" : "Lesson Unpublished",
						lesson.isPublished()
								? "The lesson is now visible to Viewers"
								: "The lesson is no longer visible to Viewers",
						false);

				if (onLessonChanged != null) {
					onLessonChanged.run();
				}
			} catch (IllegalArgumentException | SecurityException exception) {
				showMessage(
						detailStage,
						"Unable to Update Lesson",
						exception.getMessage(),
						true);
			}
		});

		// Creates and styles the Update action
		Button update = new Button("Update");
		styleSecondaryButton(update);
		configureHeaderActionSize(update);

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
		configureHeaderActionSize(delete);

		// Opens the deletion confirmation popup
		delete.setOnAction((_) -> showDeleteConfirmation(
				detailStage,
				lesson,
				onLessonChanged));

		// Places Publish, Update, and Delete in their own right-aligned row
		HBox headerActions = new HBox(10, publish, update, delete);
		headerActions.setAlignment(Pos.CENTER_RIGHT);

		// Places Insights and the complete lesson lock beside the title
		HBox.setHgrow(heading, Priority.ALWAYS);
		HBox titleRow = new HBox(10, heading, insightButton, lessonLockButton);
		titleRow.setAlignment(Pos.CENTER_LEFT);

		// Places publishing actions above the title like a standard content toolbar
		VBox header = new VBox(14, headerActions, titleRow);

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
				statsRow,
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

		// Displays a larger resizable Lesson Details popup
		detailStage.setScene(new Scene(scroll, 820, 650));
		detailStage.setMinWidth(680);
		detailStage.setMinHeight(520);
		detailStage.setResizable(true);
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
			button.setText("Visible");
			button.setTooltip(new Tooltip("Hide time and effort from Contributors"));
			stylePrimaryButton(button);
		} else {
			button.setText("Hidden");
			button.setTooltip(new Tooltip("Show time and effort to Contributors"));
			styleSecondaryButton(button);
		}
		configureHeaderActionSize(button);
	}

	/******
	 *
	 * <p> Method: createExperienceHistory() </p>
	 *
	 * <p> Description: Creates the Experiences section and displays each associated
	 * Experience in its own card. </p>
	 *
	 * @param detailStage Lesson Details window that owns the Add Experience form
	 * @param user active Curator adding the Experience
	 * @param lesson Lesson receiving the new Experience
	 * @param experiences collection of Experiences associated with the lesson
	 * @param onExperienceAdded operation used to reload details after creation
	 * @return vertically arranged Experience heading and cards
	 *
	 */
	private static VBox createExperienceHistory(
			Stage detailStage,
			User user,
			LessonsLearned lesson,
			ExperiencesList experiences,
			Runnable onExperienceAdded) {
		Label heading = new Label("EXPERIENCES");
		heading.setStyle(
				"-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-font-weight: bold;"
				+ "-fx-text-fill: " + ACCENT_COLOR + ";");

		// Opens the existing Add Experience form for the selected Lesson
		Button addExperience = new Button("Add");
		styleSecondaryButton(addExperience);
		addExperience.setMinWidth(82);
		addExperience.setPrefWidth(82);
		addExperience.setMinHeight(34);
		addExperience.setPrefHeight(34);
		addExperience.setOnAction((_) -> ControllerExperience.displayAddExperience(
				detailStage,
				user,
				lesson.getLessonId(),
				() -> {
					detailStage.close();
					if (onExperienceAdded != null) {
						onExperienceAdded.run();
					}
				}));

		// Aligns the Add action to the right of the Experiences heading
		heading.setMaxWidth(Double.MAX_VALUE);
		HBox.setHgrow(heading, Priority.ALWAYS);
		HBox experienceActions = new HBox(16, heading, addExperience);
		experienceActions.setAlignment(Pos.CENTER_LEFT);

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

				// Places the complete Experience lock beside its heading
				HBox.setHgrow(experienceHeading, Priority.ALWAYS);
				HBox experienceHeader = new HBox(16, experienceHeading, expLockButton);
				experienceHeader.setAlignment(Pos.CENTER_LEFT);

				VBox card = new VBox(
						12,
						experienceHeader,
						createDetailLabel("Author", experience.getAuthor()),
						createLockableDetailRow(
								"Time Spent",
								experience.getTime() + " hours",
								timeLockButton),
						createLockableDetailRow(
								"What Was Done",
								experience.getWhat(),
								whatLockButton),
						createLockableDetailRow(
								"How It Was Done",
								experience.getHow(),
								howLockButton),
						createLockableDetailRow(
								"Team Effort",
								experience.getEffort(),
								effortLockButton));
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

		return new VBox(10, experienceActions, cards);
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
	 * <p> Method: createLockableDetailRow() </p>
	 *
	 * <p> Description: Places a lesson or Experience field on the left and its
	 * lock control on the same row at the right. </p>
	 *
	 * @param name field name displayed above the value
	 * @param value information displayed beneath the field name
	 * @param lockButton lock control associated with the field
	 * @return horizontally aligned field information and lock control
	 *
	 */
	private static HBox createLockableDetailRow(
			String name,
			String value,
			Button lockButton) {
		VBox details = createDetailLabel(name, value);
		HBox.setHgrow(details, Priority.ALWAYS);

		HBox row = new HBox(16, details, lockButton);
		row.setAlignment(Pos.CENTER_LEFT);
		row.setMaxWidth(Double.MAX_VALUE);
		return row;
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
	 * <p> Method: configureHeaderActionSize() </p>
	 *
	 * <p> Description: Gives each Lesson Details header action the same dimensions
	 * so its full label remains visible. </p>
	 *
	 * @param button header action receiving the standard dimensions
	 *
	 */
	private static void configureHeaderActionSize(Button button) {
		button.setMinWidth(105);
		button.setPrefWidth(105);
		button.setMaxWidth(105);
		button.setMinHeight(34);
		button.setPrefHeight(34);
		button.setMaxHeight(34);
	}

	/******
	 *
	 * <p> Method: configureLockButtonSize() </p>
	 *
	 * <p> Description: Gives each field lock control the same dimensions for
	 * consistent right-side alignment. </p>
	 *
	 * @param button lock control receiving the standard dimensions
	 *
	 */
	private static void configureLockButtonSize(Button button) {
		button.setMinWidth(82);
		button.setPrefWidth(82);
		button.setMaxWidth(82);
		button.setMinHeight(34);
		button.setPrefHeight(34);
		button.setMaxHeight(34);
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
	 * titleLockButton, Button categoryLockButton, Button authorLockButton,
	 * Button problemLockButton, Button
	 * solutionLockButtton) </p>
	 *
	 * <p> Description: Updates the appearances of all buttons for a given lesson. </p>
	 *
	 * @param lesson
	 * @param lessonLockButton
	 * @param titleLockButton
	 * @param categoryLockButton
	 * @param authorLockButton
	 * @param problemLockButton
	 * @param solutionLockButton
	 *
	 */
	protected static void updateLessonButtons(LessonsLearned lesson, Button lessonLockButton,
			Button titleLockButton, Button categoryLockButton, Button authorLockButton,
			Button problemLockButton, Button solutionLockButton) {
		configureLockButtonSize(titleLockButton);
		configureLockButtonSize(categoryLockButton);
		configureLockButtonSize(authorLockButton);
		configureLockButtonSize(problemLockButton);
		configureLockButtonSize(solutionLockButton);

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

		if (lesson.isAuthorLocked()) {
			authorLockButton.setText("Unlock");
			stylePrimaryButton(authorLockButton);
		}
		else {
			authorLockButton.setText("Lock");
			styleSecondaryButton(authorLockButton);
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
		configureLockButtonSize(expLockButton);
		configureLockButtonSize(timeLockButton);
		configureLockButtonSize(whatLockButton);
		configureLockButtonSize(howLockButton);
		configureLockButtonSize(effortLockButton);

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
