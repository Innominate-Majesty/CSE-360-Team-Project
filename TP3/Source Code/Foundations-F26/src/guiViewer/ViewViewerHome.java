package guiViewer;

import java.util.List;

import entityClasses.Experience;
import entityClasses.ExperiencesList;
import entityClasses.LessonsLearned;
import entityClasses.LessonsLearnedList;
import entityClasses.User;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.binding.NumberBinding;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.Stage;

/******
 *
 * <p> Title: ViewViewerHome Class. </p>
 *
 * <p> Description: Displays the JavaFX-based Viewer Home page using the same
 * muted sage theme and header layout as the Contributor and Curator pages. This
 * page displays published lesson cards, partial search results, and read-only
 * lesson and Experience details. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-11-14 Initial Viewer Home page version
	 * @version 1.1 2026-11-25 Added published lesson search and details interface
	 * @version 1.2 2026-11-29 Updated browsing labels and conditional Clear button
 *
 */

public class ViewViewerHome {

	// Stores the original page size used by the responsive layout
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;

	// Defines the shared muted sage colors
	private static final String PAGE_BACKGROUND = "#F1F4F0";
	private static final String SURFACE_COLOR = "#FFFFFF";
	private static final String ACCENT_COLOR = "#405D52";
	private static final String HOVER_BACKGROUND = "#E1E9E4";
	private static final String PRIMARY_TEXT = "#203029";
	private static final String SECONDARY_TEXT = "#65736B";
	private static final String BORDER_COLOR = "#CAD7D0";

	// Sizes each card so six lessons appear before the list begins scrolling
	private static final double LESSON_CARD_HEIGHT = 42;

	// Displays the Viewer page heading and personalized welcome message
	protected static Label label_PageTitle = new Label("Viewer Workspace");
	protected static Label label_Welcome = new Label();

	// Opens the account-related actions
	protected static Button button_AccountSettings = new Button("Account Settings");

	// Labels the published lesson search and result sections
	private static Label label_SearchHeading = new Label("EXPLORE LESSONS");
	private static Label label_ResultsHeading = new Label("EXPLORE LESSONS");

	// Accepts a partial title, keyword, category, author, or lesson ID
	protected static TextField textfield_Search = new TextField();

	// Runs or clears the current published lesson search
	private static Button button_Search = new Button("Search");
	private static Button button_Clear = new Button("Clear");
	private static Label label_Suggestions = new Label("Try:");
	private static HBox box_Suggestions = new HBox(8);

	// Provides the white cards behind the search and lesson results
	private static Pane pane_SearchCard = new Pane();
	private static Pane pane_ResultsCard = new Pane();

	// Displays the published lesson title cards inside a scrollable collection
	private static VBox box_Lessons = new VBox(8);
	private static ScrollPane scroll_Lessons = new ScrollPane(box_Lessons);

	// Displays the active account and actions inside Account Settings
	private static Label label_MenuUserName = new Label();
	private static Label label_AccountUpdates = new Label("Account Updates");
	private static Label label_Logout = new Label("Logout");
	private static Label label_Quit = new Label("Quit");
	private static Popup menu_AccountSettings = new Popup();

	// Stores the shared Viewer page state
	private static ViewViewerHome theView;
	protected static Stage theStage;
	protected static User theUser;
	private static Pane theRootPane;
	private static StackPane theResponsiveRoot;
	private static Group theScaledContent;
	private static Scene theViewerHomeScene;

	// Identifies Viewer when returning from Account Updates
	protected static final int theRole = 4;

	/******
	 *
	 * <p> Method: displayViewerHome() </p>
	 *
	 * <p> Description: Populates and displays the Viewer Home page for the active
	 * user. </p>
	 *
	 * @param ps JavaFX Stage used to display the Viewer Home page
	 * @param user active user entering the Viewer role
	 *
	 */

