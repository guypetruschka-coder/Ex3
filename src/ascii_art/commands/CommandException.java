package ascii_art.commands;

/**
 * Thrown when a user's command cannot be run, for example because of an invalid format.
 * It is a checked exception: bad user input is a recoverable error outside the program's control,
 * so the shell must handle it.
 * @author Guy Petruschka
 */
public class CommandException extends Exception {

	/**
	 * Constructs an exception with the message to show the user.
	 * @param message The exact error message to print.
	 */
	public CommandException(String message) {
		super(message);
	}
}
