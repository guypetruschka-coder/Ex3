package ascii_art.commands;

import image_char_matching.SubImgCharMatcher;

/**
 * The "remove" command: removes chars from the charset.
 * The forms of its argument are described in {@link CharsetCommand}. Removing a char that is not
 * in the charset does nothing.
 * @author Guy Petruschka
 */
public class RemoveCommand extends CharsetCommand {

	// Printed when the argument has an incorrect format.
	private static final String FORMAT_ERROR_MESSAGE = "Did not remove due to incorrect format.";

	/**
	 * Constructs the command.
	 * @param charMatcher The matcher whose charset the command removes chars from.
	 */
	public RemoveCommand(SubImgCharMatcher charMatcher) {
		super(charMatcher, FORMAT_ERROR_MESSAGE);
	}

	/**
	 * Removes a char from the charset. Does nothing if the char is not in it.
	 * @param charMatcher The matcher to remove the char from.
	 * @param c The char to remove.
	 */
	@Override
	protected void applyToChar(SubImgCharMatcher charMatcher, char c) {
		charMatcher.removeChar(c);
	}
}