	public static void displayViewerHome(Stage ps, User user) {
		theStage = ps;
		theUser = user;

		if (theView == null) {
			theView = new ViewViewerHome();
		}

		applicationMain.FoundationsMain.activeHomePage = theRole;

		// Displays the username inside Account Settings
		label_MenuUserName.setText(theUser.getUserName());

		// Chooses the best available name for the welcome message
		String preferredName = theUser.getPreferredFirstName();
		if (preferredName == null || preferredName.isBlank()) {
			preferredName = theUser.getFirstName();
		}
		if (preferredName == null || preferredName.isBlank()) {
			preferredName = theUser.getUserName();
		}

		label_Welcome.setText("Welcome, " + preferredName);

		theStage.setTitle("CSE 360 Foundations: Viewer Home Page");
		theStage.setScene(theViewerHomeScene);
		theStage.show();

		// Clears any search left from an earlier Viewer session
		clearSearchField();

		// Loads the current collection of published lessons
		ControllerViewerHome.loadPublishedLessons();
	}

	/******
	 *
	 * <p> Constructor: ViewViewerHome() </p>
	 *
	 * <p> Description: Creates the shared Viewer Home layout and Account Settings
	 * menu. </p>
	 *
	 */

	private ViewViewerHome() {
		theRootPane = new Pane();
		theRootPane.setPrefSize(width, height);
		theRootPane.setMinSize(width, height);
		theRootPane.setMaxSize(width, height);
		theRootPane.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");

		theScaledContent = new Group(theRootPane);
		theResponsiveRoot = new StackPane(theScaledContent);
		theResponsiveRoot.setAlignment(Pos.CENTER);
		theResponsiveRoot.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");

		theViewerHomeScene = new Scene(theResponsiveRoot, width, height);
		configureResponsiveLayout();

		setupLabelUI(label_PageTitle, "Helvetica", 14, 360, Pos.BASELINE_LEFT, 30, 15);
		label_PageTitle.setStyle(
				"-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-font-weight: bold;");

		setupLabelUI(label_Welcome, "Helvetica", 27, 500, Pos.BASELINE_LEFT, 30, 38);
		label_Welcome.setStyle(
				"-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-font-weight: bold;");

		setupButtonUI(button_AccountSettings, "Helvetica", 12, 170, Pos.CENTER, 600, 31);
		styleSecondaryButton(button_AccountSettings);
		configureAccountMenu();
		configureLessonWorkspace();

		theRootPane.getChildren().addAll(
				pane_SearchCard,
				pane_ResultsCard,
				label_PageTitle,
				label_Welcome,
				button_AccountSettings,
				label_SearchHeading,
				label_ResultsHeading,
				textfield_Search,
				button_Search,
				button_Clear,
				box_Suggestions,
				scroll_Lessons);
	}

