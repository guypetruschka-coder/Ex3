package ascii_art.commands;

import ascii_art.AsciiArtAlgorithm;
import ascii_art.ShellSession;
import image.SubImageBrightnessCache;
import image_char_matching.SubImgCharMatcher;

/**
 * The "asciiArt" command: runs the ASCII art algorithm with the current charset and resolution,
 * and writes the result to the current output.
 * @author Guy Petruschka
 */
public class AsciiArtCommand implements Command {

	// The smallest charset that the algorithm can run with.
	private static final int MIN_CHARSET_SIZE = 2;

	// Printed when the charset has fewer chars than MIN_CHARSET_SIZE.
	private static final String CHARSET_TOO_SMALL_MESSAGE = "Did not execute. Charset is too small.";

	// The current charset, and the matching of a brightness to a char.
	private final SubImgCharMatcher charMatcher;

	// The brightness of the image's sub-images, kept between runs.
	private final SubImageBrightnessCache brightnessCache;

	// The session that holds the current resolution and output.
	private final ShellSession session;

	/**
	 * Constructs the command.
	 * @param charMatcher The matcher with the charset that the algorithm uses.
	 * @param brightnessCache The brightness of the sub-images of the padded image.
	 * @param session The session with the resolution and the output that the command uses.
	 */
	public AsciiArtCommand(SubImgCharMatcher charMatcher, SubImageBrightnessCache brightnessCache,
						   ShellSession session) {
		this.charMatcher = charMatcher;
		this.brightnessCache = brightnessCache;
		this.session = session;
	}

	/**
	 * Runs the algorithm with the current charset and resolution, and writes the result to the
	 * current output.
	 * @param args Ignored.
	 * @throws CommandException if the charset has fewer than 2 chars. Nothing is run in this case.
	 */
	@Override
	public void execute(String[] args) throws CommandException {
		if (charMatcher.getCharset().length < MIN_CHARSET_SIZE) {
			throw new CommandException(CHARSET_TOO_SMALL_MESSAGE);
		}
		AsciiArtAlgorithm asciiArtAlgorithm = new AsciiArtAlgorithm(brightnessCache,
				session.getResolution(), charMatcher);
		session.getOutput().out(asciiArtAlgorithm.run());
	}
}
