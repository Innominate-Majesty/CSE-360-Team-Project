package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import entityClasses.User;
import entityClasses.UserAccountSummary;

/**
 * An in-memory database built on H2. Detailed documentation of H2 can
 * be found at <a href="https://www.h2database.com/html/main.html">h2database.com</a>.
 * This class leverages H2 and provides numerous special supporting methods.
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
 * @version 2.00        2025-04-29 Updated and expanded from the version produced by Pravalika 
 *                             Mukkiri and Ishwarya Hidkimath Basavaraj
 * @version 2.01        2025-12-17 Minor updates for Spring 2026
 *
 * @version 3.00        2026-09-12 Added deleteUser() method for TP1
 * @version 3.10        2026-09-16 Added updatePassword() method for TP1
 * @version 3.20        2026-09-18 Added role-count support for protected Admin role removal in TP1
 * @version 3.30        2026-09-19 Updated deleteUser() to report whether deletion succeeded in TP1
 * @version 3.40        2026-09-19 Added getAllUserAccountSummaries() for TP1
 * @version 3.50        2026-09-20 Preserved H2 data between application launches for TP1
 * @version 3.60        2026-09-20 Added one-time-password database support for TP1
 *
 * @version 4.00        2026-10-12 Added Lessons Learned CRUD and search operations for TP2
 * @version 4.10        2026-10-22 Updated role references to Contributor and Curator for TP2
 * @version 4.20        2026-10-22 Added Experience persistence operations for TP2
 * @version 4.30        2026-10-22 Added lesson query validation for TP2
 * @version 4.40        2026-10-23 Updated data operations for the refactored TP2 MVC packages
 *
 * @version 5.00        2026-11-12 Changed TP3 to use its own H2 database
 * @version 5.10        2026-11-19 Added lesson publication support for TP3
 * @version 5.20        2026-11-25 Added Viewer role persistence and authentication for TP3
 * @version 5.30        2026-11-26 Updated Experience persistence for the revised TP3 entity
 * @version 5.40        2026-11-29 Added Curator control of time and effort visibility for TP3
 */

public class Database {

	// JDBC driver name and database URL 
	static final String JDBC_DRIVER = "org.h2.Driver";   
	static final String DB_URL = "jdbc:h2:~/FoundationDatabaseTP3";

	// Database credentials 
	static final String USER = "sa"; 
	static final String PASS = ""; 

	// Shared variables used within this class
	private Connection connection = null;		// Singleton to access the database 
	private Statement statement = null;			// The H2 Statement is used to construct queries
	
	// These are the easily accessible attributes of the currently logged-in user
	// This is only useful for single user applications
	private String currentUsername;
	private String currentPassword;
	private String currentFirstName;
	private String currentMiddleName;
	private String currentLastName;
	private String currentPreferredFirstName;
	private String currentEmailAddress;
	private boolean currentAdminRole;
	private boolean currentNewContributor;
	private boolean currentNewCurator;
	private boolean currentNewViewer;
	private String tempPassword;

	/**
	 * Default constructor used to establish this database object.
	 */
	public Database() {
		
	}
	
	/**
	 * Establishes the in-memory instance of the H2 database from secondary storage.
	 *
	 * @throws SQLException when the DriverManager is unable to establish a connection
	 */
	public void connectToDatabase() throws SQLException {
		try {
			Class.forName(JDBC_DRIVER); // Load the JDBC driver
			connection = DriverManager.getConnection(DB_URL, USER, PASS);
			statement = connection.createStatement(); 
			
			System.out.println(">>> USING THIS DATABASE.JAVA <<<");

			// You can use this command to clear the database and restart from fresh.
			// statement.execute("DROP ALL OBJECTS");

			createTables();  // Create the necessary tables if they don't exist
		} catch (ClassNotFoundException e) {
			System.err.println("JDBC Driver not found: " + e.getMessage());
		}
	}

	/**
	 * Creates new instances of the database tables used by this class.
	 * 
	 * @throws SQLException if a database access error occurs during table creation
	 */
	private void createTables() throws SQLException {
		// Create the user database
		String userTable = "CREATE TABLE IF NOT EXISTS userDB ("
				+ "id INT AUTO_INCREMENT PRIMARY KEY, "
				+ "userName VARCHAR(255) UNIQUE, "
				+ "password VARCHAR(255), "
				+ "firstName VARCHAR(255), "
				+ "middleName VARCHAR(255), "
				+ "lastName VARCHAR (255), "
				+ "preferredFirstName VARCHAR(255), "
				+ "emailAddress VARCHAR(255), "
				+ "adminRole BOOL DEFAULT FALSE, "
				+ "newContributor BOOL DEFAULT FALSE, "
				+ "newCurator BOOL DEFAULT FALSE, "
				+ "newViewer BOOL DEFAULT FALSE, "
				+ "tempPassword VARCHAR(255))";
		statement.execute(userTable);

		// Updates an existing TP2 database to use the Contributor column name
		migrateContributorColumn();

		// Updates an existing TP2 database to use the Curator column name
		migrateCuratorColumn();

		// Adds Viewer support to databases created before TP3
		ensureViewerColumn();
		
		// Create the invitation codes table
	    String invitationCodesTable = "CREATE TABLE IF NOT EXISTS InvitationCodes ("
	            + "code VARCHAR(10) PRIMARY KEY, "
	    		+ "emailAddress VARCHAR(255), "
	            + "role VARCHAR(32))";
	    statement.execute(invitationCodesTable);

	    // Allows existing invitation tables to store the longer named roles
	    statement.execute("ALTER TABLE InvitationCodes ALTER COLUMN role VARCHAR(32)");
	}

	/******
	 *
	 * <p> Method: migrateContributorColumn() </p>
	 *
	 * <p> Description: Renames the legacy contributor-role column in an existing
	 * database while preserving every stored role assignment. </p>
	 *
	 * @throws SQLException if the database metadata or schema cannot be updated
	 *
	 */
	private void migrateContributorColumn() throws SQLException {
		String legacyColumn = "NEW" + "ROLE" + "1";
		boolean legacyExists = columnExists("USERDB", legacyColumn);
		boolean contributorExists = columnExists("USERDB", "NEWCONTRIBUTOR");

		if (legacyExists && !contributorExists) {
			statement.execute("ALTER TABLE userDB RENAME COLUMN "
					+ legacyColumn + " TO newContributor");
		} else if (legacyExists) {
			statement.executeUpdate("UPDATE userDB SET newContributor = TRUE WHERE "
					+ legacyColumn + " = TRUE");
			statement.execute("ALTER TABLE userDB DROP COLUMN " + legacyColumn);
		}
	}

	/******
	 *
	 * <p> Method: migrateCuratorColumn() </p>
	 *
	 * <p> Description: Renames the legacy curator-role column in an existing
	 * database while preserving every stored role assignment. </p>
	 *
	 * @throws SQLException if the database metadata or schema cannot be updated
	 *
	 */
	private void migrateCuratorColumn() throws SQLException {
		String legacyColumn = "NEW" + "ROLE" + "2";
		boolean legacyExists = columnExists("USERDB", legacyColumn);
		boolean curatorExists = columnExists("USERDB", "NEWCURATOR");

		if (legacyExists && !curatorExists) {
			statement.execute("ALTER TABLE userDB RENAME COLUMN "
					+ legacyColumn + " TO newCurator");
		} else if (legacyExists) {
			statement.executeUpdate("UPDATE userDB SET newCurator = TRUE WHERE "
					+ legacyColumn + " = TRUE");
			statement.execute("ALTER TABLE userDB DROP COLUMN " + legacyColumn);
		}
	}

