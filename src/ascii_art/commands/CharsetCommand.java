package ascii_art.commands;

import image_char_matching.SubImgCharMatcher;

/**
 * A command that changes the charset by a group of chars, described by its argument in one of
 * these forms:
 * <ul>
 *     <li>A single char, for example "a".</li>
 *     <li>"all": every char from ' ' (ASCII 32) to '~' (ASCII 126).</li>
 *     <li>"space": the char ' '.</li>
 *     <li>A range, for example "a-d" or "d-a": every char between the two, inclusive.</li>
 * </ul>
 * Only chars with ASCII values from 32 to 126 are valid.
 * This class parses the argument and goes over its chars. Each subclass decides what to do with
 * each char, and which message to show when the argument has an incorrect format.
 * @author Guy Petruschka
 */
public abstract class CharsetCommand implements Command {

	// The index of the argument that describes the chars. Any later arguments are ignored.
	private static final int ARG_INDEX = 0;

	// The arguments that stand for all the valid chars and for the space char.
	private static final String ALL_ARG = "all";
	private static final String SPACE_ARG = "space";

	// The space char.
	private static final char SPACE_CHAR = ' ';

	// The first and the last valid chars (ASCII 32 and 126).
	private static final char FIRST_VALID_CHAR = ' ';
	private static final char LAST_VALID_CHAR = '~';

	// The form of a range: a char, the separator, a char. For example "a-d".
	private static final char RANGE_SEPARATOR = '-';
	private static final int RANGE_START_INDEX = 0;
	private static final int RANGE_SEPARATOR_INDEX = RANGE_START_INDEX + 1;
	private static final int RANGE_END_INDEX = RANGE_SEPARATOR_INDEX + 1;
	private static final int RANGE_LENGTH = RANGE_END_INDEX + 1;

	// The length of an argument that is a single char, and the index of that char.
	private static final int SINGLE_CHAR_LENGTH = 1;
	private static final int SINGLE_CHAR_INDEX = 0;

	// Stands for a missing argument. It has none of the forms, so it is rejected like any invalid
	// argument.
	private static final String MISSING_ARG = "";

	// The charset that the command changes.
	private final SubImgCharMatcher charMatcher;

	// Printed when the argument has an incorrect format. Each subclass has its own message.
	private final String formatErrorMessage;

	/**
	 * Constructs the command. Called by the constructors of the subclasses.
	 * @param charMatcher The matcher whose charset the command changes.
	 * @param formatErrorMessage The message to show when the argument has an incorrect format.
	 */
	protected CharsetCommand(SubImgCharMatcher charMatcher, String formatErrorMessage) {
		this.charMatcher = charMatcher;
		this.formatErrorMessage = formatErrorMessage;
	}

	/**
	 * Applies the command to every char that the first argument describes.
	 * This method is final: subclasses change only what is done with each char (applyToChar).
	 * @param args The words after the command's name. The first one describes the chars, and any
	 *             others are ignored.
	 * @throws CommandException if there is no argument, if it has none of the forms, or if it
	 *                          has a char outside ASCII 32 to 126.
	 */
	@Override
	public final void execute(String[] args) throws CommandException {
		for (char c : parseChars(args)) {
			applyToChar(charMatcher, c);
		}
	}

	/**
	 * Applies the command to one char of the charset.
	 * @param charMatcher The matcher whose charset the command changes.
	 * @param c The char to apply the command to. Always a valid char.
	 */
	protected abstract void applyToChar(SubImgCharMatcher charMatcher, char c);

	// Returns the chars that the first argument describes.
	// Throws CommandException with the subclass's message if there is no argument, if it has none
	// of the forms, or if it has a char outside ASCII 32 to 126.
	private char[] parseChars(String[] args) throws CommandException {
		String arg = args.length > ARG_INDEX ? args[ARG_INDEX] : MISSING_ARG;
		if (arg.equals(ALL_ARG)) {
			return charsBetween(FIRST_VALID_CHAR, LAST_VALID_CHAR);
		}
		if (arg.equals(SPACE_ARG)) {
			return charsBetween(SPACE_CHAR, SPACE_CHAR);
		}
		if (isSingleChar(arg)) {
			char c = arg.charAt(SINGLE_CHAR_INDEX);
			return charsBetween(c, c);
		}
		if (isRange(arg)) {
			return charsBetween(arg.charAt(RANGE_START_INDEX), arg.charAt(RANGE_END_INDEX));
		}
		throw new CommandException(formatErrorMessage);
	}

	// Returns whether the argument is a single valid char.
	private static boolean isSingleChar(String arg) {
		return arg.length() == SINGLE_CHAR_LENGTH && isValidChar(arg.charAt(SINGLE_CHAR_INDEX));
	}

	// Returns whether the argument has the form of a range: a char, the separator, a char.
	private static boolean isRange(String arg) {
		return arg.length() == RANGE_LENGTH &&
				isValidChar(arg.charAt(RANGE_START_INDEX)) &&
				arg.charAt(RANGE_SEPARATOR_INDEX) == RANGE_SEPARATOR &&
				isValidChar(arg.charAt(RANGE_END_INDEX));
	}

	// Returns whether the char has an ASCII value from 32 to 126.
	private static boolean isValidChar(char c) {
		return c >= FIRST_VALID_CHAR && c <= LAST_VALID_CHAR;
	}

	// Returns all the chars between the two chars, inclusive, sorted by ASCII value. The chars may
	// be given in either order.
	private static char[] charsBetween(char first, char last) {
		char min = (char) Math.min(first, last);
		char max = (char) Math.max(first, last);
		char[] range = new char[max - min + 1];

		for (int i = 0; i < range.length; i++) {
			range[i] = (char) (min + i);
		}
		return range;
	}
}
