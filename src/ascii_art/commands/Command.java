package ascii_art.commands;

/**
 * A command that the user can run from the shell.
 * Every command is a separate class, so adding a command does not change the shell's loop.
 * @author Guy Petruschka
 */
public interface Command {

	/**
	 * Runs the command.
	 * @param args the words the user typed after the command's name; may be empty. Words the
	 *             command does not need are ignored.
	 * @throws CommandException if the arguments are invalid or the command cannot run. Its message
	 *                          is the error message to show the user.
	 */
	void execute(String[] args) throws CommandException;
}