	/******
	 *
	 * <p> Method: ensureViewerColumn() </p>
	 *
	 * <p> Description: Adds the Viewer role column when an existing TP3 database
	 * was created before Viewer support was available. Existing accounts keep the
	 * default value of false until the role is assigned. </p>
	 *
	 * @throws SQLException if the user table schema cannot be updated
	 *
	 */
	private void ensureViewerColumn() throws SQLException {

		// Adds the Viewer flag without changing existing account information
		statement.execute(
				"ALTER TABLE userDB ADD COLUMN IF NOT EXISTS "
				+ "newViewer BOOL DEFAULT FALSE");
	}

	/******
	 *
	 * <p> Method: columnExists() </p>
	 *
	 * <p> Description: Checks the connected database metadata for a table column. </p>
	 *
	 * @param tableName table containing the requested column
	 * @param columnName column whose existence is being checked
	 * @return true when the specified column exists
	 * @throws SQLException if the database metadata cannot be read
	 *
	 */
	private boolean columnExists(String tableName, String columnName) throws SQLException {
		try (ResultSet columns = connection.getMetaData().getColumns(
				null, null, tableName, columnName)) {
			return columns.next();
		}
	}

	/**
	 * Checks whether the user database contains any records.
	 * 
	 * @return {@code true} if the database is empty, else {@code false}
	 */
	public boolean isDatabaseEmpty() {
	    String query = "SELECT COUNT(*) AS count FROM userDB";

	    try {
	        ResultSet resultSet = statement.executeQuery(query);

	        if (resultSet.next()) {
	            int count = resultSet.getInt("count");
	            System.out.println(">>> USER COUNT = " + count);
	            return count == 0;
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	        return false;
	    }

	    return true;
	}
	
	/**
	 * Returns the number of users currently in the user database.
	 * 
	 * @return the number of user records in the database
	 */
	public int getNumberOfUsers() {
		String query = "SELECT COUNT(*) AS count FROM userDB";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count");
			}
		} catch (SQLException e) {
	        return 0;
	    }
		return 0;
	}
	
	/**
	 * Returns the number of users with a specified role currently in the user database.
	 *
	 * @param role specifies the role whose users are to be counted
	 * @return the count of the specified role in the database
	 */
	public int getRoleCount(String role) {
		String columnName = "";
		
		// Set string columnName to the corresponding column name
		if (role.equals("Admin")) {
			columnName = "adminRole";
		}
		else if (role.equals("Contributor")) {
			columnName = "newContributor";
		}
		else if (role.equals("Curator")) {
			columnName = "newCurator";
		}
		else if (role.equals("Viewer")) {
			columnName = "newViewer";
		}
		else {
			return 0;
		}
		
		String query = "SELECT COUNT(*) AS count FROM userDB WHERE " + columnName + " = TRUE";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count");
			}
		} catch (SQLException e) {
	        return 0;
	    }
		return 0;
	}	

	/**
	 * Creates a new row in the database using the provided user parameter.
	 * 
	 * @param user specifies a user object to be added to the database
	 * @throws SQLException when there is an issue creating or executing the SQL command
	 */
	public void register(User user) throws SQLException {
		String insertUser = "INSERT INTO userDB (userName, password, firstName, middleName, "
				+ "lastName, preferredFirstName, emailAddress, adminRole, newContributor, "
				+ "newCurator, newViewer) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
			currentUsername = user.getUserName();
			pstmt.setString(1, currentUsername);
			
			currentPassword = user.getPassword();
			pstmt.setString(2, currentPassword);
			
			currentFirstName = user.getFirstName();
			pstmt.setString(3, currentFirstName);
			
			currentMiddleName = user.getMiddleName();			
			pstmt.setString(4, currentMiddleName);
			
			currentLastName = user.getLastName();
			pstmt.setString(5, currentLastName);
			
			currentPreferredFirstName = user.getPreferredFirstName();
			pstmt.setString(6, currentPreferredFirstName);
			
			currentEmailAddress = user.getEmailAddress();
			pstmt.setString(7, currentEmailAddress);
			
			currentAdminRole = user.getAdminRole();
			pstmt.setBoolean(8, currentAdminRole);
			
			currentNewContributor = user.getNewContributor();
			pstmt.setBoolean(9, currentNewContributor);
			
			currentNewCurator = user.getNewCurator();
			pstmt.setBoolean(10, currentNewCurator);

			currentNewViewer = user.getNewViewer();
			pstmt.setBoolean(11, currentNewViewer);
			
			pstmt.executeUpdate();
		}
	}
	
	/**
	 * Generates a list of strings, one for each user in the database,
	 * starting with {@code "<Select a User>"} at the start of the list.
	 *  
	 * @return a list of userNames found in the database, or {@code null} on failure
	 */
	public List<String> getUserList() {
		List<String> userList = new ArrayList<String>();
		userList.add("<Select a User>");
		String query = "SELECT userName FROM userDB";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				userList.add(rs.getString("userName"));
			}
		} catch (SQLException e) {
	        return null;
	    }
		return userList;
	}

	/**
	 * Retrieves the account information that an admin is allowed to view.
	 * Passwords and database ID are not retrieved.
	 * 
	 * @return a list containing a summary of every user account without revealing passwords
	 * @throws SQLException when the account information cannot be retrieved
	 */
	public List<UserAccountSummary> getAllUserAccountSummaries() throws SQLException {
		List<UserAccountSummary> accountSummaries = new ArrayList<UserAccountSummary>();

		String query = "SELECT userName, firstName, middleName, lastName, " 
				+ "preferredFirstName, emailAddress, adminRole, newContributor, "
				+ "newCurator, newViewer "
				+ "FROM userDB " 
				+ "ORDER BY lastName, firstName, userName";

		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			try (ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					UserAccountSummary accountSummary = new UserAccountSummary(
							rs.getString("userName"), 
							rs.getString("firstName"), 
							rs.getString("middleName"), 
							rs.getString("lastName"), 
							rs.getString("preferredFirstName"), 
							rs.getString("emailAddress"), 
							rs.getBoolean("adminRole"), 
							rs.getBoolean("newContributor"), 
							rs.getBoolean("newCurator"),
							rs.getBoolean("newViewer"));
					accountSummaries.add(accountSummary);
				}
			}
		}
		return accountSummaries;
	}

	/**
	 * Validates an admin user's credentials against the database.
	 * 
	 * @param user specifies the specific user attempting to log in as Admin
	 * @return {@code true} if the specified user has been authenticated as an Admin, else {@code false}
	 */
	public boolean loginAdmin(User user){
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND "
				+ "adminRole = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();	
		} catch (SQLException e) {
	        e.printStackTrace();
	    }
		return false;
	}
	
	/**
	 * Validates a Contributor user's credentials against the database.
	 * 
	 * @param user specifies the specific user attempting to log in under Contributor
	 * @return {@code true} if the specified user has been authenticated under Contributor, else {@code false}
	 */
	public boolean loginContributor(User user) {
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND "
				+ "newContributor = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch (SQLException e) {
		    e.printStackTrace();
		}
		return false;
	}

	/**
	 * Validates a Curator user's credentials against the database.
	 * 
	 * @param user specifies the specific user attempting to log in under Curator
	 * @return {@code true} if the specified user has been authenticated under Curator, else {@code false}
	 */
	public boolean loginCurator(User user) {
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND "
				+ "newCurator = TRUE";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch (SQLException e) {
		    e.printStackTrace();
		}
		return false;
	}

	/******
	 *
	 * <p> Method: loginViewer() </p>
	 *
	 * <p> Description: Validates the supplied account credentials and confirms
	 * that the account has been assigned the Viewer role. </p>
	 *
	 * @param user user attempting to enter the Viewer Home page
	 * @return true when the credentials and Viewer role are valid
	 *
	 */
	public boolean loginViewer(User user) {

		// Selects the matching account only when its Viewer role is active
		String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND "
				+ "newViewer = TRUE";

		try (PreparedStatement pstmt = connection.prepareStatement(query)) {

			// Supplies the account credentials through prepared statement parameters
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());

			// Returns whether one matching Viewer account was found
			ResultSet rs = pstmt.executeQuery();
			return rs.next();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		// Rejects the Viewer login when the database query fails
		return false;
	}
	
	/**
	 * Checks if a user already exists in the database based on their username.
	 * 
	 * @param userName specifies the username to query
	 * @return {@code true} if the specified user is in the table, else {@code false}
	 */
	public boolean doesUserExist(String userName) {
	    String query = "SELECT COUNT(*) FROM userDB WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
	}

	/**
	 * Determines the number of roles a specified user possesses.
	 * 
	 * @param user specifies the user object to inspect
	 * @return the number of roles this user plays (0 - 4)
	 */	
	public int getNumberOfRoles(User user) {
		int numberOfRoles = 0;
		if (user.getAdminRole()) numberOfRoles++;
		if (user.getNewContributor()) numberOfRoles++;
		if (user.getNewCurator()) numberOfRoles++;
		if (user.getNewViewer()) numberOfRoles++;
		return numberOfRoles;
	}	

	/**
	 * Generates a random invitation code and inserts it into the database.
	 * 
	 * @param emailAddress specifies the email address for this new user
	 * @param role specifies the role that this new user will play
	 * @return the six-character invitation code
	 */
	public String generateInvitationCode(String emailAddress, String role) {
	    String code = UUID.randomUUID().toString().substring(0, 6);
	    String query = "INSERT INTO InvitationCodes (code, emailaddress, role) VALUES (?, ?, ?)";

	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.setString(2, emailAddress);
	        pstmt.setString(3, role);
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return code;
	}

	/**
	 * Determines the number of outstanding invitations in the table.
	 *  
	 * @return the number of invitations in the table
	 */
	public int getNumberOfInvitations() {
		String query = "SELECT COUNT(*) AS count FROM InvitationCodes";
		try {
			ResultSet resultSet = statement.executeQuery(query);
			if (resultSet.next()) {
				return resultSet.getInt("count");
			}
		} catch (SQLException e) {
	        e.printStackTrace();
	    }
		return 0;
	}
	
	/**
	 * Determines if an invitation email address is already present in the table.
	 * 
	 * @param emailAddress is a string that identifies a user email
	 * @return {@code true} if the email address is in the table, else {@code false}
	 */
	public boolean emailaddressHasBeenUsed(String emailAddress) {
	    String query = "SELECT COUNT(*) AS count FROM InvitationCodes WHERE emailAddress = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, emailAddress);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	        	return rs.getInt("count") > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return false;
	}
	
	/**
	 * Gets the role associated with an invitation code.
	 * 
	 * @param code the 6-character invitation code
	 * @return the role for the code, or an empty string if not found
	 */
	public String getRoleGivenAnInvitationCode(String code) {
	    String query = "SELECT * FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("role");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return "";
	}

	/**
	 * Gets the email address associated with an invitation code.
	 * 
	 * @param code the 6-character invitation code
	 * @return the email address for the code, or an empty string if not found
	 */
	public String getEmailAddressUsingCode(String code) {
	    String query = "SELECT emailAddress FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("emailAddress");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return "";
	}
	
	/**
	 * Removes an invitation record from the database once it has been used.
	 * 
	 * @param code the 6-character invitation code
	 */
	public void removeInvitationAfterUse(String code) {
	    String query = "SELECT COUNT(*) AS count FROM InvitationCodes WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	        	int counter = rs.getInt(1);
	        	if (counter > 0) {
        			query = "DELETE FROM InvitationCodes WHERE code = ?";
	        		try (PreparedStatement pstmt2 = connection.prepareStatement(query)) {
	        			pstmt2.setString(1, code);
	        			pstmt2.executeUpdate();
	        		} catch (SQLException e) {
	        	        e.printStackTrace();
	        	    }
	        	}
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	/**
	 * Updates the password of a user given their username and new password.
	 * 
	 * Alexander Robert Murray
	 * @param username is the username of the user
	 * @param password is the new password for the user
	 */
	public void updatePassword(String username, String password) {
	    String query = "UPDATE userDB SET password = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, password);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentPassword = password;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	/**
	 * Gets the first name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @return the first name of the user, or {@code null} if not found
	 */
	public String getFirstName(String username) {
		String query = "SELECT firstName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("firstName");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}

	/**
	 * Updates the first name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @param firstName is the new first name for the user
	 */
	public void updateFirstName(String username, String firstName) {
	    String query = "UPDATE userDB SET firstName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, firstName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentFirstName = firstName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}

	/**
	 * Gets the middle name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @return the middle name of the user, or {@code null} if not found
	 */
	public String getMiddleName(String username) {
		String query = "SELECT MiddleName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("middleName");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}

	/**
	 * Updates the middle name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @param middleName is the new middle name for the user
	 */
	public void updateMiddleName(String username, String middleName) {
	    String query = "UPDATE userDB SET middleName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, middleName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentMiddleName = middleName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	/**
	 * Gets the last name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @return the last name of the user, or {@code null} if not found
	 */
	public String getLastName(String username) {
		String query = "SELECT LastName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("lastName");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}
	
	/**
	 * Updates the last name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @param lastName is the new last name for the user
	 */
	public void updateLastName(String username, String lastName) {
	    String query = "UPDATE userDB SET lastName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, lastName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentLastName = lastName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	/**
	 * Gets the preferred first name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @return the preferred first name of the user, or {@code null} if not found
	 */
	public String getPreferredFirstName(String username) {
		String query = "SELECT preferredFirstName FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("firstName");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}
	
	/**
	 * Updates the preferred first name of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @param preferredFirstName is the new preferred first name for the user
	 */
	public void updatePreferredFirstName(String username, String preferredFirstName) {
	    String query = "UPDATE userDB SET preferredFirstName = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, preferredFirstName);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentPreferredFirstName = preferredFirstName;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	/**
	 * Gets the email address of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @return the email address of the user, or {@code null} if not found
	 */
	public String getEmailAddress(String username) {
		String query = "SELECT emailAddress FROM userDB WHERE userName = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("emailAddress");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
		return null;
	}
	
	/**
	 * Updates the email address of a user given their username.
	 * 
	 * @param username is the username of the user
	 * @param emailAddress is the new email address for the user
	 */
	public void updateEmailAddress(String username, String emailAddress) {
	    String query = "UPDATE userDB SET emailAddress = ? WHERE username = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, emailAddress);
	        pstmt.setString(2, username);
	        pstmt.executeUpdate();
	        currentEmailAddress = emailAddress;
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	/**
	 * Gets all attributes of a user given their username and caches them in the instance variables.
	 * 
	 * @param username is the username of the user
	 * @return {@code true} if the retrieval was successful, else {@code false}
	 */
	public boolean getUserAccountDetails(String username) {
		String query = "SELECT * FROM userDB WHERE username = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();
			rs.next();
			currentUsername = rs.getString("userName");
			currentPassword = rs.getString("password");
			currentFirstName = rs.getString("firstName");
			currentMiddleName = rs.getString("middleName");
			currentLastName = rs.getString("lastName");
			currentPreferredFirstName = rs.getString("preferredFirstName");
			currentEmailAddress = rs.getString("emailAddress");
			currentAdminRole = rs.getBoolean("adminRole");
			currentNewContributor = rs.getBoolean("newContributor");
			currentNewCurator = rs.getBoolean("newCurator");
			currentNewViewer = rs.getBoolean("newViewer");
			tempPassword = rs.getString("tempPassword");
			return true;
		} catch (SQLException e) {
			return false;
		}
	}
	
	/**
	 * Updates a specified role for a specified user and refreshes the cached state.
	 * 
	 * @param username is the username of the user
	 * @param role string that specifies the role to update
	 * ("Admin", "Contributor", "Curator", or "Viewer")
	 * @param value string that specifies "true" or "false"
	 * @return {@code true} if the update was successful, else {@code false}
	 */
	public boolean updateUserRole(String username, String role, String value) {
		if (role.compareTo("Admin") == 0) {
			String query = "UPDATE userDB SET adminRole = ? WHERE username = ?";
			try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				pstmt.setString(1, value);
				pstmt.setString(2, username);
				pstmt.executeUpdate();
				if (value.compareTo("true") == 0)
					currentAdminRole = true;
				else
					currentAdminRole = false;
				return true;
			} catch (SQLException e) {
				return false;
			}
		}
		if (role.compareTo("Contributor") == 0) {
			String query = "UPDATE userDB SET newContributor = ? WHERE username = ?";
			try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				pstmt.setString(1, value);
				pstmt.setString(2, username);
				pstmt.executeUpdate();
				if (value.compareTo("true") == 0)
					currentNewContributor = true;
				else
					currentNewContributor = false;
				return true;
			} catch (SQLException e) {
				return false;
			}
		}
		if (role.compareTo("Curator") == 0) {
			String query = "UPDATE userDB SET newCurator = ? WHERE username = ?";
			try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				pstmt.setString(1, value);
				pstmt.setString(2, username);
				pstmt.executeUpdate();
				if (value.compareTo("true") == 0)
					currentNewCurator = true;
				else
					currentNewCurator = false;
				return true;
			} catch (SQLException e) {
				return false;
			}
		}
		if (role.compareTo("Viewer") == 0) {
			String query = "UPDATE userDB SET newViewer = ? WHERE username = ?";
			try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				pstmt.setString(1, value);
				pstmt.setString(2, username);
				pstmt.executeUpdate();
				if (value.compareTo("true") == 0)
					currentNewViewer = true;
				else
					currentNewViewer = false;
				return true;
			} catch (SQLException e) {
				return false;
			}
		}
		return false;
	}

	/**
	 * Deletes a user record given their username.
	 * 
	 *  Alan G. Shimp
	 * @param username is the username of the user
	 * @return {@code true} if the deletion was successful, else {@code false}
	 */
	public boolean deleteUser(String username) {
		String query = "DELETE FROM userDB WHERE username = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
			pstmt.executeUpdate();
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
	
	/**
	 * Gets the current user's username.
	 * 
	 * @return the cached username
	 */
	public String getCurrentUsername() { return currentUsername; }

	/**
	 * Gets the current user's password.
	 * 
	 * @return the cached password
	 */
	public String getCurrentPassword() { return currentPassword; }
	
	/**
	 * Gets the current user's first name.
	 * 
	 * @return the cached first name
	 */
	public String getCurrentFirstName() { return currentFirstName; }

	/**
	 * Gets the current user's middle name.
	 * 
	 * @return the cached middle name
	 */
	public String getCurrentMiddleName() { return currentMiddleName; }

	/**
	 * Gets the current user's last name.
	 * 
	 * @return the cached last name
	 */
	public String getCurrentLastName() { return currentLastName; }

	/**
	 * Gets the current user's preferred first name.
	 * 
	 * @return the cached preferred first name
	 */
	public String getCurrentPreferredFirstName() { return currentPreferredFirstName; }

	/**
	 * Gets the current user's email address.
	 * 
	 * @return the cached email address
	 */
	public String getCurrentEmailAddress() { return currentEmailAddress; }

	/**
	 * Gets the current user's Admin role status.
	 * 
	 * @return {@code true} if this user has an Admin role, else {@code false}
	 */
	public boolean getCurrentAdminRole() { return currentAdminRole; }

	/**
	 * Gets the current user's Contributor status.
	 * 
	 * @return {@code true} if this user has Contributor, else {@code false}
	 */
	public boolean getCurrentNewContributor() { return currentNewContributor; }

	/**
	 * Gets the current user's Curator status.
	 * 
	 * @return {@code true} if this user has Curator, else {@code false}
	 */
	public boolean getCurrentNewCurator() { return currentNewCurator; }

	/******
	 *
	 * <p> Method: getCurrentNewViewer() </p>
	 *
	 * <p> Description: Gets the cached Viewer role status for the currently
	 * selected account. </p>
	 *
	 * @return true when the selected account has the Viewer role
	 *
	 */
	public boolean getCurrentNewViewer() { return currentNewViewer; }

	/**
	 * Debugging method that dumps the entire userDB table to the console.
	 * 
	 * @throws SQLException if there is an issue accessing the database metadata or records
	 */
	public void dump() throws SQLException {
		String query = "SELECT * FROM userDB";
		ResultSet resultSet = statement.executeQuery(query);
		ResultSetMetaData meta = resultSet.getMetaData();
		while (resultSet.next()) {
			for (int i = 0; i < meta.getColumnCount(); i++) {
				System.out.println(meta.getColumnLabel(i + 1) + ": " + resultSet.getString(i + 1));
			}
			System.out.println();
		}
		resultSet.close();
	}

	/**
	 * Closes the database statement and connection resources.
	 */
	public void closeConnection() {
		try { 
			if (statement != null) statement.close(); 
		} catch (SQLException se2) { 
			se2.printStackTrace();
		} 
		try { 
			if (connection != null) connection.close(); 
		} catch (SQLException se) { 
			se.printStackTrace(); 
		} 
	}
	
	/**
	 * Gets the cached temporary password of the current user.
	 * 
	 * @return the temporary password string, or {@code null} if none exists
	 */
	public String getTemporaryPassword() { 
		return tempPassword; 
	}
	
	/**
	 * Clears the temporary password column for the specified user.
	 * 
	 * @param username the username whose temporary password should be cleared
	 */
	public void removeTemporaryPassword(String username) { 
		String query = "UPDATE userDB SET tempPassword = null WHERE username = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, username);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Updates the permanent password for the specified user.
	 * 
	 * @param username the username of the user
	 * @param password the new permanent password
	 */
	public void passwordChange(String username, String password) {
		String query = "UPDATE userDB SET password = ? WHERE username = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, password);
			pstmt.setString(2, username);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Sets a temporary one-time password for the specified user.
	 * 
	 * @param username the username of the user
	 * @param newPassword the one-time temporary password to assign
	 */
	public void oneTimePasswordSet(String username, String newPassword) {
		String query = "UPDATE userDB SET tempPassword = ? WHERE username = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, newPassword);
			pstmt.setString(2, username);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * <p> Method: createLessonsLearnedTable() </p>
	 * 
	 * <p> Description: Ensures the database table for LessonsLearned exists. </p>
	 */
	public void createLessonsLearnedTable() {
		String sql = "CREATE TABLE IF NOT EXISTS lessons_learned ("
				+ "lessonId INT PRIMARY KEY AUTO_INCREMENT, "
				+ "title VARCHAR(255) NOT NULL, "
				+ "category VARCHAR(255) NOT NULL, "
				+ "author VARCHAR(255) NOT NULL, "
				+ "problemDescription VARCHAR(4000) NOT NULL, "
				+ "solution VARCHAR(4000) NOT NULL, "
				+ "timeSpentHours DOUBLE DEFAULT 0.0, "
				+ "whatWasDone VARCHAR(4000) DEFAULT '', "
				+ "howItWasDone VARCHAR(4000) DEFAULT '', "
				+ "teamEffort VARCHAR(4000) DEFAULT '', "
				+ "isLocked BOOLEAN DEFAULT FALSE, "
				+ "titleLocked BOOLEAN DEFAULT FALSE, "
				+ "categoryLocked BOOLEAN DEFAULT FALSE, "
				+ "problemLocked BOOLEAN DEFAULT FALSE, "
				+ "solutionLocked BOOLEAN DEFAULT FALSE, "
				+ "published BOOLEAN DEFAULT FALSE NOT NULL);";
		try (java.sql.Statement stmt = connection.createStatement()) {
			stmt.execute(sql);

			// Adds publication support to databases created before TP3
			stmt.execute("ALTER TABLE lessons_learned "
					+ "ADD COLUMN IF NOT EXISTS published "
					+ "BOOLEAN DEFAULT FALSE NOT NULL");
			
			// Adds time and effort visibility support; lessons start hidden from Contributors
			stmt.execute("ALTER TABLE lessons_learned "
					+ "ADD COLUMN IF NOT EXISTS statsVisible "
					+ "BOOLEAN DEFAULT FALSE NOT NULL");

			// IF NOT EXISTS lets databases created before tags existed keep working;
			// their lessons start untagged and the Curator page tags them with AI
			stmt.execute("ALTER TABLE lessons_learned "
					+ "ADD COLUMN IF NOT EXISTS tag "
					+ "VARCHAR(40) DEFAULT '' NOT NULL");
		} catch (java.sql.SQLException e) {
			System.err.println("Error initializing lessons_learned table: " + e.getMessage());
		}
	}
	
	/******
	 *
	 * <p> Method: withTag() </p>
	 *
	 * <p> Description: Copies the stored tag from a lessons_learned record onto a
	 * lesson that was just built from the same record. </p>
	 *
	 * @param lesson specifies the lesson built from the current record
	 * @param record specifies the result set positioned on that record
	 * @return the same lesson with its tag set
	 * @throws SQLException when the tag column cannot be read
	 *
	 */
	private static entityClasses.LessonsLearned withTag(
			entityClasses.LessonsLearned lesson,
			ResultSet record) throws SQLException {
		lesson.setTag(record.getString("tag"));
		return lesson;
	}

	/**
	 * <p> Method: createLesson() </p>
	 * 
	 * <p> Description: Inserts a new lesson learned into the database. </p>
	 * 
	 * @param lesson - the LessonsLearned object to persist
	 * @return true if successful; false otherwise
	 */
	public boolean createLesson(entityClasses.LessonsLearned lesson) {
		createLessonsLearnedTable();
		String sql = "INSERT INTO lessons_learned(title, category, author, problemDescription, solution, timeSpentHours, whatWasDone, howItWasDone, teamEffort, isLocked, titleLocked, categoryLocked, problemLocked, solutionLocked, published, tag) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setString(1, lesson.getTitle());
			pstmt.setString(2, lesson.getCategory());
			pstmt.setString(3, lesson.getAuthor());
			pstmt.setString(4, lesson.getProblemDescription());
			pstmt.setString(5, lesson.getSolution());
			pstmt.setDouble(6, lesson.getTimeSpentHours());
			pstmt.setString(7, lesson.getWhatWasDone());
			pstmt.setString(8, lesson.getHowItWasDone());
			pstmt.setString(9, lesson.getTeamEffort());
			pstmt.setBoolean(10, lesson.isLocked());
			pstmt.setBoolean(11, lesson.isTitleLocked());
			pstmt.setBoolean(12, lesson.isCategoryLocked());
			pstmt.setBoolean(13, lesson.isProblemDescriptionLocked());
			pstmt.setBoolean(14, lesson.isSolutionLocked());
			pstmt.setBoolean(15, lesson.isPublished());
			pstmt.setString(16, lesson.getTag());
			int affected = pstmt.executeUpdate();
			if (affected > 0) {
				try (java.sql.ResultSet rs = pstmt.getGeneratedKeys()) {
					if (rs.next()) {
						lesson.setLessonId(rs.getInt(1));
					}
				}
				return true;
			}
		} catch (java.sql.SQLException e) {
			System.err.println("Database insert error: " + e.getMessage());
		}
		return false;
	}
	
	/**
	 * <p> Method: getLessonById() </p>
	 * 
	 * <p> Description: Retrieves a single lesson by ID. </p>
	 * 
	 * @param lessonId - the primary key identifier
	 * @return the LessonsLearned object, or null if not found
	 */
	public entityClasses.LessonsLearned getLessonById(int lessonId) {
		if (lessonId <= 0) {
			throw new IllegalArgumentException("Lesson ID must be a positive integer.");
		}
		createLessonsLearnedTable();
		String sql = "SELECT * FROM lessons_learned WHERE lessonId = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, lessonId);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return withTag(new entityClasses.LessonsLearned(
							rs.getInt("lessonId"),
							rs.getString("title"),
							rs.getString("category"),
							rs.getString("author"),
							rs.getString("problemDescription"),
							rs.getString("solution"),
							rs.getDouble("timeSpentHours"),
							rs.getString("whatWasDone"),
							rs.getString("howItWasDone"),
							rs.getString("teamEffort"),
							rs.getBoolean("isLocked"),
							rs.getBoolean("titleLocked"),
							rs.getBoolean("categoryLocked"),
							rs.getBoolean("problemLocked"),
							rs.getBoolean("solutionLocked"),
							rs.getBoolean("published")
					), rs);
				}
			}
		} catch (java.sql.SQLException e) {
			System.err.println("Database lookup error: " + e.getMessage());
		}
		return null;
	}
	
	/**
	 * <p> Method: getAllLessonsForContributor() </p>
	 * 
	 * <p> Description: Retrieves all lessons authored by a given contributor. </p>
	 * 
	 * @param author - the author username
	 * @return a LessonsLearnedList of results
	 */
	public entityClasses.LessonsLearnedList getAllLessonsForContributor(String author) {
		createLessonsLearnedTable();
		entityClasses.LessonsLearnedList list = new entityClasses.LessonsLearnedList();
		String sql = "SELECT * FROM lessons_learned WHERE author = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, author);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					list.addLesson(withTag(new entityClasses.LessonsLearned(
							rs.getInt("lessonId"),
							rs.getString("title"),
							rs.getString("category"),
							rs.getString("author"),
							rs.getString("problemDescription"),
							rs.getString("solution"),
							rs.getDouble("timeSpentHours"),
							rs.getString("whatWasDone"),
							rs.getString("howItWasDone"),
							rs.getString("teamEffort"),
							rs.getBoolean("isLocked"),
							rs.getBoolean("titleLocked"),
							rs.getBoolean("categoryLocked"),
							rs.getBoolean("problemLocked"),
							rs.getBoolean("solutionLocked"),
							rs.getBoolean("published")
					), rs));
				}
			}
		} catch (java.sql.SQLException e) {
			System.err.println("Database query error: " + e.getMessage());
		}
		return list;
	}
	
	/**
	 * <p> Method: getLessonsByFilter() </p>
	 * 
	 * <p> Description: Searches/filters lessons matching a specific category. </p>
	 * 
	 * @param category - the category string filter
	 * @param author - the contributor's username
	 * @return a LessonsLearnedList of matching records
	 */
	public entityClasses.LessonsLearnedList getLessonsByFilter(String category, String author) {
		if (category == null || category.trim().isEmpty()) {
			throw new IllegalArgumentException("Search query cannot be blank. Enter a valid keyword or category.");
		}
		createLessonsLearnedTable();
		entityClasses.LessonsLearnedList list = new entityClasses.LessonsLearnedList();
		String sql = "SELECT * FROM lessons_learned WHERE category = ? AND author = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, category);
			pstmt.setString(2, author);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					list.addLesson(withTag(new entityClasses.LessonsLearned(
							rs.getInt("lessonId"),
							rs.getString("title"),
							rs.getString("category"),
							rs.getString("author"),
							rs.getString("problemDescription"),
							rs.getString("solution"),
							rs.getDouble("timeSpentHours"),
							rs.getString("whatWasDone"),
							rs.getString("howItWasDone"),
							rs.getString("teamEffort"),
							rs.getBoolean("isLocked"),
							rs.getBoolean("titleLocked"),
							rs.getBoolean("categoryLocked"),
							rs.getBoolean("problemLocked"),
							rs.getBoolean("solutionLocked"),
							rs.getBoolean("published")
					), rs));
				}
			}
		} catch (java.sql.SQLException e) {
			System.err.println("Database filter error: " + e.getMessage());
		}
		return list;
	}

	/******
	 *
	 * <p> Method: getAllLessons() </p>
	 *
	 * <p> Description: Retrieves every lesson so a Curator can review its current
	 * publication status. </p>
	 *
	 * @return a LessonsLearnedList containing every stored lesson
	 *
	 */
	public entityClasses.LessonsLearnedList getAllLessons() {

		// Ensures the lesson table and publication column exist
		createLessonsLearnedTable();

		// Stores every lesson returned by the database
		entityClasses.LessonsLearnedList list =
				new entityClasses.LessonsLearnedList();

		// Retrieves lessons in a consistent order for the Curator page
		String sql = "SELECT * FROM lessons_learned ORDER BY lessonId";

		try (
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet results = statement.executeQuery()) {

			// Converts every database record into a lesson entity
			while (results.next()) {
				list.addLesson(withTag(new entityClasses.LessonsLearned(
						results.getInt("lessonId"),
						results.getString("title"),
						results.getString("category"),
						results.getString("author"),
						results.getString("problemDescription"),
						results.getString("solution"),
						results.getDouble("timeSpentHours"),
						results.getString("whatWasDone"),
						results.getString("howItWasDone"),
						results.getString("teamEffort"),
						results.getBoolean("isLocked"),
						results.getBoolean("titleLocked"),
						results.getBoolean("categoryLocked"),
						results.getBoolean("problemLocked"),
						results.getBoolean("solutionLocked"),
						results.getBoolean("published")), results));
			}
		} catch (SQLException exception) {
			System.err.println("Database lesson review query error: "
					+ exception.getMessage());
		}

		return list;
	}

	/******
	 *
	 * <p> Method: getAllPublishedLessons() </p>
	 *
	 * <p> Description: Retrieves every published lesson for the Viewer role. An
	 * unpublished lesson is not included in the returned list. </p>
	 *
	 * @return a LessonsLearnedList containing the published lessons
	 *
	 */
	public entityClasses.LessonsLearnedList getAllPublishedLessons() {

		// Ensures the lesson table and publication column exist
		createLessonsLearnedTable();

		// Stores the published lessons returned by the database
		entityClasses.LessonsLearnedList list =
				new entityClasses.LessonsLearnedList();

		// Selects only lessons that a Curator has published
		String sql = "SELECT * FROM lessons_learned "
				+ "WHERE published = TRUE ORDER BY title";

		try (
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet results = statement.executeQuery()) {

			// Converts every published database record into a lesson entity
			while (results.next()) {
				list.addLesson(withTag(new entityClasses.LessonsLearned(
						results.getInt("lessonId"),
						results.getString("title"),
						results.getString("category"),
						results.getString("author"),
						results.getString("problemDescription"),
						results.getString("solution"),
						results.getDouble("timeSpentHours"),
						results.getString("whatWasDone"),
						results.getString("howItWasDone"),
						results.getString("teamEffort"),
						results.getBoolean("isLocked"),
						results.getBoolean("titleLocked"),
						results.getBoolean("categoryLocked"),
						results.getBoolean("problemLocked"),
						results.getBoolean("solutionLocked"),
						results.getBoolean("published")), results));
			}
		} catch (SQLException exception) {
			System.err.println("Database published lesson query error: "
					+ exception.getMessage());
		}

		return list;
	}

	/******
	 *
	 * <p> Method: publishLesson() </p>
	 *
	 * <p> Description: Publishes one existing lesson so it can be displayed to
	 * Viewers. The Curator controller is responsible for checking the active
	 * user's role before calling this method. </p>
	 *
	 * @param lessonId specifies the lesson that should be published
	 * @return true when the lesson exists and was updated; otherwise, false
	 * @throws IllegalArgumentException when the Lesson ID is not positive
	 *
	 */
	public boolean publishLesson(int lessonId) {
		return setLessonPublished(lessonId, true);
	}

	/******
	 *
	 * <p> Method: unpublishLesson() </p>
	 *
	 * <p> Description: Removes one lesson from the published Viewer collection.
	 * The lesson remains stored in the database. </p>
	 *
	 * @param lessonId specifies the lesson that should be unpublished
	 * @return true when the lesson exists and was updated; otherwise, false
	 * @throws IllegalArgumentException when the Lesson ID is not positive
	 *
	 */
	public boolean unpublishLesson(int lessonId) {
		return setLessonPublished(lessonId, false);
	}

	/******
	 *
	 * <p> Method: setLessonPublished() </p>
	 *
	 * <p> Description: Saves the requested publication status for one lesson.
	 * This shared helper supports both the Publish and Unpublish actions. </p>
	 *
	 * @param lessonId specifies the lesson being updated
	 * @param published specifies the new publication status
	 * @return true when the lesson exists and was updated; otherwise, false
	 * @throws IllegalArgumentException when the Lesson ID is not positive
	 *
	 */
	private boolean setLessonPublished(int lessonId, boolean published) {

		// Rejects invalid IDs before sending a database command
		if (lessonId <= 0) {
			throw new IllegalArgumentException(
					"Lesson ID must be a positive integer.");
		}

		// Ensures the lesson table and publication column exist
		createLessonsLearnedTable();

		// Updates only the publication status of the selected lesson
		String sql = "UPDATE lessons_learned SET published = ? "
				+ "WHERE lessonId = ?";

		try (PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setBoolean(1, published);
			statement.setInt(2, lessonId);
			return statement.executeUpdate() > 0;
		} catch (SQLException exception) {
			System.err.println("Database publication update error: "
					+ exception.getMessage());
			return false;
		}
	}
	
	/******
	 *
	 * <p> Method: setLessonStatsVisible() </p>
	 *
	 * <p> Description: Saves whether Contributors may see the time and effort
	 * information of one lesson. The Curator Model checks the user's role before
	 * calling this method. </p>
	 *
	 * @param lessonId specifies the lesson being updated
	 * @param visible true when Contributors may see time and effort information
	 * @return true when the lesson exists and was updated; otherwise, false
	 * @throws IllegalArgumentException when the Lesson ID is not positive
	 *
	 */
	public boolean setLessonStatsVisible(int lessonId, boolean visible) {
		if (lessonId <= 0) {
			throw new IllegalArgumentException(
					"Lesson ID must be a positive integer.");
		}
		createLessonsLearnedTable();
		String sql = "UPDATE lessons_learned SET statsVisible = ? WHERE lessonId = ?";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setBoolean(1, visible);
			ps.setInt(2, lessonId);
			return ps.executeUpdate() > 0;
		} catch (SQLException exception) {
			System.err.println("Database stats visibility update error: "
					+ exception.getMessage());
			return false;
		}
	}

	/******
	 *
	 * <p> Method: isLessonStatsVisible() </p>
	 *
	 * <p> Description: Reports whether Contributors may see the time and effort
	 * information of one lesson. A missing lesson is reported as hidden. </p>
	 *
	 * @param lessonId specifies the lesson being checked
	 * @return true only when the Curator has made the information visible
	 *
	 */
	public boolean isLessonStatsVisible(int lessonId) {
		if (lessonId <= 0) {
			return false;
		}
		createLessonsLearnedTable();
		String sql = "SELECT statsVisible FROM lessons_learned WHERE lessonId = ?";
		try (PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setInt(1, lessonId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getBoolean("statsVisible");
			}
		} catch (SQLException exception) {
			System.err.println("Database stats visibility read error: "
					+ exception.getMessage());
			return false;
		}
	}
	
	/**
	 * <p> Method: updateLesson() </p>
	 * 
	 * <p> Description: Updates core and experience information for an existing lesson. </p>
	 * 
	 * @param lesson - the updated LessonsLearned instance
	 * @return true if updated; false otherwise
	 */
	public boolean updateLesson(entityClasses.LessonsLearned lesson) {
		createLessonsLearnedTable();
		String sql = "UPDATE lessons_learned SET title = ?, category = ?, problemDescription = ?, "
				+ "solution = ?, timeSpentHours = ?, whatWasDone = ?, howItWasDone = ?,"
				+ " teamEffort = ?, titleLocked = ?, categoryLocked = ?, problemLocked = ?,"
				+ " solutionLocked = ?, tag = ? WHERE lessonId = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setString(1, lesson.getTitle());
			pstmt.setString(2, lesson.getCategory());
			pstmt.setString(3, lesson.getProblemDescription());
			pstmt.setString(4, lesson.getSolution());
			pstmt.setDouble(5, lesson.getTimeSpentHours());
			pstmt.setString(6, lesson.getWhatWasDone());
			pstmt.setString(7, lesson.getHowItWasDone());
			pstmt.setString(8, lesson.getTeamEffort());
			pstmt.setBoolean(9, lesson.isTitleLocked());
			pstmt.setBoolean(10, lesson.isCategoryLocked());
			pstmt.setBoolean(11, lesson.isProblemDescriptionLocked());
			pstmt.setBoolean(12, lesson.isSolutionLocked());
			pstmt.setString(13, lesson.getTag());
			pstmt.setInt(14, lesson.getLessonId());
			int rows = pstmt.executeUpdate();
			return rows > 0;
		} catch (java.sql.SQLException e) {
			System.err.println("Database full update error: " + e.getMessage());
		}
		return false;
	}
	
	/**
	 * <p> Method: deleteLesson() </p>
	 * 
	 * <p> Description: Permanently deletes a lesson and every Experience associated
	 * with its Lesson ID. The operations use one transaction so partial deletion
	 * does not leave inconsistent database records. </p>
	 * 
	 * @param lessonId - the ID of the lesson to delete
	 * @return true if the lesson existed and was removed; false otherwise
	 */
	public boolean deleteLesson(int lessonId) {

		// Validates the Lesson ID
		if (lessonId <= 0) {
			throw new IllegalArgumentException(
					"Lesson ID must be a positive integer.");
		}

		// Ensures the Lesson table exists
		createLessonsLearnedTable();

		// Ensures the Experience table exists
		createExperienceTable();

		// Defines the command for deleting associated Experiences
		String deleteExperiences =
				"DELETE FROM experiences WHERE lessonId = ?";

		// Defines the command for deleting the lesson
		String deleteLesson =
				"DELETE FROM lessons_learned WHERE lessonId = ?";

		// Stores the connection's original transaction setting
		boolean originalAutoCommit = true;

		try {
			// Remembers whether automatic commits were enabled
			originalAutoCommit =
					connection.getAutoCommit();

			// Begins one transaction for both deletion operations
			connection.setAutoCommit(false);

			// Prepares both deletion commands
			try (
					PreparedStatement experienceStatement =
							connection.prepareStatement(
									deleteExperiences);
					PreparedStatement lessonStatement =
							connection.prepareStatement(
									deleteLesson)) {

				// Identifies the Experiences associated with the lesson
				experienceStatement.setInt(
						1,
						lessonId);

				// Deletes every associated Experience
				experienceStatement.executeUpdate();

				// Identifies the lesson being deleted
				lessonStatement.setInt(
						1,
						lessonId);

				// Deletes the selected lesson
				int lessonRows =
						lessonStatement.executeUpdate();

				// Checks whether the lesson existed
				if (lessonRows > 0) {

					// Permanently saves both deletion operations
					connection.commit();
					return true;
				}

				// Reverses the operations when the lesson did not exist
				connection.rollback();
				return false;
			}
		} catch (SQLException exception) {

			// Attempts to reverse incomplete deletion operations
			try {
				connection.rollback();
			} catch (SQLException rollbackException) {
				System.err.println(
						"Database rollback error: "
						+ rollbackException.getMessage());
			}

			// Reports the database deletion error
			System.err.println(
					"Database delete error: "
					+ exception.getMessage());

			return false;
		} finally {

			// Restores the connection's original transaction setting
			try {
				connection.setAutoCommit(
						originalAutoCommit);
			} catch (SQLException exception) {
				System.err.println(
						"Database transaction reset error: "
						+ exception.getMessage());
			}
		}
	}
	
	/**
	 * <p> Method: createExperienceTable() </p>
	 * 
	 * <p> Description: Ensures the database table for Experience exists. </p>
	 */
	public void createExperienceTable() {
		String sql = "CREATE TABLE IF NOT EXISTS experiences ("
				+ "experienceId INT PRIMARY KEY AUTO_INCREMENT, "
				+ "lessonId INT, "
				+ "author VARCHAR(255) NOT NULL, "
				+ "timeSpentHours DOUBLE DEFAULT 0.0, "
				+ "whatWasDone VARCHAR(4000) DEFAULT '', "
				+ "howItWasDone VARCHAR(4000) DEFAULT '', "
				+ "teamEffort VARCHAR(4000) DEFAULT '', "
				+ "timeLocked BOOLEAN DEFAULT FALSE, "
				+ "whatLocked BOOLEAN DEFAULT FALSE, "
				+ "howLocked BOOLEAN DEFAULT FALSE, "
				+ "effortLocked BOOLEAN DEFAULT FALSE);";
		try (java.sql.Statement stmt = connection.createStatement()) {
			stmt.execute(sql);
		} catch (java.sql.SQLException e) {
			System.err.println("Error initializing lessons_learned table: " + e.getMessage());
		}
	}
	
	/**
	 * <p> Method: createExperience() </p>
	 * 
	 * <p> Description: Inserts a new experience into the database. </p>
	 * 
	 * @param experience - the LessonsLearned object to persist
	 * @return true if successful; false otherwise
	 */
	public boolean createExperience(entityClasses.Experience experience) {
		createExperienceTable();
		String sql = "INSERT INTO experiences(lessonId, author, timeSpentHours, whatWasDone, "
				+ "howItWasDone, teamEffort, timeLocked, whatLocked, howLocked, "
				+ "effortLocked) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql,
				java.sql.Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setInt(1, experience.getLessonId());
			pstmt.setString(2, experience.getAuthor());
			pstmt.setDouble(3, experience.getTime());
			pstmt.setString(4, experience.getWhat());
			pstmt.setString(5, experience.getHow());
			pstmt.setString(6, experience.getEffort());
			pstmt.setBoolean(7, experience.getTimeLocked());
			pstmt.setBoolean(8, experience.getWhatLocked());
			pstmt.setBoolean(9, experience.getHowLocked());
			pstmt.setBoolean(10, experience.getEffortLocked());
			int affected = pstmt.executeUpdate();
			if (affected > 0) {
				try (java.sql.ResultSet rs = pstmt.getGeneratedKeys()) {
					if (rs.next()) {
						experience.setExperienceId(rs.getInt(1));
					}
				}
				return true;
			}
		} catch (java.sql.SQLException e) {
			System.err.println("Database insert error: " + e.getMessage());
		}
		return false;
	}
	
	/**
	 * <p> Method: getExperienceById() </p>
	 * 
	 * <p> Description: Retrieves a single experience by ID. </p>
	 * 
	 * @param experienceId - the primary key identifier
	 * @return the Experience object, or null if not found
	 */
	public entityClasses.Experience getExperienceById(int experienceId) {
		createExperienceTable();
		String sql = "SELECT * FROM experiences WHERE experienceId = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, experienceId);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return new entityClasses.Experience(
							rs.getInt("experienceId"),
							rs.getInt("lessonId"),
							rs.getString("author"),
							rs.getDouble("timeSpentHours"),
							rs.getString("whatWasDone"),
							rs.getString("howItWasDone"),
							rs.getString("teamEffort"),
							rs.getBoolean("timeLocked"),
							rs.getBoolean("whatLocked"),
							rs.getBoolean("howLocked"),
							rs.getBoolean("effortLocked")
					);
				}
			}
		} catch (java.sql.SQLException e) {
			System.err.println("Database lookup error: " + e.getMessage());
		}
		return null;
	}
	
	/**
	 * <p> Method: getAllExperiencesForLesson() </p>
	 * 
	 * <p> Description: Retrieves all experiences associated with a given lesson. </p>
	 * 
	 * @param lessonId specifies the lesson ID
	 * @return an ExperiencesList of results
	 */

	public entityClasses.ExperiencesList getAllExperiencesForLesson(int lessonId) {
		createExperienceTable();
		entityClasses.ExperiencesList list = new entityClasses.ExperiencesList();
		String sql = "SELECT * FROM experiences WHERE lessonId = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, lessonId);
			try (java.sql.ResultSet rs = pstmt.executeQuery()) {
				while (rs.next()) {
					list.addExperience(new entityClasses.Experience(
							rs.getInt("experienceId"),
							rs.getInt("lessonId"),
							rs.getString("author"),
							rs.getDouble("timeSpentHours"),
							rs.getString("whatWasDone"),
							rs.getString("howItWasDone"),
							rs.getString("teamEffort"),
							rs.getBoolean("timeLocked"),
							rs.getBoolean("whatLocked"),
							rs.getBoolean("howLocked"),
							rs.getBoolean("effortLocked")
					));
				}
			}
		} catch (java.sql.SQLException e) {
			System.err.println("Database query error: " + e.getMessage());
		}
		return list;
	}
	
	/**
	 * <p> Method: updateExperience() </p>
	 * 
	 * <p> Description: Updates information for an existing experience. </p>
	 * 
	 * @param experience - the updated Experience instance
	 * @return true if updated; false otherwise
	 */
	public boolean updateExperience(entityClasses.Experience experience) {
		createExperienceTable();
		String sql = "UPDATE experiences SET timeSpentHours = ?, whatWasDone = ?, "
				+ "howItWasDone = ?, teamEffort = ?, timeLocked = ?, whatLocked = ?, "
				+ "howLocked = ?, effortLocked = ? WHERE experienceId = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setDouble(1, experience.getTime());
			pstmt.setString(2, experience.getWhat());
			pstmt.setString(3, experience.getHow());
			pstmt.setString(4, experience.getEffort());
			pstmt.setBoolean(5, experience.getTimeLocked());
			pstmt.setBoolean(6, experience.getWhatLocked());
			pstmt.setBoolean(7, experience.getHowLocked());
			pstmt.setBoolean(8, experience.getEffortLocked());
			pstmt.setInt(9, experience.getExperienceId());
			int rows = pstmt.executeUpdate();
			return rows > 0;
		} catch (java.sql.SQLException e) {
			System.err.println("Database full update error: " + e.getMessage());
		}
		return false;
	}
	
	/**
	 * <p> Method: deleteExperience() </p>
	 * 
	 * <p> Description: Permanently deletes an experience from the database. </p>
	 * 
	 * @param experienceId - the ID of the experience to delete
	 * @return true if record existed and was removed; false if record does not exist
	 */
	public boolean deleteExperience(int experienceId) {
		createExperienceTable();
		String sql = "DELETE FROM experiences WHERE experienceId = ?";
		try (java.sql.PreparedStatement pstmt = connection.prepareStatement(sql)) {
			pstmt.setInt(1, experienceId);
			int rows = pstmt.executeUpdate();
			return rows > 0;
		} catch (java.sql.SQLException e) {
			System.err.println("Database delete error: " + e.getMessage());
		}
		return false;
	}
}