	/******
	 *
	 * <p> Method: configureLessonWorkspace() </p>
	 *
	 * <p> Description: Builds the published lesson search card and scrollable
	 * result area used by the Viewer Home page. </p>
	 *
	 */
	private static void configureLessonWorkspace() {

		// Positions and styles the white published lesson search card
		pane_SearchCard.setLayoutX(20);
		pane_SearchCard.setLayoutY(105);
		pane_SearchCard.setPrefSize(760, 110);
		styleSurfaceCard(pane_SearchCard);

		// Positions the heading inside the published lesson search card
		setupLabelUI(
				label_SearchHeading,
				"Helvetica",
				12,
				300,
				Pos.BASELINE_LEFT,
				38,
				120);
		styleSectionHeading(label_SearchHeading);

		// Positions and styles the partial keyword search field
		textfield_Search.setLayoutX(38);
		textfield_Search.setLayoutY(157);
		textfield_Search.setPrefSize(472, 34);
		textfield_Search.setPromptText(
				"Search by title, keyword, category, author, or lesson ID");
		styleTextField(textfield_Search);

		// Shows Clear only after the Viewer enters search text
		button_Clear.setVisible(false);
		textfield_Search.textProperty().addListener(
				(_, _, newText) -> button_Clear.setVisible(
						newText != null && !newText.isBlank()));

		// Runs the published lesson search when Enter is pressed
		textfield_Search.setOnAction(
				(_) -> ControllerViewerHome.performSearch(textfield_Search.getText()));

		// Positions and connects the Search button
		setupButtonUI(button_Search, "Helvetica", 12, 105, Pos.CENTER, 525, 157);
		stylePrimaryButton(button_Search);
		button_Search.setOnAction(
				(_) -> ControllerViewerHome.performSearch(textfield_Search.getText()));

		// Positions and connects the Clear button
		setupButtonUI(button_Clear, "Helvetica", 12, 105, Pos.CENTER, 645, 157);
		styleSecondaryButton(button_Clear);
		button_Clear.setOnAction((_) -> ControllerViewerHome.clearSearch());

		// Configures the row of AI-recommended search terms
		label_Suggestions.setFont(Font.font("Helvetica", 11));
		label_Suggestions.setStyle("-fx-text-fill: " + SECONDARY_TEXT + ";");
		box_Suggestions.setAlignment(Pos.CENTER_LEFT);
		box_Suggestions.setLayoutX(38);
		box_Suggestions.setLayoutY(193);
		box_Suggestions.getChildren().setAll(label_Suggestions);

		// Positions the heading above the published lesson collection
		setupLabelUI(
				label_ResultsHeading,
				"Helvetica",
				12,
				500,
				Pos.BASELINE_LEFT,
				30,
				228);
		styleSectionHeading(label_ResultsHeading);

		// Positions and styles the white result card
		pane_ResultsCard.setLayoutX(20);
		pane_ResultsCard.setLayoutY(255);
		pane_ResultsCard.setPrefSize(760, 325);
		styleSurfaceCard(pane_ResultsCard);

		// Arranges published lesson cards with consistent spacing
		box_Lessons.setPadding(new Insets(8));
		box_Lessons.setFillWidth(true);
		box_Lessons.setStyle("-fx-background-color: " + SURFACE_COLOR + ";");

		// Makes long published lesson collections vertically scrollable
		scroll_Lessons.setLayoutX(25);
		scroll_Lessons.setLayoutY(260);
		scroll_Lessons.setPrefSize(750, 315);
		scroll_Lessons.setFitToWidth(true);
		scroll_Lessons.setFitToHeight(false);
		scroll_Lessons.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
		scroll_Lessons.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
		scroll_Lessons.setPannable(true);
		scroll_Lessons.setStyle(
				"-fx-background-color: transparent;"
				+ "-fx-background: transparent;"
				+ "-fx-border-color: transparent;");
	}

	/******
	 *
	 * <p> Method: setupLabelUI() </p>
	 *
	 * <p> Description: Applies the shared size, alignment, and position to a label. </p>
	 *
	 * @param label label being configured
	 * @param fontFamily font family used by the label
	 * @param fontSize font size used by the label
	 * @param labelWidth minimum label width
	 * @param alignment text alignment inside the label
	 * @param x horizontal page position
	 * @param y vertical page position
	 *
	 */

	private static void setupLabelUI(
			Label label,
			String fontFamily,
			double fontSize,
			double labelWidth,
			Pos alignment,
			double x,
			double y) {
		label.setFont(Font.font(fontFamily, fontSize));
		label.setMinWidth(labelWidth);
		label.setAlignment(alignment);
		label.setLayoutX(x);
		label.setLayoutY(y);
	}

	/******
	 *
	 * <p> Method: setupButtonUI() </p>
	 *
	 * <p> Description: Applies the shared size, alignment, and position to a button. </p>
	 *
	 * @param button button being configured
	 * @param fontFamily font family used by the button
	 * @param fontSize font size used by the button
	 * @param buttonWidth button width
	 * @param alignment button content alignment
	 * @param x horizontal page position
	 * @param y vertical page position
	 *
	 */

	private static void setupButtonUI(
			Button button,
			String fontFamily,
			double fontSize,
			double buttonWidth,
			Pos alignment,
			double x,
			double y) {
		button.setFont(Font.font(fontFamily, fontSize));
		button.setMinWidth(buttonWidth);
		button.setPrefWidth(buttonWidth);
		button.setMinHeight(34);
		button.setAlignment(alignment);
		button.setLayoutX(x);
		button.setLayoutY(y);
	}

	/******
	 *
	 * <p> Method: styleSurfaceCard() </p>
	 *
	 * <p> Description: Applies the shared white card style to one Viewer page
	 * container. </p>
	 *
	 * @param node page container receiving the shared surface style
	 *
	 */
	private static void styleSurfaceCard(Node node) {

		// Applies the white background, sage outline, and rounded corners
		node.setStyle(
				"-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 10;"
				+ "-fx-background-radius: 10;");
	}

