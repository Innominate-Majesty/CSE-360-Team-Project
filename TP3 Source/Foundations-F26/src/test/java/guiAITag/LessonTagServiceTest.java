package guiAITag;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import aiServices.LessonTagService;
import entityClasses.LessonsLearned;

/******
 *
 * <p> Title: LessonTagServiceTest Class </p>
 *
 * <p> Description: Tests that the lesson tag service turns AI text into one-word
 * tags and still tags every lesson when the AI skips one. These tests do not
 * contact the AI service. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 */

class LessonTagServiceTest {

	// Provides two lessons with known IDs for every test
	private static final List<LessonsLearned> LESSONS = List.of(
			new LessonsLearned(1, "Plan Sprints Early", "Project Planning", "alice",
					"Sprints started without a plan", "Hold a planning meeting", 1),
			new LessonsLearned(2, "Write Unit Tests First", "Testing", "bob",
					"Bugs were found late", "Write tests before code", 1));

	/******
	 *
	 * <p> Method: lessonTags_01_parsesOneTagPerLesson() </p>
	 *
	 * <p> Description: Verifies that "ID: Tag" lines are matched to their lessons,
	 * reduced to one capitalized word, and that unknown lesson IDs are ignored. </p>
	 *
	 */

	@Test
	void lessonTags_01_parsesOneTagPerLesson() {

		// Simulates an AI reply with a bullet, a two-word tag, and an unknown ID
		String aiText = "- 1: planning\n2: Unit Testing\n99: Extra";

		Map<Integer, String> tags = LessonTagService.parseTags(aiText, LESSONS);

		assertAll(
				() -> assertEquals("Planning", tags.get(1)),
				() -> assertEquals("Unit", tags.get(2)),
				() -> assertFalse(tags.containsKey(99)));
	}

	/******
	 *
	 * <p> Method: lessonTags_02_fillsMissingTagsFromCategory() </p>
	 *
	 * <p> Description: Verifies that a lesson the AI skipped still receives a tag
	 * built from the first word of its category. </p>
	 *
	 */

	@Test
	void lessonTags_02_fillsMissingTagsFromCategory() {

		// Only lesson 2 was tagged by the AI
		Map<Integer, String> tags = LessonTagService.fillWithCategoryTags(
				Map.of(2, "Testing"), LESSONS);

		assertAll(
				() -> assertEquals("Project", tags.get(1)),
				() -> assertEquals("Testing", tags.get(2)));
	}

	/******
	 *
	 * <p> Method: lessonTags_03_cleansUnusableTags() </p>
	 *
	 * <p> Description: Verifies that punctuation is removed and that text with no
	 * letters or digits produces no tag. </p>
	 *
	 */

	@Test
	void lessonTags_03_cleansUnusableTags() {
		assertAll(
				() -> assertEquals("Git", LessonTagService.toOneWordTag("\"GIT!\"")),
				() -> assertEquals("", LessonTagService.toOneWordTag("  ***  ")),
				() -> assertEquals("", LessonTagService.toOneWordTag(null)));
	}

}
