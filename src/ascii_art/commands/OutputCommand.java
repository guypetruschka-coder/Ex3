package ascii_art.commands;

import ascii_art.ShellSession;
import ascii_output.AsciiOutput;
import ascii_output.ConsoleAsciiOutput;
import ascii_output.HtmlAsciiOutput;

import java.util.HashMap;
import java.util.Map;

/**
 * The "output" command: chooses where the next runs of the algorithm write the ASCII art.
 * <ul>
 *     <li>"output console" prints it to the screen.</li>
 *     <li>"output html" writes it to the file out.html, in the font Courier New.</li>
 * </ul>
 * @author Guy Petruschka
 */
public class OutputCommand implements Command {

	// The index of the argument that names the output. Any later arguments are ignored.
	private static final int ARG_INDEX = 0;

	// The names that the user types to choose each output.
	private static final String CONSOLE_ARG = "console";
	private static final String HTML_ARG = "html";

	// The file that the HTML output writes to, in the folder that the program runs in, and its font.
	private static final String HTML_FILE_NAME = "out.html";
	private static final String HTML_FONT_NAME = "Courier New";

	// Printed when there is no argument, or when it names no output.
	private static final String INCORRECT_FORMAT_MESSAGE =
			"Did not change output method due to incorrect format.";

	// The session whose output the command sets.
	private final ShellSession session;

	// The outputs that the user can choose, mapped by the names the user types to choose them.
	private final Map<String, AsciiOutput> outputs;

	/**
	 * Constructs the command.
	 * @param session The session whose output the command sets.
	 */
	public OutputCommand(ShellSession session) {
		this.session = session;
		outputs = new HashMap<>();
		outputs.put(CONSOLE_ARG, new ConsoleAsciiOutput());
		outputs.put(HTML_ARG, new HtmlAsciiOutput(HTML_FILE_NAME, HTML_FONT_NAME));
	}

	/**
	 * Sets the output that the first argument names, for the next runs of the algorithm.
	 * @param args The words after the command's name. The first one names the output, and any
	 *             others are ignored.
	 * @throws CommandException if there is no argument, or if it names no output. The output does
	 *                          not change in either case.
	 */
	@Override
	public void execute(String[] args) throws CommandException {
		AsciiOutput output = args.length > ARG_INDEX ? outputs.get(args[ARG_INDEX]) : null;
		if (output == null) {
			throw new CommandException(INCORRECT_FORMAT_MESSAGE);
		}
		session.setOutput(output);
	}
}
