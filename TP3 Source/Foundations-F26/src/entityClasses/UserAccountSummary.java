package entityClasses;

/*******
 * 
 * <p> Title: UserAccountSummary Class. </p>
 *
 * <p> Description: Constructs a password free summary containing the user account information that an admin is allowed to view </p>
 * 
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-09-19 Initial TP1 version for displaying user information without passwords
 * @version 2.0 2026-10-22 Updated role names to Contributor and Curator for TP2
 * @version 3.0 2026-11-25 Added Viewer role information for TP3
 *
 */

public class UserAccountSummary{

    // Stores the username that uniquely identifies the user account
    private String userName;

    // Stores the user's first name
    private String firstName;

    // Stores the user's middle name
    private String middleName;

    // Stores the user's last name
    private String lastName;

    // Stores the user's preferred first name
    private String preferredFirstName;

    // Stores the user's email address
    private String emailAddress;

    // Stores whether the user account has the Admin role
    private boolean adminRole;

    // Stores whether the user account has the existing Contributor assignment
    private boolean contributor;

    // Stores whether the user account has the existing Curator assignment
    private boolean curator;

    // Stores whether the user account has the Viewer role
    private boolean viewer;

    /******
     * 
     * <p> Method: UserAccountSummary </p>
     * 
     * <p> Description: Constructs a password free user account summary
     * 
     * @param userName specifies the account username
     * @param firstName specifies the user's first name
     * @param middleName specifies the user's middle name
     * @param lastName specifies the user's last name
     * @param preferredFirstName specifies the user's preferred first name
     * @param emailAddress specifies the user's email address
     * @param adminRole specifies whether the account has the Admin role
     * @param contributor specifies whether the account has the existing Contributor assignment
     * @param curator specifies whether the account has the existing Curator assignment
     * 
     */

    public UserAccountSummary(String userName, String firstName, String middleName, String lastName, String preferredFirstName, String emailAddress, boolean adminRole, boolean contributor, boolean curator){

        // Stores the provided username
        this.userName = userName;

        // Stores the provided first name
        this.firstName = firstName;

        // Stores the provided middle name
        this.middleName = middleName;

        // Stores the provided last name
        this.lastName = lastName;

        // Stores the provided preferred first name
        this.preferredFirstName = preferredFirstName;

        // Stores the provided email address
        this.emailAddress = emailAddress;

        // Stores whether the account has the Admin role
        this.adminRole = adminRole;

        // Stores whether the account has Contributor
        this.contributor = contributor;

        // Stores whether the account has Curator
        this.curator = curator;

    }

    /******
     *
     * <p> Constructor: UserAccountSummary() </p>
     *
     * <p> Description: Constructs a password-free account summary containing
     * the profile fields and all four role assignments an admin may view. </p>
     *
     * @param userName specifies the account username
     * @param firstName specifies the user's first name
     * @param middleName specifies the user's middle name
     * @param lastName specifies the user's last name
     * @param preferredFirstName specifies the user's preferred first name
     * @param emailAddress specifies the user's email address
     * @param adminRole specifies whether the account has the Admin role
     * @param contributor specifies whether the account has the Contributor role
     * @param curator specifies whether the account has the Curator role
     * @param viewer specifies whether the account has the Viewer role
     *
     */
    public UserAccountSummary(
            String userName,
            String firstName,
            String middleName,
            String lastName,
            String preferredFirstName,
            String emailAddress,
            boolean adminRole,
            boolean contributor,
            boolean curator,
            boolean viewer) {

        // Uses the existing constructor for the shared profile and role fields
        this(
                userName,
                firstName,
                middleName,
                lastName,
                preferredFirstName,
                emailAddress,
                adminRole,
                contributor,
                curator);

        // Stores whether the account has Viewer
        this.viewer = viewer;
    }

    /******
     * 
     * <p> Method: getUserName() </p>
     * 
     * <p> Description: Returns the username stored in this account summary </p>
     * 
     * @return the account username
     * 
     */

    public String getUserName() {

        // Returns the stored username
        return userName;

    }

    /******
     * 
     * <p> Method: getFirstName() </p>
     * 
     * <p> Description: Returns the first name stored in this account summary </p>
     * 
     * @return the user's first name
     * 
     */

    public String getFirstName() {

        // Returns the stored first name
        return firstName;

    }

    /******
     * 
     * <p> Method: getMiddleName() </p>
     * 
     * <p> Description: Returns the middle name stored in this account summary </p>
     * 
     * @return the user's middle name
     * 
     */

    public String getMiddleName() {

        // Returns the stored middle name
        return middleName;

    }

    /******
     * 
     * <p> Method: getLastName() </p>
     * 
     * <p> Description: Returns the last name stored in this account summary </p>
     * 
     * @return the user's last name
     * 
     */

    public String getLastName() {

        // Returns the stored last name
        return lastName;

    }

