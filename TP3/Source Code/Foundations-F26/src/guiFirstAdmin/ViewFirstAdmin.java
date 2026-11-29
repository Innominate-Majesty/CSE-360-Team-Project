package guiFirstAdmin;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.paint.Color;


/*******
 * <p> Title: ViewFirstAdmin Class</p>
 * 
 * <p> Description: The FirstAdmin Page View.  This class is used to require the very first user of
 * the system to specify an Admin Username and Password when there is no database for the
 * application.  This avoids the common weakness practice of hard coding credentials into the 
 * application.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @version 1.0		2025-08-15 Initial version
 *
 * @version 2.00	2026-09-14 Added password validation for TP1 - Alexander Robert Murray
 * @version 2.10	2026-09-20 Changed colors and added presets for TP1
 *   
 *  
 */

public class ViewFirstAdmin {

	/*-********************************************************************************************

	Attributes

	 */

	// These are the application values required by the user interface
	
	private static double width = applicationMain.FoundationsMain.WINDOW_WIDTH;
	private static double height = applicationMain.FoundationsMain.WINDOW_HEIGHT;
	
	// Theme Color Presets
	// Defines the soft off-white/pale sage background selected by the team
	private static final String PAGE_BACKGROUND = "#F5F7F4";

	// Defines the pure white background used for inputs and cards
	private static final String CARD_BACKGROUND = "#FFFFFF";

	// Defines the muted sage green used for primary buttons and accents
	private static final String ACCENT_COLOR = "#607D70";

	// Defines the deeper forest sage displayed when hovering over an accent button
	private static final String ACCENT_HOVER = "#4F6A5E";

	// Defines the soft mint-tinted gray used when highlighting cards and focused fields
	private static final String HOVER_BACKGROUND = "#E8F0EB";

	// Defines the deep forest slate-charcoal used for primary text
	private static final String PRIMARY_TEXT = "#26332D";

	// Defines the muted sage-gray used for secondary text and subheadings
	private static final String SECONDARY_TEXT = "#69776F";

	// Defines the light sage-gray border used around cards, fields, and panels
	private static final String BORDER_COLOR = "#D8E2DC";
		
	// Style presets constructed from color constants
	private static final String STYLE_BUTTON = 
			"-fx-background-color: " + ACCENT_COLOR + "; -fx-text-fill: " + CARD_BACKGROUND + 
			"; -fx-background-radius: 6; -fx-cursor: hand;";
	private static final String STYLE_BUTTON_HOVER = 
			"-fx-background-color: " + ACCENT_HOVER + "; -fx-text-fill: " + CARD_BACKGROUND + 
			"; -fx-background-radius: 6; -fx-cursor: hand;";
	private static final String STYLE_TEXTFIELD = 
			"-fx-background-color: " + CARD_BACKGROUND + "; -fx-text-fill: " + PRIMARY_TEXT + 
			"; -fx-border-color: " + BORDER_COLOR + "; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 6;";
	private static final String STYLE_TEXTFIELD_FOCUS = 
			"-fx-background-color: " + HOVER_BACKGROUND + "; -fx-text-fill: " + PRIMARY_TEXT + 
			"; -fx-border-color: " + ACCENT_COLOR + "; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 6;";

	// These are the widget attributes for the GUI
	
	// The GUI informs the user about the purpose of this page, provides three text inputs fields
	// for the user to specify a username for this account and two copies of the password to be
	// used (they must match), a button to request that the account be established, and a quit
	// but to abort the action and stop the application.
	private static Label label_ApplicationTitle = new Label("Foundation Application Startup Page");
	private static Label label_TitleLine1 = 
			new Label(" You are the first user.  You must be an administrator.");
	
	private static Label label_TitleLine2 = 
			new Label("Enter the Admin's Username, the Password twice, and then click on " + 
					"Setup Admin Account.");
	
