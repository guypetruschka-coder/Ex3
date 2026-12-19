package ascii_art;

import ascii_art.commands.AddCommand;
import ascii_art.commands.AsciiArtCommand;
import ascii_art.commands.CharsCommand;
import ascii_art.commands.Command;
import ascii_art.commands.CommandException;
import ascii_art.commands.ExitCommand;
import ascii_art.commands.OutputCommand;
import ascii_art.commands.RemoveCommand;
import ascii_art.commands.ResCommand;
import ascii_output.ConsoleAsciiOutput;
import image.Image;
import image.ImageProcessor;
import image.SubImageBrightnessCache;
import image_char_matching.SubImgCharMatcher;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * The user interface of the ASCII art program: reads commands from the user and runs them.
 * Every command is a separate {@link Command} class, registered under its name in one place, so
 * adding a command does not change the loop that reads and runs the commands.
 * @author Guy Petruschka
 */
public class Shell {

	// The index of the image path among the program's arguments.
	private static final int IMAGE_PATH_ARG_INDEX = 0;

	// Printed before reading each command.
	private static final String PROMPT = ">>> ";

	// Separates the words of a command line: one or more whitespace characters.
	private static final String WORD_SEPARATOR = "\\s+";

	// The indices, among the words of a command line, of the command's name and of its first
	// argument. The arguments follow the name.
	private static final int COMMAND_NAME_INDEX = 0;
	private static final int FIRST_ARG_INDEX = COMMAND_NAME_INDEX + 1;

	// The settings that the program starts with (§2.3, §2.6.5, §2.7). The output starts as the
	// console.
	private static final String DEFAULT_CHARSET = "0123456789";
	private static final int DEFAULT_RESOLUTION = 2;

	// Printed when no command has the name that the user typed.
	private static final String INCORRECT_COMMAND_MESSAGE = "Did not execute due to incorrect command.";

	// The names that the user types to run the commands.
	private static final String EXIT_COMMAND_NAME = "exit";
	private static final String CHARS_COMMAND_NAME = "chars";
	private static final String ADD_COMMAND_NAME = "add";
	private static final String REMOVE_COMMAND_NAME = "remove";
	private static final String RES_COMMAND_NAME = "res";
	private static final String OUTPUT_COMMAND_NAME = "output";
	private static final String ASCII_ART_COMMAND_NAME = "asciiArt";

	/**
	 * Constructs a shell.
	 * Everything the shell works on depends on the image, which run receives, so it is created
	 * there.
	 */
	public Shell() {
	}

	/**
	 * Runs the shell on an image: reads commands from the user and runs them until the user exits.
	 * An error in a command prints its message and the shell goes on to the next command.
	 * If the image cannot be read, the method returns at once and the program ends.
	 * @param imageName The path of the image file.
	 */
	public void run(String imageName) {
		Image image;
		try {
			image = new Image(imageName);
		} catch (IOException e) {
			return; // A problem with the image ends the program (§2.1).
		}
		Image paddedImage = ImageProcessor.pad(image);

		SubImgCharMatcher charMatcher = new SubImgCharMatcher(DEFAULT_CHARSET.toCharArray());
		SubImageBrightnessCache brightnessCache = new SubImageBrightnessCache(paddedImage);
		ShellSession session = new ShellSession(paddedImage.getWidth(), paddedImage.getHeight(),
				DEFAULT_RESOLUTION, new ConsoleAsciiOutput());
		Map<String, Command> commands = createCommands(charMatcher, brightnessCache, session);

		while (session.isRunning()) {
			System.out.print(PROMPT);
			try {
				executeLine(KeyboardInput.readLine(), commands);
			} catch (CommandException e) {
				System.out.println(e.getMessage());
			}
		}
	}

	/**
	 * Runs the program on the image whose path is the program's only argument.
	 * @param args The program's arguments: the path of the image.
	 */
	public static void main(String[] args) {
		new Shell().run(args[IMAGE_PATH_ARG_INDEX]);
	}

	// Creates the commands that the user can run, mapped by the names the user types to run them.
	// Each command gets only the shared objects that it uses. This is the only place that knows
	// all the commands: adding a command means writing its class and adding one entry here.
	private static Map<String, Command> createCommands(SubImgCharMatcher charMatcher,
													   SubImageBrightnessCache brightnessCache,
													   ShellSession session) {
		Map<String, Command> commands = new HashMap<>();
		commands.put(EXIT_COMMAND_NAME, new ExitCommand(session));
		commands.put(CHARS_COMMAND_NAME, new CharsCommand(charMatcher));
		commands.put(ADD_COMMAND_NAME, new AddCommand(charMatcher));
		commands.put(REMOVE_COMMAND_NAME, new RemoveCommand(charMatcher));
		commands.put(RES_COMMAND_NAME, new ResCommand(session));
		commands.put(OUTPUT_COMMAND_NAME, new OutputCommand(session));
		commands.put(ASCII_ART_COMMAND_NAME, new AsciiArtCommand(charMatcher, brightnessCache,
				session));
		return commands;
	}

	// Runs one line that the user typed. Its first word is the name of the command, and the other
	// words are the command's arguments.
	// Throws CommandException if no command has that name, or if the command fails.
	private static void executeLine(String line, Map<String, Command> commands)
			throws CommandException {
		String[] words = line.split(WORD_SEPARATOR);
		Command command = commands.get(words[COMMAND_NAME_INDEX]);
		if (command == null) {
			throw new CommandException(INCORRECT_COMMAND_MESSAGE);
		}
		command.execute(Arrays.copyOfRange(words, FIRST_ARG_INDEX, words.length));
	}
}
