package guiAISuggestion;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import entityClasses.User;
import guiAIEditing.ModelAIEditing.AIAssistAction;
import guiAISuggestion.ModelAISuggestion.ApplicationMode;

/******
 *
 * <p> Title: ControllerAISuggestionTest Class </p>
 *
 * <p> Description: Tests Curator access checks and the accept-suggestion callback
 * used to return reviewed AI text to the Update Lesson form. </p>
 *
 * <p> Copyright: Venus Ho © 2026 </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-11-29 Initial AI suggestion controller test suite
 *
 */

class ControllerAISuggestionTest {

	/******
	 *
	 * <p> Method: aiSuggestionController_01_allowsCuratorReview() </p>
	 *
	 * <p> Description: Verifies that a Curator can create a completed AI suggestion
	 * for review without saving it to the database. </p>
	 *
	 */

	@Test
	void aiSuggestionController_01_allowsCuratorReview() {

		// Creates a user with the Curator role
		User curator = user("venus.curator", true);

		// Creates the reviewed result without applying or saving it
		ModelAISuggestion suggestion = ControllerAISuggestion.createSuggestion(
				curator,
				AIAssistAction.IMPROVE,
				"Solution",
				"Break the work into smaller goals");

		// The generated text should remain available for a Curator decision
		assertAll(
				() -> assertEquals("Solution", suggestion.getTargetField()),
				() -> assertEquals(
						"Break the work into smaller goals",
						suggestion.getGeneratedText()));
	}

	/******
	 *
	 * <p> Method: aiSuggestionController_02_blocksNonCurator() </p>
	 *
	 * <p> Description: Verifies that a user without the Curator role cannot enter
	 * the AI suggestion review workflow. </p>
	 *
	 */

	@Test
	void aiSuggestionController_02_blocksNonCurator() {

		// Creates a user without the Curator role
		User contributor = user("alex.contributor", false);

		// Access should be rejected before a suggestion model is created
		IllegalArgumentException exception = assertThrows(
				IllegalArgumentException.class,
				() -> ControllerAISuggestion.createSuggestion(
						contributor,
						AIAssistAction.IMPROVE,
						"Solution",
						"Suggested solution"));

		// The message should explain the required role
		assertEquals(
				"AI lesson suggestions are available only to Curators",
				exception.getMessage());
	}

	/******
	 *
	 * <p> Method: aiSuggestionController_03_appliesReviewedText() </p>
	 *
	 * <p> Description: Verifies that accepting a reviewed suggestion returns the
	 * prepared value through the Update Lesson callback without an error. </p>
	 *
	 */

	@Test
	void aiSuggestionController_03_appliesReviewedText() {

		// Creates a Curator and one completed suggestion ready for review
		User curator = user("venus.curator", true);
		ModelAISuggestion suggestion = ControllerAISuggestion.createSuggestion(
				curator,
				AIAssistAction.IMPROVE,
				"Problem Description",
				"Tasks were too large to estimate");

		// Captures either the prepared text or a validation error
		AtomicReference<String> appliedValue = new AtomicReference<>();
		AtomicReference<String> errorMessage = new AtomicReference<>();

		// Accepts the Curator-reviewed text as a replacement
		ControllerAISuggestion.handleApplySuggestion(
				curator,
				suggestion,
				"Tasks were hard",
				"Tasks were too large to estimate accurately",
				ApplicationMode.REPLACE,
				appliedValue::set,
				errorMessage::set);

		// The callback should receive the reviewed text and no error
		assertAll(
				() -> assertEquals(
						"Tasks were too large to estimate accurately",
						appliedValue.get()),
				() -> assertNull(errorMessage.get()));
	}

	/******
	 *
	 * <p> Method: aiSuggestionController_04_reportsInvalidApply() </p>
	 *
	 * <p> Description: Verifies that missing suggestion information is returned as
	 * a readable error instead of changing the Update Lesson form. </p>
	 *
	 */

	@Test
	void aiSuggestionController_04_reportsInvalidApply() {

		// Creates a Curator but does not create a completed AI suggestion
		User curator = user("venus.curator", true);
		AtomicReference<String> appliedValue = new AtomicReference<>();
		AtomicReference<String> errorMessage = new AtomicReference<>();

		// Attempts to apply a suggestion that is not available
		ControllerAISuggestion.handleApplySuggestion(
				curator,
				null,
				"Current solution",
				"Reviewed solution",
				ApplicationMode.REPLACE,
				appliedValue::set,
				errorMessage::set);

		// No text should be applied and the View should receive a readable error
		assertAll(
				() -> assertNull(appliedValue.get()),
				() -> assertEquals(
						"No AI suggestion is available to apply",
						errorMessage.get()));
	}

	/******
	 *
	 * <p> Method: user() </p>
	 *
	 * <p> Description: Creates a fake account with the requested Curator role for
	 * an AI suggestion controller test. </p>
	 *
	 * @param username fake account username
	 * @param curator true when the fake account has the Curator role
	 * @return prepared fake user
	 *
	 */

	private static User user(String username, boolean curator) {

		return new User(
				username,
				"SafePass!23",
				"Test",
				"",
				"User",
				"Test",
				username + "@example.test",
				false,
				!curator,
				curator,
				false);
	}
}