	protected static Label label_PasswordsDoNotMatch = new Label();
	protected static TextField text_AdminUsername = new TextField();
	protected static PasswordField text_AdminPassword1 = new PasswordField();
	protected static PasswordField text_AdminPassword2 = new PasswordField();
	private static Button button_AdminSetup = new Button("Setup Admin Account");

	// This alert is used when the user's chosen username is not valid
	protected static Alert alertUsernameError = new Alert(AlertType.INFORMATION);
	
	// This alert is used should the user enter two passwords that do not match
	protected static Alert alertUsernamePasswordError = new Alert(AlertType.INFORMATION);

	// This button allow the user to abort creating the first admin account and terminate
	private static Button button_Quit = new Button("Quit");

	// These attributes are used to configure the page and populate it with this user's information
	protected static Stage theStage;	
	private static Pane theRootPane;
	private static Scene theFirstAdminScene = null;
	private static final int theRole = 1;		// Admin: 1; Contributor: 2; Curator: 3
	
	// Password feedback widgets
	protected static Label validPassword = new Label();
	protected static Label label_Requirements = 
    		new Label("A valid password must satisfy the following requirements:");
	protected static Label label_UpperCase = new Label();
	protected static Label label_LowerCase = new Label();
	protected static Label label_NumericDigit = new Label();
	protected static Label label_SpecialChar = new Label();
	protected static Label label_CorrectLength = new Label();
		
	
	/*-********************************************************************************************

	Constructor

	 */
	
	/**********
	 * <p> Method: public displayFirstAdmin(Stage ps) </p>
	 * 
	 * <p> Description: This method is called when the application first starts. It create an
	 * an instance of the View class.  
	 * 
	 * NOTE: As described below, this code does not implement MVC using the singleton pattern used
	 * by most of the pages as the code is written this way because we know with certainty that it
	 * will only be called once.  For this reason, we directly call the private class constructor.
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 */
	public static void displayFirstAdmin(Stage ps) {
		
		// Establish the references to the GUI.  There is no user yet.
		theStage = ps;			// Establish a reference to the JavaFX Stage
		
		// This page is only called once so there is no need to save the reference to it
		new ViewFirstAdmin();	// Create an instance of the class
		
		// Populate the dynamic aspects of the GUI with the data from the user and the current
		// state of the system.
		applicationMain.FoundationsMain.activeHomePage = theRole;	// 1: Admin; 2: Contributor; 3 Roles2

		// Set the title for the window, display the page, and wait for the Admin to do something
		theStage.setTitle("CSE 360 Foundation Code: First User Account Setup");	
		theStage.setScene(theFirstAdminScene);
		theStage.show();
	}