    /******
     * 
     * <p> Method: getPreferredFirstName() </p>
     * 
     * <p> Description: Returns the preferred first name stored in this account summary </p>
     * 
     * @return the user's preferred first name
     * 
     */

    public String getPreferredFirstName() {

        // Returns the stored preferred first name
        return preferredFirstName;

    }

    /******
     * 
     * <p> Method: getEmailAddress() </p>
     * 
     * <p> Description: Returns the email address stored in this account summary </p>
     * 
     * @return the user's email address
     * 
     */

    public String getEmailAddress() {

        // Returns the stored email address
        return emailAddress;

    }

    /******
     * 
     * <p> Method: getAdminRole() </p>
     * 
     * <p> Description: Returns whether this account has the Admin role</p>
     * 
     * @return true when the account has the Admin role...otherwise, false
     * 
     */

    public boolean getAdminRole() {

        // Returns the stored Admin role value
        return adminRole;
        
    }

    /******
     * 
     * <p> Method: getContributor() </p>
     * 
     * <p> Description: Returns whether this account has the existing Contributor assignment </p>
     * 
     * @return true when the account has Contributor...otherwise, false
     * 
     */

    public boolean getContributor() {

        // Returns the stored Contributor value
        return contributor;
        
    }

    /******
     * 
     * <p> Method: getCurator() </p>
     * 
     * <p> Description: Returns whether this account has the existing Curator assignment </p>
     * 
     * @return true when the account has Curator...otherwise, false
     * 
     */

    public boolean getCurator() {

        // Returns the stored Curator value
        return curator;
        
    }

    /******
     *
     * <p> Method: getViewer() </p>
     *
     * <p> Description: Returns whether this account has the Viewer role. </p>
     *
     * @return true when the account has Viewer; otherwise, false
     *
     */
    public boolean getViewer() {

        // Returns the stored Viewer value
        return viewer;
    }

    /*******
     * 
     * <p> Method: getDisplayName() </p>
     *
     * <p> Description: Formats the user's name for display on an account card.
     * The preferred format is "Last name, First name". Missing names are handled
     * without displaying extra punctuation or null values. </p>
     *
     * @return the formatted account card name
     * 
     */

    public String getDisplayName() {

        // Converts a null first name into an empty string and removes extra spaces
        String safeFirstName = firstName == null ? "" : firstName.trim();

        // Converts a null last name into an empty string and removes extra spaces
        String safeLastName = lastName == null ? "" : lastName.trim();

        // Returns "Last name, First name" when both names are available
        if (!safeLastName.isEmpty() && !safeFirstName.isEmpty()) {

            // Combines the last and first names in the required format
            return safeLastName + ", " + safeFirstName;
        }

        // Returns only the last name when the first name is missing
        if (!safeLastName.isEmpty()) {

            // Returns the available last name
            return safeLastName;
        }

        // Returns only the first name when the last name is missing
        if (!safeFirstName.isEmpty()) {

            // Returns the available first name
            return safeFirstName;
        }

        // Converts a null username into an empty string and removes extra spaces
        String safeUserName = userName == null ? "" : userName.trim();

        // Returns the username when both the first and last names are missing
        if (!safeUserName.isEmpty()) {

            // Returns the available username
            return safeUserName;
        }

        // Returns a readable fallback if the account has no usable name or username
        return "Unknown User";
    }

    /*******
     * 
     * <p> Method: getDisplayRoles() </p>
     *
     * <p> Description: Converts the stored role values into readable role names. </p>
     *
     * @return the account's formatted role names
     */
    public String getDisplayRoles() {

        // Creates the readable list of assigned roles
        StringBuilder displayedRoles = new StringBuilder();

        // Checks whether the account has the Admin role
        if (adminRole) {

            // Adds the Admin role to the readable list
            displayedRoles.append("Admin");
        }

        // Checks whether the account has Contributor
        if (contributor) {

            // Adds a separator when another role is already displayed
            if (displayedRoles.length() > 0) displayedRoles.append(", ");

            // Adds Contributor to the readable list
            displayedRoles.append("Contributor");
        }

        // Checks whether the account has Curator
        if (curator) {

            // Adds a separator when another role is already displayed
            if (displayedRoles.length() > 0) displayedRoles.append(", ");

            // Adds Curator to the readable list
            displayedRoles.append("Curator");
        }

        // Checks whether the account has Viewer
        if (viewer) {

            // Adds a separator when another role is already displayed
            if (displayedRoles.length() > 0) displayedRoles.append(", ");

            // Adds Viewer to the readable list
            displayedRoles.append("Viewer");
        }

        // Checks whether the account has no assigned roles
        if (displayedRoles.length() == 0) {

            // Returns a readable value when no role is assigned
            return "No assigned role";
        }

        // Returns every assigned role using its current readable name
        return displayedRoles.toString();
    }

}
