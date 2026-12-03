package aiServices;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import entityClasses.LessonsLearned;

/******
 *
 * <p> Title: LessonTagService Class. </p>
 *
 * <p> Description: Uses the shared AI service to create one-word topic tags for
 * lessons so Curators can group and filter the lesson collection. Every lesson
 * still receives a tag when the AI is unavailable or skips a lesson; the tag is
 * then built from the lesson's category. </p>
 *
 * @author Venus Ho
 * @author Alexander Murray
 * @author Alan Shimp
 * @author Caleb Beaven
 * @author Krithik Duraisamy
 *
 */

public class LessonTagService {

	// Gives every lesson some tag, so no lesson disappears from the tag filter
	// when both the AI and its category fail to supply a usable word
	static final String DEFAULT_TAG = "General";

	// Keeps one request small enough for the AI to answer quickly and within the
	// model's token limit, even when the lesson collection grows
	private static final int MAX_LESSONS = 50;

	// The opening of the text is enough to identify a topic; sending all of it
	// would slow the reply without improving the tag
	private static final int MAX_PROBLEM_LENGTH = 160;

	// Keeps tags short enough to fit the dropdown and the lesson cards
	private static final int MAX_TAG_LENGTH = 20;

	/******
	 *
	 * <p> Constructor: LessonTagService() </p>
	 *
	 * <p> Description: This class only provides static methods and is not
	 * instantiated. </p>
	 *
	 */

	private LessonTagService() {
	}

	/******
	 *
	 * <p> Method: generateTags() </p>
	 *
	 * <p> Description: Returns a one-word tag for every lesson, keyed by lesson ID.
	 * This method blocks while waiting for the AI, so it must not run on the JavaFX
	 * thread. It never throws; any failure results in category-based tags. </p>
	 *
	 * @param lessons specifies the lessons that need tags
	 * @return a map from each lesson ID to its one-word tag
	 *
	 */

	public static Map<Integer, String> generateTags(List<LessonsLearned> lessons) {
		Map<Integer, String> tags = new HashMap<>();

		if (lessons == null || lessons.isEmpty()) {
			return tags;
		}

		try {
			AIConfig config = AIConfig.load();

			// Without a key the request is certain to fail, so skip the network wait
			if (config.isConfigured()) {
				AIResponse response = requestTags(config, buildRequest(lessons));
				if (response.isSuccessful()) {
					tags = parseTags(response.getGeneratedText(), lessons);
				}
			}
		} catch (IOException | IllegalArgumentException exception) {
			// A configuration problem must not stop the page from showing tags, so
			// the category-based tags below are used instead
		}

		return fillWithCategoryTags(tags, lessons);
	}

	/******
	 *
	 * <p> Method: suggestTag() </p>
	 *
	 * <p> Description: Returns one suggested one-word tag for a lesson that is being
	 * created or edited. This method blocks while waiting for the AI, so it must
	 * not run on the JavaFX thread. It never throws; when the AI is unavailable
	 * the tag is built from the category. </p>
	 *
	 * @param title specifies the lesson title entered in the form
	 * @param category specifies the lesson category entered in the form
	 * @param problemDescription specifies the problem entered in the form
	 * @param solution specifies the solution entered in the form
	 * @return one cleaned one-word tag
	 *
	 */

	public static String suggestTag(String title, String category,
			String problemDescription, String solution) {

		try {
			AIConfig config = AIConfig.load();

			// Without a key the request is certain to fail, so skip the network wait
			if (config.isConfigured()) {
				AIResponse response = requestTags(config,
						buildSingleRequest(title, category, problemDescription, solution));
				if (response.isSuccessful()) {
					String tag = toOneWordTag(response.getGeneratedText());
					if (!tag.isEmpty()) {
						return tag;
					}
				}
			}
		} catch (IOException | IllegalArgumentException exception) {
			// The tag field is optional, so a configuration problem falls back to the
			// category instead of showing an error
		}

		String tag = toOneWordTag(category);
		return tag.isEmpty() ? DEFAULT_TAG : tag;
	}