	/**********
	 * <p> Method: private ViewFirstAdmin() </p>
	 * 
	 * <p> Description: This constructor is called when the application first starts. It must 
	 * handle when no user has been established.  It is never called again, either during the first
	 * run of the program after reboot or during normal operations of the program.  (This page is
	 * only used when there is no database for the application or there is a database, but there
	 * no users in the database.
	 * 
	 * If there is no database or there is a database, but there are no users, it means that the
	 * person starting the system is an administrator, so a special GUI is provided to allow this
	 * Admin to create an account by setting a username and password.
	 * 
	 * If there is at least one user, this page is not called.  Since this is only used one when
	 * the system is being set up, this MVC code does not use a singleton protocol.  For this
	 * reason, do not use this as a typical MVC pattern.</p>
	 * 
	 * This is the View of the Model, View, Controller architectural pattern.  Due to how it is
	 * called, it does not follow the usual singleton implementation pattern as explained above.
	 * 
	 * The view sets up the window and all of the Graphical User Interface (GUI) widgets.  Once
	 * they are all set, the window is displayed to the user, the View returns to the starting main
	 * method, and that execution thread ends.  The JavaFX thread continues to "execute" waiting
	 * for the user to interact with the GUI.  Based on which widget is used, changes to the
	 * display are made and/or a Controller method is called to perform some action.
	 * 
	 */
	private ViewFirstAdmin() {

		// Create the Pane for the list of widgets and the Scene for the window
		theRootPane = new Pane();
		theRootPane.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");
		theFirstAdminScene = new Scene(theRootPane, width, height);

		// Label theScene with the name of the system startup screen
		setupLabelUI(label_ApplicationTitle, "Arial", 28, width, Pos.CENTER, 0, 10);
		label_ApplicationTitle.setTextFill(Color.web(PRIMARY_TEXT));

		// Label to display the welcome message for the first user
		setupLabelUI(label_TitleLine1, "Arial", 24, width, Pos.CENTER, 0, 70);
		label_TitleLine1.setTextFill(Color.web(PRIMARY_TEXT));

		// Label to display the welcome message for the first user
		setupLabelUI(label_TitleLine2, "Arial", 18, width, Pos.CENTER, 0, 130);
		label_TitleLine2.setTextFill(Color.web(SECONDARY_TEXT));

		// Establish the text input operand field for the Admin username
		setupTextUI(text_AdminUsername, "Arial", 18, 300, Pos.BASELINE_LEFT, 50, 160, 
				true);
		text_AdminUsername.setPromptText("Enter Admin Username");
		text_AdminUsername.textProperty().addListener((_, _, _) 
				-> {ControllerFirstAdmin.setAdminUsername(); });

		// Establish the text input operand field for the password
		setupTextUI(text_AdminPassword1, "Arial", 18, 300, Pos.BASELINE_LEFT, 50, 210, 
				true);
		text_AdminPassword1.setPromptText("Enter Admin Password");
		text_AdminPassword1.textProperty().addListener((_, _, _)
				-> {ControllerFirstAdmin.setAdminPassword1(); });
		
		// Visual layout configuration for password validation.
		setupLabelUI(label_Requirements, "Arial", 13, 400, Pos.BASELINE_LEFT, 50, 260);
		label_Requirements.setTextFill(Color.web(SECONDARY_TEXT));
		setupLabelUI(label_UpperCase, "Arial", 12, 350, Pos.BASELINE_LEFT, 65, 280);
		setupLabelUI(label_LowerCase, "Arial", 12, 350, Pos.BASELINE_LEFT, 65, 300);
		setupLabelUI(label_NumericDigit, "Arial", 12, 350, Pos.BASELINE_LEFT, 65, 320);
		setupLabelUI(label_SpecialChar, "Arial", 12, 350, Pos.BASELINE_LEFT, 65, 340);
		setupLabelUI(label_CorrectLength, "Arial", 12, 400, Pos.BASELINE_LEFT, 65, 360);
		setupLabelUI(validPassword, "Arial", 13, 350, Pos.BASELINE_LEFT, 50, 385);
		resetAssessments();

		// If the username is invalid, this alert will show up
		alertUsernameError.setTitle("Invalid Username");
		alertUsernameError.setHeaderText("The username does not meet the requirements.");


		// Establish the text input operand field for the password
		setupTextUI(text_AdminPassword2, "Arial", 18, 300, Pos.BASELINE_LEFT, 50, 415, 
				true);
		text_AdminPassword2.setPromptText("Enter Admin Password Again");
		text_AdminPassword2.textProperty().addListener((_, _, _) 
				-> {ControllerFirstAdmin.setAdminPassword2(); });
		text_AdminPassword2.focusedProperty().addListener((_, _, isNowFocused) 
				-> {ControllerFirstAdmin.handlePassword2FocusChange(isNowFocused);});

		// Label to display whether the two passwords match
		setupLabelUI(label_PasswordsDoNotMatch, "Arial", 13, 300, Pos.BASELINE_LEFT, 50, 450);
		
		// Set up the Log In button
		setupButtonUI(button_AdminSetup, "Dialog", 18, 200, Pos.CENTER, 475, 210);
		button_AdminSetup.setOnAction((_) -> {
			ControllerFirstAdmin.doSetupAdmin(theStage,1); });

		setupButtonUI(button_Quit, "Dialog", 18, 250, Pos.CENTER, 300, 520);
		button_Quit.setOnAction((_) -> {ControllerFirstAdmin.performQuit(); });

		// Place all of the just-initialized GUI elements into the pane
		theRootPane.getChildren().addAll(label_ApplicationTitle, label_TitleLine1,
				label_TitleLine2, text_AdminUsername, text_AdminPassword1, 
				label_Requirements, label_UpperCase, label_LowerCase, label_NumericDigit, 
				label_SpecialChar, label_CorrectLength, validPassword,
				text_AdminPassword2, button_AdminSetup, label_PasswordsDoNotMatch,
				button_Quit);
	}
	
	
	/*-********************************************************************************************

	Helper methods to reduce code length

	 */
	
