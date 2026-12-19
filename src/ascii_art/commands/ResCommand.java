package ascii_art.commands;

import ascii_art.ShellSession;

/**
 * The "res" command: shows or changes the resolution, the number of chars in each row.
 * <ul>
 *     <li>"res" shows the current resolution.</li>
 *     <li>"res up" doubles the resolution.</li>
 *     <li>"res down" halves the resolution.</li>
 * </ul>
 * After a change, or when there is no argument, the command prints the current resolution.
 * A change that would leave the bounds of the image is not made.
 * @author Guy Petruschka
 */
public class ResCommand implements Command {

	// The index of the argument that says how to change the resolution. Any later arguments are
	// ignored.
	private static final int ARG_INDEX = 0;

	// The arguments that double and halve the resolution, and the factor they use.
	private static final String UP_ARG = "up";
	private static final String DOWN_ARG = "down";
	private static final int RESOLUTION_FACTOR = 2;

	// Printed with the current resolution in place of %d, after a change or when there is no
	// argument.
	private static final String RESOLUTION_SET_FORMAT = "Resolution set to %d.";

	// Printed when the argument is neither "up" nor "down".
	private static final String INCORRECT_FORMAT_MESSAGE =
			"Did not change resolution due to incorrect format.";

	// Printed when the new resolution would be out of the image's bounds.
	private static final String EXCEEDING_BOUNDARIES_MESSAGE =
			"Did not change resolution due to exceeding boundaries.";

	// The session that holds the resolution and its bounds.
	private final ShellSession session;

	/**
	 * Constructs the command.
	 * @param session The session whose resolution the command shows and changes.
	 */
	public ResCommand(ShellSession session) {
		this.session = session;
	}

	/**
	 * Changes the resolution as the first argument says, if there is one, and prints the current
	 * resolution.
	 * @param args The words after the command's name: none, or "up" or "down" first. Any later
	 *             words are ignored.
	 * @throws CommandException if the first argument is neither "up" nor "down", or if the new
	 *                          resolution would be out of the image's bounds. In either case the
	 *                          resolution does not change.
	 */
	@Override
	public void execute(String[] args) throws CommandException {
		if (args.length > ARG_INDEX) {
			int newResolution = computeNewResolution(args[ARG_INDEX]);
			if (!session.isResolutionInBounds(newResolution)) {
				throw new CommandException(EXCEEDING_BOUNDARIES_MESSAGE);
			}
			session.setResolution(newResolution);
		}
		System.out.println(String.format(RESOLUTION_SET_FORMAT, session.getResolution()));
	}

	// Returns the resolution that the argument asks for: double the current one for "up", half of
	// it for "down".
	// Throws CommandException with INCORRECT_FORMAT_MESSAGE for any other argument.
	private int computeNewResolution(String arg) throws CommandException {
		return switch (arg) {
			case UP_ARG -> session.getResolution() * RESOLUTION_FACTOR;
			case DOWN_ARG -> session.getResolution() / RESOLUTION_FACTOR;
			default -> throw new CommandException(INCORRECT_FORMAT_MESSAGE);
		};
	}
}