	/******
	 *
	 * <p> Method: styleSectionHeading() </p>
	 *
	 * <p> Description: Applies the shared sage heading style to a Viewer page
	 * section label. </p>
	 *
	 * @param label section heading receiving the shared style
	 *
	 */
	private static void styleSectionHeading(Label label) {

		// Applies the compact uppercase section heading style
		label.setStyle(
				"-fx-text-fill: " + ACCENT_COLOR + ";"
				+ "-fx-font-weight: bold;");
	}

	/******
	 *
	 * <p> Method: styleTextField() </p>
	 *
	 * <p> Description: Applies the shared white input-field style to the published
	 * lesson search field. </p>
	 *
	 * @param field search field receiving the shared style
	 *
	 */
	private static void styleTextField(TextField field) {

		// Applies the white background, sage outline, and rounded corners
		field.setStyle(
				"-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-prompt-text-fill: " + SECONDARY_TEXT + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-padding: 7 10 7 10;"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-focus-color: transparent;"
				+ "-fx-faint-focus-color: transparent;");
	}

	/******
	 *
	 * <p> Method: stylePrimaryButton() </p>
	 *
	 * <p> Description: Applies the shared sage primary-button style and hover
	 * behavior. </p>
	 *
	 * @param button primary action button receiving the shared style
	 *
	 */
	private static void stylePrimaryButton(Button button) {

		// Defines the normal primary action appearance
		String normalStyle =
				"-fx-background-color: " + ACCENT_COLOR + ";"
				+ "-fx-text-fill: white;"
				+ "-fx-background-radius: 8;"
				+ "-fx-cursor: hand;";

		// Defines the softer dark-sage hover appearance
		String hoverStyle = normalStyle
				+ "-fx-background-color: #334B42;";

		// Applies the normal and hover appearances
		button.setStyle(normalStyle);
		button.setOnMouseEntered((_) -> button.setStyle(hoverStyle));
		button.setOnMouseExited((_) -> button.setStyle(normalStyle));
	}

	/******
	 *
	 * <p> Method: displayPublishedLessons() </p>
	 *
	 * <p> Description: Displays the complete collection of published lesson cards
	 * when the Viewer page first opens or a search is cleared. </p>
	 *
	 * @param lessons published lessons available to the Viewer
	 *
	 */
	protected static void displayPublishedLessons(LessonsLearnedList lessons) {

		// Identifies the collection as the complete published lesson list
		label_ResultsHeading.setText("EXPLORE LESSONS");

		// Displays the available lesson cards or an empty collection message
		populateLessonCards(
				lessons,
				"No lessons are available to explore yet");
	}

	/******
	 *
	 * <p> Method: displaySearchResults() </p>
	 *
	 * <p> Description: Displays published lesson cards returned by the current
	 * partial keyword search. </p>
	 *
	 * @param lessons published lessons matching the search text
	 * @param query search text entered by the Viewer
	 *
	 */
	protected static void displaySearchResults(
			LessonsLearnedList lessons,
			String query) {

		// Identifies the collection as published lesson search results
		label_ResultsHeading.setText("SEARCH RESULTS");

		// Displays matching lesson cards or a clear no-result message
		populateLessonCards(
				lessons,
				"No lessons matched \"" + query + "\"");
	}

	/******
	 *
	 * <p> Method: clearSearchField() </p>
	 *
	 * <p> Description: Removes the current text from the published lesson search
	 * field. </p>
	 *
	 */
	protected static void clearSearchField() {

		// Clears the current partial keyword search
		textfield_Search.clear();
	}

	/******
	 *
	 * <p> Method: showSuggestionsLoading() </p>
	 *
	 * <p> Description: Replaces the suggestion chips with a loading message while
	 * the shared AI service is working. </p>
	 *
	 */
	protected static void showSuggestionsLoading() {
		label_Suggestions.setText("Finding suggestions...");
		box_Suggestions.getChildren().setAll(label_Suggestions);
	}

