package guiTools;

import entityClasses.User;
import javafx.scene.Scene;
import javafx.stage.Stage;


/*******
 * <p> Title: GUISingleRoleDispatch Class. </p>
 *
 * <p> Description: The class dispatches the execution to the appropriate role's home
 * page when the user has only one role.  This is not actually a GUI page... it just dispatches
 * to an actual GUI page for the specified role.
 *
 * WHen a user has more than one role, a different
 * class, GUIMultipleRoleHomePage, asks the user which of their roles do they want to use,
 * and then it dispatches the user to that role's home page.</p>
 * 
 * <p> Copyright: Lynn Robert Carter © 2025 </p>
 * 
 * @author Lynn Robert Carter
 * 
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.00		2025-04-20 Initial version
 *
 * @version 2.00		2026-10-22 Updated home page dispatch for Contributor and Curator in TP2
 *
 * @version 3.00		2026-11-25 Added Viewer home page dispatch for TP3
 *  
 */

public class GUISingleRoleDispatch {
	
	/**********************************************************************************************

	Attributes
	
	**********************************************************************************************/
	
	// These are the application values required by the user interface

	
	public Scene theViewStudentHomeScene;


	
	/**********************************************************************************************

	Constructors
	
	**********************************************************************************************/

	
	/**********
	 * <p> Method: GUISingleRoleDispatch() </p>
	 * 
	 * <p> Description: This method initializes all the elements of the graphical user interface. 
	 * This method determines the location, size, font, color, and change and event handlers for 
	 * each GUI object. </p>
	 * 
	 */
	public GUISingleRoleDispatch() {
	}

	
	/**********
	 * <p> Method: doSingleRoleDispatch(Stage ps, User user) </p>
	 * 
	 * <p> Description: This method is called after a GUI page has already been established and
	 * it is being display with potentially new contents for the various GUI elements. </p>
	 * 
	 * @param ps specifies the JavaFX Stage to be used for this GUI and it's methods
	 * 
	 * @param user specifies the User for this GUI and it's methods
	 * 
	 */
	public static void doSingleRoleDispatch(Stage ps, User user) {
		System.out.println("************** Just entered single role dispatch page");

		if (user.getAdminRole()) {
			guiAdminHome.ViewAdminHome.displayAdminHome(ps, user);
		} else if (user.getNewContributor()) {
			guiContributor.ViewContributorHome.displayContributorHome(ps, user);
		} else if (user.getNewCurator()) {
			guiCurator.ViewCuratorHome.displayCuratorHome(ps, user);
		} else if (user.getNewViewer()) {
			// Opens the home page for a Viewer account
			guiViewer.ViewViewerHome.displayViewerHome(ps, user);
		} else {
			// Invalid role
			System.out.println("*** ERROR *** GUISingleRoleDispatch was asked to dispatch to " +
			"a role that is not supported!");
		}
	}
}