	/******
	 *
	 * <p> Method: requestTags() </p>
	 *
	 * <p> Description: Sends one request through the shared AI service and
	 * converts every outcome into an AIResponse. </p>
	 *
	 * @param config specifies the loaded AI configuration
	 * @param request specifies the prompts to send
	 * @return a successful response containing text, or a failed response
	 *
	 */

	private static AIResponse requestTags(AIConfig config, AIRequest request) {
		try {
			String text = AIService.sendRequest(
					config.getApiKey(),
					config.getServiceUrl(),
					config.getModel(),
					request.getSystemPrompt(),
					request.getUserPrompt());
			return AIResponse.success(text);
		} catch (IOException | IllegalArgumentException exception) {
			return AIResponse.failure("Lesson tags are unavailable");
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			return AIResponse.failure("Lesson tagging was interrupted");
		}
	}

	/******
	 *
	 * <p> Method: buildRequest() </p>
	 *
	 * <p> Description: Builds the prompts asking for one tag per lesson. Each
	 * lesson is identified by its ID so the reply can be matched to the correct
	 * lesson. </p>
	 *
	 * @param lessons specifies the lessons that need tags
	 * @return the completed AI request
	 *
	 */

	private static AIRequest buildRequest(List<LessonsLearned> lessons) {
		String systemPrompt = "You tag lessons learned from student team projects. For each "
				+ "lesson, choose one single-word tag that best describes its main topic, such "
				+ "as Planning, Testing, Communication, or Git. Reuse the same tag for lessons "
				+ "with similar topics. Reply with one line per lesson in the form "
				+ "\"ID: Tag\", with no numbering, bullets, quotes, or extra text.";

		StringBuilder userPrompt = new StringBuilder("Tag these lessons:");
		for (int i = 0; i < Math.min(MAX_LESSONS, lessons.size()); i++) {
			LessonsLearned lesson = lessons.get(i);
			userPrompt.append("\n").append(lesson.getLessonId())
					.append(": ").append(nullToEmpty(lesson.getTitle()))
					.append(" | Category: ").append(nullToEmpty(lesson.getCategory()))
					.append(" | Problem: ")
					.append(truncate(nullToEmpty(lesson.getProblemDescription()),
							MAX_PROBLEM_LENGTH));
		}

		return new AIRequest(systemPrompt, userPrompt.toString());
	}

	/******
	 *
	 * <p> Method: buildSingleRequest() </p>
	 *
	 * <p> Description: Builds the prompts asking for one tag for the lesson in a
	 * create or edit form. </p>
	 *
	 * @param title specifies the lesson title
	 * @param category specifies the lesson category
	 * @param problemDescription specifies the lesson problem
	 * @param solution specifies the lesson solution
	 * @return the completed AI request
	 *
	 */

	private static AIRequest buildSingleRequest(String title, String category,
			String problemDescription, String solution) {
		String systemPrompt = "You tag lessons learned from student team projects. Choose "
				+ "one single-word tag that best describes the lesson's main topic, such as "
				+ "Planning, Testing, Communication, or Git. Reply with only that one word, "
				+ "with no punctuation, quotes, or extra text.";

		String userPrompt = "Title: " + nullToEmpty(title)
				+ "\nCategory: " + nullToEmpty(category)
				+ "\nProblem: " + truncate(nullToEmpty(problemDescription), MAX_PROBLEM_LENGTH)
				+ "\nSolution: " + truncate(nullToEmpty(solution), MAX_PROBLEM_LENGTH);

		return new AIRequest(systemPrompt, userPrompt);
	}

	/******
	 *
	 * <p> Method: parseTags() </p>
	 *
	 * <p> Description: Reads "ID: Tag" lines from the AI text and keeps one cleaned
	 * tag for each lesson ID that was actually requested. Lines that cannot be
	 * matched to a lesson are ignored. </p>
	 *
	 * @param text specifies the text generated by the AI
	 * @param lessons specifies the lessons that were sent to the AI
	 * @return a map from lesson ID to cleaned tag
	 *
	 */

