package ascii_art.commands;

import ascii_art.ShellSession;

/**
 * The "exit" command: ends the shell.
 * @author Guy Petruschka
 */
public class ExitCommand implements Command {

	// The session that this command stops.
	private final ShellSession session;

	/**
	 * Constructs the command.
	 * @param session The session that the command stops.
	 */
	public ExitCommand(ShellSession session) {
		this.session = session;
	}

	/**
	 * Stops the session, so the shell stops reading commands.
	 * This command cannot fail, so it does not throw CommandException.
	 * @param args Ignored.
	 */
	@Override
	public void execute(String[] args) {
		session.stop();
	}
}
