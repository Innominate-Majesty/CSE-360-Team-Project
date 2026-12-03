package guiAISuggestion;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import guiAIEditing.ModelAIEditing.AIAssistAction;
import guiAISuggestion.ModelAISuggestion.ApplicationMode;

/******
 *
 * <p> Title: ModelAISuggestionTest Class </p>
 *
 * <p> Description: Tests the AI Suggestion model that stores generated text and
 * prepares a Curator-reviewed suggestion for replacement or addition. </p>
 *
 * <p> Copyright: Venus Ho © 2026 </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-11-29 Initial AI suggestion model test suite
 *
 */

class ModelAISuggestionTest {

	/******
	 *
	 * <p> Method: aiSuggestion_01_storesGeneratedSuggestion() </p>
	 *
	 * <p> Description: Verifies that a completed AI result keeps its action, target
	 * field, and trimmed generated text for Curator review. </p>
	 *
	 */

	@Test
	void aiSuggestion_01_storesGeneratedSuggestion() {

		// Creates one completed suggestion returned by the AI editing workflow
		ModelAISuggestion suggestion = new ModelAISuggestion(
				AIAssistAction.IMPROVE,
				"Problem Description",
				"  Large sprint tasks were difficult to estimate.  ");

		// Confirms that the suggestion is available without applying it automatically
		assertAll(
				() -> assertSame(AIAssistAction.IMPROVE, suggestion.getAction()),
				() -> assertEquals(
						"Problem Description",
						suggestion.getTargetField()),
				() -> assertEquals(
						"Large sprint tasks were difficult to estimate.",
						suggestion.getGeneratedText()));
	}

	/******
	 *
	 * <p> Method: aiSuggestion_02_replacesReviewedText() </p>
	 *
	 * <p> Description: Verifies that a reviewed suggestion replaces the current
	 * field only after the Curator selects the replace option. </p>
	 *
	 */

	@Test
	void aiSuggestion_02_replacesReviewedText() {

		// Creates a suggestion without changing the current lesson value
		ModelAISuggestion suggestion = new ModelAISuggestion(
				AIAssistAction.IMPROVE,
				"Solution",
				"Break each task into smaller goals");

		// Applies the Curator-reviewed version as a replacement
		String updatedValue = suggestion.buildUpdatedValue(
				"Use smaller tasks",
				"  Break each task into smaller independent goals  ",
				ApplicationMode.REPLACE);

		// Only the reviewed replacement should be returned
		assertEquals(
				"Break each task into smaller independent goals",
				updatedValue);
	}

	/******
	 *
	 * <p> Method: aiSuggestion_03_appendsUsingFieldFormatting() </p>
	 *
	 * <p> Description: Verifies that Title, Category, and longer lesson fields use
	 * their expected formatting when a Curator adds a suggestion. </p>
	 *
	 */

	@Test
	void aiSuggestion_03_appendsUsingFieldFormatting() {

		// Creates suggestions for three field formats
		ModelAISuggestion titleSuggestion = new ModelAISuggestion(
				AIAssistAction.WRITE,
				"Title",
				"for Better Planning");
		ModelAISuggestion categorySuggestion = new ModelAISuggestion(
				AIAssistAction.WRITE,
				"Category",
				"Team Communication");
		ModelAISuggestion problemSuggestion = new ModelAISuggestion(
				AIAssistAction.WRITE,
				"Problem Description",
				"The original wording was unclear");

		// Applies each reviewed suggestion after the current text
		String title = titleSuggestion.buildUpdatedValue(
				"Sprint Tasks",
				"for\nBetter Planning",
				ApplicationMode.APPEND);
		String category = categorySuggestion.buildUpdatedValue(
				"Project Planning",
				"Team Communication",
				ApplicationMode.APPEND);
		String problem = problemSuggestion.buildUpdatedValue(
				"Tasks were unfinished",
				"The original wording was unclear",
				ApplicationMode.APPEND);

		// Each field should use its readable application format
		assertAll(
				() -> assertEquals(
						"Sprint Tasks for Better Planning",
						title),
				() -> assertEquals(
						"Project Planning, Team Communication",
						category),
				() -> assertEquals(
						"Tasks were unfinished\n\nThe original wording was unclear",
						problem));
	}

	/******
	 *
	 * <p> Method: aiSuggestion_04_limitsTitleLength() </p>
	 *
	 * <p> Description: Verifies that an accepted AI title stays within the current
	 * Lesson title limit. </p>
	 *
	 */

	@Test
	void aiSuggestion_04_limitsTitleLength() {

		// Creates a title suggestion longer than the supported title field
		ModelAISuggestion suggestion = new ModelAISuggestion(
				AIAssistAction.WRITE,
				"Title",
				"A".repeat(120));

		// Prepares the long title as a replacement
		String updatedTitle = suggestion.buildUpdatedValue(
				"Current Title",
				"A".repeat(120),
				ApplicationMode.REPLACE);

		// The returned title should satisfy the entity length limit
		assertEquals(100, updatedTitle.length());
	}

	/******
	 *
	 * <p> Method: aiSuggestion_05_rejectsInvalidSuggestionChoices() </p>
	 *
	 * <p> Description: Verifies that missing generated text, reviewed text, or an
	 * application choice is rejected before lesson information is changed. </p>
	 *
	 */

	@Test
	void aiSuggestion_05_rejectsInvalidSuggestionChoices() {

		// Creates one valid suggestion for application validation
		ModelAISuggestion suggestion = new ModelAISuggestion(
				AIAssistAction.IMPROVE,
				"Solution",
				"Use a smaller task");

		// Invalid suggestion data should produce readable validation errors
		assertAll(
				() -> assertThrows(
						IllegalArgumentException.class,
						() -> new ModelAISuggestion(
								AIAssistAction.IMPROVE,
								"Solution",
								"   ")),
				() -> assertThrows(
						IllegalArgumentException.class,
						() -> suggestion.buildUpdatedValue(
								"Current text",
								"",
								ApplicationMode.REPLACE)),
				() -> assertThrows(
						IllegalArgumentException.class,
						() -> suggestion.buildUpdatedValue(
								"Current text",
								"Reviewed text",
								null)));
	}
}
