package guiAIEditing;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import aiServices.AIRequest;
import aiServices.AIResponse;
import guiAIEditing.ModelAIEditing.AIAssistAction;

/******
 *
 * <p> Title: ModelAIEditingTest Class </p>
 *
 * <p> Description: Tests how the AI Editing model prepares requests from Lesson,
 * Experience, and Curator information. These tests do not contact the external
 * AI service or require an API key. </p>
 *
 * <p> Copyright: Venus Ho © 2026 </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 * @version 1.0 2026-11-29 Initial AI editing model test suite
 *
 */

class ModelAIEditingTest {

	/******
	 *
	 * <p> Method: aiEditing_01_buildsImprovementRequest() </p>
	 *
	 * <p> Description: Verifies that an improvement request contains the selected
	 * field, available lesson context, Experience context, and Curator instructions. </p>
	 *
	 */

	@Test
	void aiEditing_01_buildsImprovementRequest() {

		// Builds the request without sending information to the external service
		AIRequest request = ModelAIEditing.buildAIRequest(
				AIAssistAction.IMPROVE,
				"Problem Description",
				"Planning Smaller Sprint Tasks",
				"Project Planning",
				"Large tasks stayed unfinished",
				"Break work into smaller goals",
				"The team divided the backlog",
				"Each task received one owner",
				"The full team reviewed progress",
				"Fix grammar and make this easier to understand");

		// Reads the two prompts prepared for the shared AI service
		String systemPrompt = request.getSystemPrompt();
		String userPrompt = request.getUserPrompt();

		// Confirms that the request preserves facts and contains all useful context
		assertAll(
				() -> assertEquals("Problem Description", request.getTargetField()),
				() -> assertTrue(systemPrompt.contains("Preserve the original meaning")),
				() -> assertTrue(systemPrompt.contains("Do not invent")),
				() -> assertTrue(userPrompt.contains("Action: Improve Lesson")),
				() -> assertTrue(userPrompt.contains("Target Field: Problem Description")),
				() -> assertTrue(userPrompt.contains(
						"Title: Planning Smaller Sprint Tasks")),
				() -> assertTrue(userPrompt.contains(
						"What Was Done: The team divided the backlog")),
				() -> assertTrue(userPrompt.contains(
						"Curator Instructions: Fix grammar")),
				() -> assertTrue(userPrompt.contains("preserving its original meaning")));
	}

	/******
	 *
	 * <p> Method: aiEditing_02_usesGeneralTargetAndSkipsBlankContext() </p>
	 *
	 * <p> Description: Verifies that a blank target uses the general lesson target
	 * and that missing optional values are not added to the AI prompt. </p>
	 *
	 */

	@Test
	void aiEditing_02_usesGeneralTargetAndSkipsBlankContext() {

		// Builds a request with only the context currently available
		AIRequest request = ModelAIEditing.buildAIRequest(
				AIAssistAction.BRAINSTORM,
				"   ",
				"Reducing Risk with Early Reviews",
				null,
				"Design problems appeared late",
				" ",
				null,
				"",
				" ",
				null);

		// Missing optional information should not create empty labeled prompt lines
		assertAll(
				() -> assertEquals(
						"Lesson Details and Experience",
						request.getTargetField()),
				() -> assertTrue(request.getUserPrompt().contains(
						"Action: Brainstorm")),
				() -> assertTrue(request.getUserPrompt().contains(
						"Problem Description: Design problems appeared late")),
				() -> assertFalse(request.getUserPrompt().contains("Category:")),
				() -> assertFalse(request.getUserPrompt().contains("Solution:")),
				() -> assertFalse(request.getUserPrompt().contains(
						"Curator Instructions:")));
	}

	/******
	 *
	 * <p> Method: aiEditing_03_rejectsMissingAction() </p>
	 *
	 * <p> Description: Verifies that a request cannot be built without selecting an
	 * AI assistance action. </p>
	 *
	 */

	@Test
	void aiEditing_03_rejectsMissingAction() {

		// A missing action should be rejected before any external request is attempted
		IllegalArgumentException exception = assertThrows(
				IllegalArgumentException.class,
				() -> ModelAIEditing.buildAIRequest(
						null,
						"Solution",
						"Example Lesson",
						"Testing",
						"Problem",
						"Solution",
						"",
						"",
						"",
						"Improve clarity"));

		// The error should explain what selection is missing
		assertEquals("AI assistance option is missing", exception.getMessage());
	}

	/******
	 *
	 * <p> Method: aiEditing_04_reportsMissingActionWithoutCallingAI() </p>
	 *
	 * <p> Description: Verifies that the asynchronous entry point returns a readable
	 * failure before contacting the AI service when no action was selected. </p>
	 *
	 */

	@Test
	void aiEditing_04_reportsMissingActionWithoutCallingAI() {

		// Captures the response delivered through the completion callback
		AtomicReference<AIResponse> completedResponse = new AtomicReference<>();

		// Uses a missing action so the model completes locally without network access
		ModelAIEditing.requestSuggestion(
				null,
				"Solution",
				"Example Lesson",
				"Testing",
				"Problem",
				"Solution",
				"",
				"",
				"",
				"Improve clarity",
				completedResponse::set);

		// The callback should receive a readable failed response immediately
		assertAll(
				() -> assertFalse(completedResponse.get().isSuccessful()),
				() -> assertEquals(
						"Select an AI assistance option first",
						completedResponse.get().getErrorMessage()));
	}
}
