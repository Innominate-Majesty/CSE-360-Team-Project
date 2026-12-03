package entityClasses;

/**
 * Represents a user entity in the system.
 *
 * <p>Contains user details such as userName, password, name fields,
 * email address, and assigned roles.</p>
 * 
 * <p>Copyright: Lynn Robert Carter © 2025</p>
 * 
 * @author Lynn Robert Carter
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-10-22 Updated role names to Contributor and Curator for TP2
 * @version 2.0 2026-11-25 Added Viewer role support for TP3
 */

public class User {
	
	/*
	 * These are the private attributes for this entity object
	 */
    private String userName;
    private String password;
    private String firstName;
    private String middleName;
    private String lastName;
    private String preferredFirstName;
    private String emailAddress;
    private boolean adminRole;
    private boolean contributor;
    private boolean curator;
    private boolean viewer;
    
    /**
     * Default constructor for the User class.
     */
    public User() {
    	
    }

    /**
     * Initializes a new User object with full profile details and role flags.
     * 
     * @param userName specifies the account username
     * @param password specifies the account password
     * @param fn specifies the user's first name
     * @param mn specifies the user's middle name
     * @param ln specifies the user's last name
     * @param pfn specifies the user's preferred first name
     * @param ea specifies the user's email address
     * @param r1 specifies the Admin role flag
     * @param r2 specifies the Contributor flag
     * @param r3 specifies the Curator flag
     */
    public User(String userName, String password, String fn, String mn, String ln, String pfn, 
    		String ea, boolean r1, boolean r2, boolean r3) {
		this(userName, password, fn, mn, ln, pfn, ea, r1, r2, r3, false);
    }

    /******
     *
     * <p> Constructor: User() </p>
     *
     * <p> Description: Initializes a new User object with complete profile details
     * and the Admin, Contributor, Curator, and Viewer role flags. </p>
     *
     * @param userName specifies the account username
     * @param password specifies the account password
     * @param fn specifies the user's first name
     * @param mn specifies the user's middle name
     * @param ln specifies the user's last name
     * @param pfn specifies the user's preferred first name
     * @param ea specifies the user's email address
     * @param r1 specifies the Admin role flag
     * @param r2 specifies the Contributor role flag
     * @param r3 specifies the Curator role flag
     * @param r4 specifies the Viewer role flag
     *
     */
    public User(String userName, String password, String fn, String mn, String ln, String pfn,
            String ea, boolean r1, boolean r2, boolean r3, boolean r4) {
        this.userName = userName;
        this.password = password;
        this.firstName = fn;
        this.middleName = mn;
        this.lastName = ln;
        this.preferredFirstName = pfn;
        this.emailAddress = ea;
        this.adminRole = r1;
        this.contributor = r2;
        this.curator = r3;
        this.viewer = r4;
    }

    /**
     * Sets the Admin role status.
     * 
     * @param role {@code true} if this user plays the Admin role, else {@code false}
     */
    public void setAdminRole(boolean role) {
    	this.adminRole = role;
    }

    /**
     * Sets the Contributor status.
     * 
     * @param role {@code true} if this user plays Contributor, else {@code false}
     */
    public void setContributorUser(boolean role) {
    	this.contributor = role;
    }

    /**
     * Sets the Curator status.
     * 
     * @param role {@code true} if this user plays Curator, else {@code false}
     */
    public void setCuratorUser(boolean role) {
    	this.curator = role;
    }

    /******
     *
     * <p> Method: setViewerUser() </p>
     *
     * <p> Description: Sets whether this account has access to the Viewer role. </p>
     *
     * @param role true when the account should have the Viewer role
     *
     */
    public void setViewerUser(boolean role) {
		this.viewer = role;
    }

    /**
     * Gets the username.
     * 
     * @return the username string
     */
    public String getUserName() { return userName; }

    /**
     * Gets the password.
     * 
     * @return the password string
     */
    public String getPassword() { return password; }

    /**
     * Gets the first name.
     * 
     * @return the first name string
     */
    public String getFirstName() { return firstName; }

    /**
     * Gets the middle name.
     * 
     * @return the middle name string
     */
    public String getMiddleName() { return middleName; }

    /**
     * Gets the last name.
     * 
     * @return the last name string
     */
    public String getLastName() { return lastName; }

    /**
     * Gets the preferred first name.
     * 
     * @return the preferred first name string
     */
    public String getPreferredFirstName() { return preferredFirstName; }

    /**
     * Gets the email address.
     * 
     * @return the email address string
     */
    public String getEmailAddress() { return emailAddress; }

    /**
     * Sets the username.
     * 
     * @param s the username to assign
     */
    public void setUserName(String s) { userName = s; }

    /**
     * Sets the password.
     * 
     * @param s the password to assign
     */
    public void setPassword(String s) { password = s; }

    /**
     * Sets the first name.
     * 
     * @param s the first name to assign
     */
    public void setFirstName(String s) { firstName = s; }

    /**
     * Sets the middle name.
     * 
     * @param s the middle name to assign
     */
    public void setMiddleName(String s) { middleName = s; }

    /**
     * Sets the last name.
     * 
     * @param s the last name to assign
     */
    public void setLastName(String s) { lastName = s; }

    /**
     * Sets the preferred first name.
     * 
     * @param s the preferred first name to assign
     */
    public void setPreferredFirstName(String s) { preferredFirstName = s; }

    /**
     * Sets the email address.
     * 
     * @param s the email address to assign
     */
    public void setEmailAddress(String s) { emailAddress = s; }

    /**
     * Gets the current value of the Admin role attribute.
     * 
     * @return {@code true} if the user has the Admin role, else {@code false}
     */
    public boolean getAdminRole() { return adminRole; }

    /**
     * Gets the current value of the Contributor attribute.
     * 
     * @return {@code true} if the user has Contributor, else {@code false}
     */
	public boolean getNewContributor() { return contributor; }

    /**
     * Gets the current value of the Curator attribute.
     * 
     * @return {@code true} if the user has Curator, else {@code false}
     */
    public boolean getNewCurator() { return curator; }

    /******
     *
     * <p> Method: getNewViewer() </p>
     *
     * <p> Description: Gets the current value of the Viewer role attribute. </p>
     *
     * @return true when the user has the Viewer role; otherwise, false
     *
     */
    public boolean getNewViewer() { return viewer; }

    /**
     * Calculates the total number of roles this user holds.
     * 
     * @return the count of active roles (0 - 4)
     */
    public int getNumRoles() {
    	int numRoles = 0;
    	if (adminRole) numRoles++;
    	if (contributor) numRoles++;
    	if (curator) numRoles++;
		if (viewer) numRoles++;
    	return numRoles;
    }
}