	/******
	 *
	 * <p> Method: displaySuggestions() </p>
	 *
	 * <p> Description: Displays clickable suggested search terms. Selecting a
	 * term fills the search field and searches published lessons. </p>
	 *
	 * @param terms suggested search terms displayed to the Viewer
	 *
	 */
	protected static void displaySuggestions(List<String> terms) {
		label_Suggestions.setText("Try:");
		box_Suggestions.getChildren().setAll(label_Suggestions);

		for (String term : terms) {
			Button chip = new Button(term);
			chip.setFont(Font.font("Helvetica", 10));
			chip.setMinHeight(22);
			chip.setPrefHeight(22);
			chip.setStyle(
					"-fx-background-color: " + SURFACE_COLOR + ";"
					+ "-fx-text-fill: " + PRIMARY_TEXT + ";"
					+ "-fx-border-color: " + BORDER_COLOR + ";"
					+ "-fx-border-radius: 8;"
					+ "-fx-background-radius: 8;"
					+ "-fx-padding: 2 10 2 10;"
					+ "-fx-cursor: hand;");
			chip.setOnAction((_) -> {
				textfield_Search.setText(term);
				ControllerViewerHome.performSearch(term);
			});
			box_Suggestions.getChildren().add(chip);
		}
	}

	/******
	 *
	 * <p> Method: populateLessonCards() </p>
	 *
	 * <p> Description: Replaces the current result collection with clickable
	 * published lesson cards or the supplied empty-state message. </p>
	 *
	 * @param lessons published lessons that should be displayed
	 * @param emptyMessage message displayed when the collection is empty
	 *
	 */
	private static void populateLessonCards(
			LessonsLearnedList lessons,
			String emptyMessage) {

		// Removes cards and messages from the earlier result collection
		box_Lessons.getChildren().clear();

		// Displays a clear message when no published lessons are available
		if (lessons == null || lessons.isEmpty()) {
			Label emptyLabel = new Label(emptyMessage);
			emptyLabel.setWrapText(true);
			emptyLabel.setMaxWidth(Double.MAX_VALUE);
			emptyLabel.setStyle(
					"-fx-text-fill: " + SECONDARY_TEXT + ";"
					+ "-fx-font-family: 'Helvetica';"
					+ "-fx-font-size: 13;"
					+ "-fx-padding: 16;");
			box_Lessons.getChildren().add(emptyLabel);
			return;
		}

		// Creates one clickable card for every published lesson
		for (LessonsLearned lesson : lessons.getLessons()) {
			box_Lessons.getChildren().add(createLessonCard(lesson));
		}
	}

