package ascii_art.commands;

import image_char_matching.SubImgCharMatcher;

/**
 * The "chars" command: prints the chars that the algorithm can currently use.
 * @author Guy Petruschka
 */
public class CharsCommand implements Command {

	// Printed after each char.
	private static final String CHAR_SEPARATOR = " ";

	// The charset to print. Asked on every run, since other commands change it.
	private final SubImgCharMatcher charMatcher;

	/**
	 * Constructs the command.
	 * @param charMatcher The matcher whose charset the command prints.
	 */
	public CharsCommand(SubImgCharMatcher charMatcher) {
		this.charMatcher = charMatcher;
	}

	/**
	 * Prints the charset in one line, sorted by ASCII value, with a space after each char.
	 * Prints nothing if the charset is empty.
	 * This command cannot fail, so it does not throw CommandException.
	 * @param args Ignored.
	 */
	@Override
	public void execute(String[] args) {
		char[] charset = charMatcher.getCharset();
		if (charset.length == 0) {
			return;
		}
		StringBuilder line = new StringBuilder();
		for (char c : charset) {
			line.append(c).append(CHAR_SEPARATOR);
		}
		System.out.println(line);
	}
}
