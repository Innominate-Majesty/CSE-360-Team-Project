package guiUserUpdate;

import entityClasses.User;
import javafx.stage.Stage;

/*********************************************************************************************

The Controller for ViewUserUpdate 

**********************************************************************************************/

/**********
 * <p> Title: ControllerUserUpdate Class</p>
 * 
 * <p> Description: This static class supports the actions initiated by the ViewUserUpdate
 * class. In this case, there is just one method, no constructors, and no attributes.</p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0		2026-10-22 Updated return routing for Contributor and Curator in TP2
 * @version 2.0		2026-11-25 Added Viewer home page return routing for TP3
 *
 */

public class ControllerUserUpdate {

	/**
     * Constructs a new {@code ControllerUserUpdate} instance.
     */
	public ControllerUserUpdate() {
		//Default constructor
	}
	
	/*-********************************************************************************************

	The User Interface Actions for this page
	
	**********************************************************************************************/

	
	/**********
	 * <p> Method: public goToUserHomePage(Stage theStage, User theUser) </p>
	 * 
	 * <p> Description: This method is called when the user has clicked on the button to
	 * proceed to the user's home page.
	 * 
	 * @param theStage specifies the JavaFX Stage for next next GUI page and it's methods
	 * 
	 * @param theUser specifies the user so we go to the right page and so the right information
	 */
	protected static void goToUserHomePage(Stage theStage, User theUser) {
		
		// Get the roles the user selected during login
		int theRole = applicationMain.FoundationsMain.activeHomePage;

		// Use that role to proceed to that role's home page
		switch (theRole) {
		case 1:
			guiAdminHome.ViewAdminHome.displayAdminHome(theStage, theUser);
			break;
		case 2:
			guiContributor.ViewContributorHome.displayContributorHome(theStage, theUser);
			break;
		case 3:
			guiCurator.ViewCuratorHome.displayCuratorHome(theStage, theUser);
			break;
		// Returns Viewer users to the Viewer home page
		case 4:
			guiViewer.ViewViewerHome.displayViewerHome(theStage, theUser);
			break;
		default:
			System.out.println("*** ERROR *** UserUpdate goToUserHome has an invalid role: " + 
					theRole);
			System.exit(0);
		}
 	}
}