	/******
	 *
	 * <p> Method: createLessonCard() </p>
	 *
	 * <p> Description: Creates one clickable published lesson card containing its
	 * title, category, author, and lesson ID. </p>
	 *
	 * @param lesson published lesson represented by the card
	 * @return clickable card for the specified published lesson
	 *
	 */
	private static VBox createLessonCard(LessonsLearned lesson) {

		// Displays the published lesson title as the card heading
		Label titleLabel = new Label(lesson.getTitle());
		titleLabel.setWrapText(true);
		titleLabel.setMaxWidth(Double.MAX_VALUE);
		titleLabel.setStyle(
				"-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 15;"
				+ "-fx-font-weight: bold;");

		// Displays supporting information beneath the lesson title
		String category = lesson.getCategory() == null
				? "Uncategorized"
				: lesson.getCategory();
		String author = lesson.getAuthor() == null
				? "Unknown author"
				: lesson.getAuthor();
		Label detailsLabel = new Label(
				category + "  •  By " + author
				+ "  •  Lesson ID " + lesson.getLessonId());
		detailsLabel.setWrapText(true);
		detailsLabel.setMaxWidth(Double.MAX_VALUE);
		detailsLabel.setStyle(
				"-fx-text-fill: " + SECONDARY_TEXT + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;");

		// Groups the lesson title and supporting information into one card
		VBox card = new VBox(2, titleLabel, detailsLabel);
		card.setPadding(new Insets(4, 12, 4, 12));
		card.setMaxWidth(Double.MAX_VALUE);
		card.setMinHeight(LESSON_CARD_HEIGHT);
		card.setPrefHeight(LESSON_CARD_HEIGHT);
		card.setMaxHeight(LESSON_CARD_HEIGHT);

		// Defines the normal and hover appearances for the lesson card
		String normalStyle =
				"-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-cursor: hand;";
		String hoverStyle = normalStyle
				+ "-fx-background-color: " + HOVER_BACKGROUND + ";"
				+ "-fx-border-color: " + ACCENT_COLOR + ";";

		// Connects the card appearance and read-only details action
		card.setStyle(normalStyle);
		card.setOnMouseEntered((_) -> card.setStyle(hoverStyle));
		card.setOnMouseExited((_) -> card.setStyle(normalStyle));
		card.setOnMouseClicked(
				(_) -> ControllerViewerHome.openLessonDetails(lesson.getLessonId()));

		// Returns the configured published lesson card
		return card;
	}

	/******
	 *
	 * <p> Method: displayUnavailableLessonMessage() </p>
	 *
	 * <p> Description: Explains that a selected lesson can no longer be viewed
	 * because it was removed or unpublished after the lesson list was loaded. </p>
	 *
	 */
	protected static void displayUnavailableLessonMessage() {

		// Creates the unavailable lesson information dialog
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.initOwner(theStage);
		alert.setTitle("Lesson Unavailable");
		alert.setHeaderText("This lesson is no longer available");
		alert.setContentText(
				"The lesson may have been unpublished or removed. "
				+ "The published lesson list has been refreshed.");

		// Applies the shared Viewer colors to the information dialog
		alert.getDialogPane().setStyle(
				"-fx-background-color: " + PAGE_BACKGROUND + ";"
				+ "-fx-font-family: 'Helvetica';");

		// Waits for the Viewer to close the information dialog
		alert.showAndWait();
	}

	/******
	 *
	 * <p> Method: displayLessonDetails() </p>
	 *
	 * <p> Description: Opens one published lesson and its associated Experience
	 * history in a read-only window. The Viewer cannot update or delete content
	 * from this window. </p>
	 *
	 * @param lesson published lesson selected by the Viewer
	 * @param experiences Experience history associated with the selected lesson
	 *
	 */
	protected static void displayLessonDetails(
			LessonsLearned lesson,
			ExperiencesList experiences) {

		// Creates the read-only lesson details window
		Stage detailsStage = new Stage();
		detailsStage.initOwner(theStage);
		detailsStage.initModality(Modality.WINDOW_MODAL);
		detailsStage.setTitle("Published Lesson Details");

		// Displays the selected published lesson title
		Label titleLabel = new Label(lesson.getTitle());
		titleLabel.setWrapText(true);
		titleLabel.setMaxWidth(Double.MAX_VALUE);
		titleLabel.setStyle(
				"-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 24;"
				+ "-fx-font-weight: bold;");

		// Arranges the read-only lesson information vertically
		VBox detailsContent = new VBox(11);
		detailsContent.setPadding(new Insets(22));
		detailsContent.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");
		detailsContent.getChildren().addAll(
				titleLabel,
				createDetailField("LESSON ID", String.valueOf(lesson.getLessonId())),
				createDetailField("CATEGORY", lesson.getCategory()),
				createDetailField("AUTHOR", lesson.getAuthor()),
				createDetailField(
						"PROBLEM DESCRIPTION",
						lesson.getProblemDescription()),
				createDetailField("SOLUTION", lesson.getSolution()));

		// Adds the Experience history heading below the lesson information
		Label experienceHeading = new Label("EXPERIENCES");
		experienceHeading.setStyle(
				"-fx-text-fill: " + ACCENT_COLOR + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 13;"
				+ "-fx-font-weight: bold;"
				+ "-fx-padding: 12 0 2 0;");
		detailsContent.getChildren().add(experienceHeading);

		// Displays a message when the published lesson has no Experience history
		if (experiences == null || experiences.isEmpty()) {
			detailsContent.getChildren().add(
					createDetailField(
							"EXPERIENCE HISTORY",
							"No experiences have been added to this lesson"));
		} else {

			// Adds one read-only card for every associated Experience
			for (Experience experience : experiences.getExperiences()) {
				detailsContent.getChildren().add(createExperienceCard(experience));
			}
		}

		// Makes long lesson and Experience details vertically scrollable
		ScrollPane detailsScroll = new ScrollPane(detailsContent);
		detailsScroll.setFitToWidth(true);
		detailsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
		detailsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
		detailsScroll.setStyle(
				"-fx-background-color: transparent;"
				+ "-fx-background: transparent;"
				+ "-fx-border-color: transparent;");

		// Creates the only action available from the read-only details window
		Button closeButton = new Button("Close");
		closeButton.setMinWidth(110);
		closeButton.setMinHeight(36);
		stylePrimaryButton(closeButton);
		closeButton.setOnAction((_) -> detailsStage.close());

		// Aligns the Close button beneath the scrollable lesson details
		HBox closeRow = new HBox(closeButton);
		closeRow.setAlignment(Pos.CENTER_RIGHT);

		// Builds and displays the complete read-only details window
		VBox detailsRoot = new VBox(10, detailsScroll, closeRow);
		detailsRoot.setPadding(new Insets(0, 18, 16, 18));
		detailsRoot.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");
		VBox.setVgrow(detailsScroll, Priority.ALWAYS);

		Scene detailsScene = new Scene(detailsRoot, 650, 560);
		detailsStage.setScene(detailsScene);
		detailsStage.setMinWidth(520);
		detailsStage.setMinHeight(430);
		detailsStage.showAndWait();
	}

	/******
	 *
	 * <p> Method: createDetailField() </p>
	 *
	 * <p> Description: Creates one read-only labeled value for the published
	 * lesson details window. </p>
	 *
	 * @param heading uppercase heading describing the displayed value
	 * @param value lesson or Experience value displayed beneath the heading
	 * @return vertically arranged read-only details field
	 *
	 */
	private static VBox createDetailField(String heading, String value) {

		// Creates the compact sage field heading
		Label headingLabel = new Label(heading);
		headingLabel.setStyle(
				"-fx-text-fill: " + ACCENT_COLOR + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 11;"
				+ "-fx-font-weight: bold;");

		// Displays the stored value or a clear fallback message
		String displayedValue = value == null || value.isBlank()
				? "Not provided"
				: value;
		Label valueLabel = new Label(displayedValue);
		valueLabel.setWrapText(true);
		valueLabel.setMaxWidth(Double.MAX_VALUE);
		valueLabel.setStyle(
				"-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 13;");

		// Returns the heading and value as one details field
		return new VBox(3, headingLabel, valueLabel);
	}

	/******
	 *
	 * <p> Method: createExperienceCard() </p>
	 *
	 * <p> Description: Creates one read-only card containing the stored fields for
	 * an Experience associated with the selected published lesson. </p>
	 *
	 * @param experience Experience represented by the details card
	 * @return read-only card containing the Experience information
	 *
	 */
	private static VBox createExperienceCard(Experience experience) {

		// Identifies the Experience by its database ID
		Label cardHeading = new Label(
				"Experience " + experience.getExperienceId());
		cardHeading.setStyle(
				"-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 14;"
				+ "-fx-font-weight: bold;");

		// Arranges every stored Experience field inside one card
		VBox card = new VBox(
				8,
				cardHeading,
				createDetailField("AUTHOR", experience.getAuthor()),
				createDetailField(
						"TIME SPENT",
						String.valueOf(experience.getTime()) + " hours"),
				createDetailField("WHAT WAS DONE", experience.getWhat()),
				createDetailField("HOW IT WAS DONE", experience.getHow()),
				createDetailField("TEAM EFFORT", experience.getEffort()));
		card.setPadding(new Insets(14));
		card.setMaxWidth(Double.MAX_VALUE);
		styleSurfaceCard(card);

		// Returns the configured read-only Experience card
		return card;
	}

	/******
	 *
	 * <p> Method: styleSecondaryButton() </p>
	 *
	 * <p> Description: Applies the shared white secondary-button style. </p>
	 *
	 * @param button button receiving the shared style
	 *
	 */

	private static void styleSecondaryButton(Button button) {
		String normalStyle =
				"-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-text-fill: " + PRIMARY_TEXT + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-border-radius: 8;"
				+ "-fx-background-radius: 8;"
				+ "-fx-cursor: hand;";
		String hoverStyle = normalStyle
				+ "-fx-background-color: " + HOVER_BACKGROUND + ";"
				+ "-fx-border-color: " + ACCENT_COLOR + ";";

		button.setStyle(normalStyle);
		button.setOnMouseEntered((_) -> button.setStyle(hoverStyle));
		button.setOnMouseExited((_) -> button.setStyle(normalStyle));
	}

	/******
	 *
	 * <p> Method: configureAccountMenu() </p>
	 *
	 * <p> Description: Builds the Account Settings menu and connects its actions. </p>
	 *
	 */

	private static void configureAccountMenu() {
		label_MenuUserName.setMinWidth(170);
		label_MenuUserName.setStyle(
				"-fx-text-fill: " + SECONDARY_TEXT + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 12;"
				+ "-fx-padding: 7 12 5 12;");

		styleMenuAction(label_AccountUpdates, false);
		styleMenuAction(label_Logout, false);
		styleMenuAction(label_Quit, true);

		VBox menuContent = new VBox(
				2,
				label_MenuUserName,
				new Separator(),
				label_AccountUpdates,
				new Separator(),
				label_Logout,
				label_Quit);
		menuContent.setMinWidth(185);
		menuContent.setStyle(
				"-fx-background-color: " + SURFACE_COLOR + ";"
				+ "-fx-border-color: " + BORDER_COLOR + ";"
				+ "-fx-border-width: 1;"
				+ "-fx-background-radius: 8;"
				+ "-fx-border-radius: 8;"
				+ "-fx-padding: 5;"
				+ "-fx-effect: dropshadow(gaussian, rgba(38, 51, 45, 0.18), 12, 0.15, 0, 4);");

		menu_AccountSettings.getContent().add(menuContent);
		menu_AccountSettings.setAutoHide(true);
		menu_AccountSettings.setHideOnEscape(true);

		label_AccountUpdates.setOnMouseClicked((_) -> {
			menu_AccountSettings.hide();
			ControllerViewerHome.performUpdate();
		});
		label_Logout.setOnMouseClicked((_) -> {
			menu_AccountSettings.hide();
			ControllerViewerHome.performLogout();
		});
		label_Quit.setOnMouseClicked((_) -> {
			menu_AccountSettings.hide();
			ControllerViewerHome.performQuit();
		});

		button_AccountSettings.setOnAction((_) -> showAccountMenu());
		button_AccountSettings.addEventHandler(
				MouseEvent.MOUSE_ENTERED,
				(_) -> showAccountMenu());
	}

	/******
	 *
	 * <p> Method: styleMenuAction() </p>
	 *
	 * <p> Description: Applies the shared Account Settings action style. </p>
	 *
	 * @param action menu label receiving the style
	 * @param destructive true when the action closes the application
	 *
	 */

	private static void styleMenuAction(Label action, boolean destructive) {
		String textColor = destructive ? "#C33C3C" : PRIMARY_TEXT;
		String normalStyle =
				"-fx-text-fill: " + textColor + ";"
				+ "-fx-font-family: 'Helvetica';"
				+ "-fx-font-size: 13;"
				+ "-fx-padding: 9 12 9 12;"
				+ "-fx-background-radius: 6;"
				+ "-fx-cursor: hand;";
		String hoverStyle = normalStyle
				+ "-fx-background-color: " + HOVER_BACKGROUND + ";";

		action.setMaxWidth(Double.MAX_VALUE);
		action.setStyle(normalStyle);
		action.setOnMouseEntered((_) -> action.setStyle(hoverStyle));
		action.setOnMouseExited((_) -> action.setStyle(normalStyle));
	}

	/******
	 *
	 * <p> Method: showAccountMenu() </p>
	 *
	 * <p> Description: Displays Account Settings beneath its button. </p>
	 *
	 */

	private static void showAccountMenu() {
		if (menu_AccountSettings.isShowing() || button_AccountSettings.getScene() == null) {
			return;
		}

		Point2D location = button_AccountSettings.localToScreen(
				0,
				button_AccountSettings.getHeight() + 6);

		if (location != null) {
			menu_AccountSettings.show(
					button_AccountSettings.getScene().getWindow(),
					location.getX(),
					location.getY());
		}
	}

	/******
	 *
	 * <p> Method: configureResponsiveLayout() </p>
	 *
	 * <p> Description: Scales and centers the Viewer interface when the window size
	 * changes. </p>
	 *
	 */

	private static void configureResponsiveLayout() {
		DoubleBinding widthScale = theResponsiveRoot.widthProperty().divide(width);
		DoubleBinding heightScale = theResponsiveRoot.heightProperty().divide(height);
		NumberBinding pageScale = Bindings.min(widthScale, heightScale);

		theScaledContent.scaleXProperty().bind(pageScale);
		theScaledContent.scaleYProperty().bind(pageScale);
	}
}
