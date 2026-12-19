package ascii_art.commands;

import image_char_matching.SubImgCharMatcher;

/**
 * The "add" command: adds chars to the charset.
 * The forms of its argument are described in {@link CharsetCommand}. Adding a char that is
 * already in the charset does nothing.
 * @author Guy Petruschka
 */
public class AddCommand extends CharsetCommand {

	// Printed when the argument has an incorrect format.
	private static final String FORMAT_ERROR_MESSAGE = "Did not add due to incorrect format.";

	/**
	 * Constructs the command.
	 * @param charMatcher The matcher whose charset the command adds chars to.
	 */
	public AddCommand(SubImgCharMatcher charMatcher) {
		super(charMatcher, FORMAT_ERROR_MESSAGE);
	}

	/**
	 * Adds a char to the charset. Does nothing if the char is already in it.
	 * @param charMatcher The matcher to add the char to.
	 * @param c The char to add.
	 */
	@Override
	protected void applyToChar(SubImgCharMatcher charMatcher, char c) {
		charMatcher.addChar(c);
	}
}