	public static Map<Integer, String> parseTags(String text, List<LessonsLearned> lessons) {
		Map<Integer, String> tags = new HashMap<>();
		if (text == null) {
			return tags;
		}

		for (String line : text.split("[\\r\\n]+")) {

			// Models sometimes add list markers or use "-" instead of ":" even when
			// told not to, so both are accepted before splitting off the lesson ID
			String cleanLine = line.trim().replaceFirst("^[-*•]\\s*", "");
			String[] parts = cleanLine.split("\\s*[:\\-–=]\\s*", 2);
			if (parts.length < 2) {
				continue;
			}

			try {
				int lessonId = Integer.parseInt(parts[0].replaceAll("[^0-9]", ""));
				String tag = toOneWordTag(parts[1]);

				if (!tag.isEmpty() && containsLesson(lessons, lessonId)
						&& !tags.containsKey(lessonId)) {
					tags.put(lessonId, tag);
				}
			} catch (NumberFormatException exception) {
				// Skips lines that do not begin with a lesson ID
			}
		}

		return tags;
	}

	/******
	 *
	 * <p> Method: toOneWordTag() </p>
	 *
	 * <p> Description: Reduces a suggested tag to its first word, keeps only letters
	 * and digits, and capitalizes it so every tag has the same appearance. </p>
	 *
	 * @param value specifies the suggested tag
	 * @return the cleaned one-word tag, or an empty string when nothing is usable
	 *
	 */

	public static String toOneWordTag(String value) {
		if (value == null) {
			return "";
		}

		String[] words = value.trim().split("\\s+");
		String word = words.length == 0 ? "" : words[0].replaceAll("[^A-Za-z0-9]", "");

		if (word.isEmpty()) {
			return "";
		}
		if (word.length() > MAX_TAG_LENGTH) {
			word = word.substring(0, MAX_TAG_LENGTH);
		}

		return Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase();
	}

	/******
	 *
	 * <p> Method: fillWithCategoryTags() </p>
	 *
	 * <p> Description: Gives every lesson without an AI tag a tag built from its
	 * category, or the default tag when the category has no usable word. </p>
	 *
	 * @param tags specifies the tags already available
	 * @param lessons specifies every lesson that needs a tag
	 * @return a map containing a tag for every lesson
	 *
	 */

	public static Map<Integer, String> fillWithCategoryTags(
			Map<Integer, String> tags,
			List<LessonsLearned> lessons) {
		Map<Integer, String> result = new HashMap<>(tags);

		for (LessonsLearned lesson : lessons) {
			if (!result.containsKey(lesson.getLessonId())) {
				String tag = toOneWordTag(lesson.getCategory());
				result.put(lesson.getLessonId(), tag.isEmpty() ? DEFAULT_TAG : tag);
			}
		}

		return result;
	}

	/******
	 *
	 * <p> Method: containsLesson() </p>
	 *
	 * <p> Description: Checks whether a lesson ID belongs to one of the lessons that
	 * were sent to the AI. </p>
	 *
	 * @param lessons specifies the lessons being searched
	 * @param lessonId specifies the lesson ID being looked for
	 * @return true when the lesson ID is in the list; otherwise, false
	 *
	 */

	private static boolean containsLesson(List<LessonsLearned> lessons, int lessonId) {
		for (LessonsLearned lesson : lessons) {
			if (lesson.getLessonId() == lessonId) {
				return true;
			}
		}
		return false;
	}

	/******
	 *
	 * <p> Method: truncate() </p>
	 *
	 * <p> Description: Shortens long lesson text before it is shared with the AI
	 * service. </p>
	 *
	 * @param text specifies the text being shortened
	 * @param maximumLength specifies the largest number of characters to keep
	 * @return the original text or its shortened form
	 *
	 */

	private static String truncate(String text, int maximumLength) {
		return text.length() <= maximumLength
				? text
				: text.substring(0, maximumLength) + "...";
	}

	/******
	 *
	 * <p> Method: nullToEmpty() </p>
	 *
	 * <p> Description: Converts a missing text value into an empty string so the
	 * prompt never contains the word "null". </p>
	 *
	 * @param value specifies the text being checked
	 * @return the original text or an empty string
	 *
	 */

	private static String nullToEmpty(String value) {
		return value == null ? "" : value;
	}

}