	/*******
	 * <p> Title: resetAssessments - Resets widgets to their default state</p>
	 * 
	 * Added by Alexander Robert Murray - 9/14/2026
	 */
	public static void resetAssessments() {
		label_UpperCase.setText("At least one upper case letter - Not yet satisfied");
		label_UpperCase.setTextFill(Color.RED);
			
		label_LowerCase.setText("At least one lower case letter - Not yet satisfied");
		label_LowerCase.setTextFill(Color.RED);
			
		label_NumericDigit.setText("At least one numeric digit - Not yet satisfied");
		label_NumericDigit.setTextFill(Color.RED);
			
		label_SpecialChar.setText("At least one special character - Not yet satisfied");
		label_SpecialChar.setTextFill(Color.RED);
			
		label_CorrectLength.setText("Between 8 and 58 characters - Not yet satisfied");
		label_CorrectLength.setTextFill(Color.RED);
	}
	
	
	/**********
	 * Private local method to initialize the standard fields for a label
	 * 
	 * @param l		The Label object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Label
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private void setupLabelUI(Label l, String ff, double f, double w, Pos p, double x, double y){
		l.setFont(Font.font(ff, f));
		l.setMinWidth(w);
		l.setAlignment(p);
		l.setLayoutX(x);
		l.setLayoutY(y);		
	}


	/**********
	 * Private local method to initialize the standard fields for a button
	 * 
	 * @param b		The Button object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 */
	private void setupButtonUI(Button b, String ff, double f, double w, Pos p, double x, double y){
		b.setFont(Font.font(ff, f));
		b.setMinWidth(w);
		b.setAlignment(p);
		b.setLayoutX(x);
		b.setLayoutY(y);
		b.setStyle(STYLE_BUTTON);
		b.setOnMouseEntered(_ -> b.setStyle(STYLE_BUTTON_HOVER));
		b.setOnMouseExited(_ -> b.setStyle(STYLE_BUTTON));
	}

	
	/**********
	 * Private local method to initialize the standard fields for a text field
	 * 
	 * @param t		The TextField object to be initialized
	 * @param ff	The font to be used
	 * @param f		The size of the font to be used
	 * @param w		The width of the Button
	 * @param p		The alignment (e.g. left, centered, or right)
	 * @param x		The location from the left edge (x axis)
	 * @param y		The location from the top (y axis)
	 * @param e		The flag (Boolean) that specifies if this field is editable
	 */
	private void setupTextUI(TextField t, String ff, double f, double w, Pos p, double x, double y, 
			boolean e){
		t.setFont(Font.font(ff, f));
		t.setMinWidth(w);
		t.setMaxWidth(w);
		t.setAlignment(p);
		t.setLayoutX(x);
		t.setLayoutY(y);		
		t.setEditable(e);
		t.setStyle(STYLE_TEXTFIELD);
		t.focusedProperty().addListener((_, _, isNowFocused) -> {
			t.setStyle(isNowFocused ? STYLE_TEXTFIELD_FOCUS : STYLE_TEXTFIELD);
		});
	}	
}
