package ascii_art;

import ascii_output.AsciiOutput;

/**
 * The settings of one run of the shell that some commands change and others read: the resolution
 * and its bounds, the output method, and whether the shell is still running.
 * These values are replaced rather than changed in place, so they are kept in one object that the
 * shell and the commands share: a change made by one command is seen by all of them.
 * The charset and the brightness of the image are shared objects of their own, so they are not
 * kept here.
 * @author Guy Petruschka
 */
public class ShellSession {

	// The lowest resolution of any image: one sub-image in each row.
	private static final int LOWEST_RESOLUTION = 1;

	// The start of the message of the exception thrown when a resolution is out of bounds.
	private static final String OUT_OF_BOUNDS_MESSAGE = "Resolution out of bounds: ";

	// The smallest and the largest resolutions that the image supports (§2.6.6).
	private final int minResolution;
	private final int maxResolution;

	// The current resolution: the number of sub-images (chars) in each row.
	private int resolution;

	// Where the ASCII art is written: the console or an HTML file.
	private AsciiOutput output;

	// Whether the shell keeps reading commands. Becomes false when the user exits.
	private boolean running;

	/**
	 * Constructs a running session for an image, with the given initial settings.
	 * The resolution bounds are computed from the size of the image: the maximum is its width (one
	 * pixel in each sub-image), and the minimum is max(1, width / height), the lowest resolution
	 * whose square sub-images fit in the image's height.
	 * @param imageWidth The width of the padded image.
	 * @param imageHeight The height of the padded image.
	 * @param initialResolution The resolution to start with. Assumed to be within the bounds.
	 * @param initialOutput The output method to start with.
	 */
	public ShellSession(int imageWidth, int imageHeight, int initialResolution,
						AsciiOutput initialOutput) {
		this.minResolution = Math.max(LOWEST_RESOLUTION, imageWidth / imageHeight);
		this.maxResolution = imageWidth;
		this.resolution = initialResolution;
		this.output = initialOutput;
		this.running = true;
	}

	/**
	 * Returns the current resolution.
	 * @return The number of sub-images (chars) in each row.
	 */
	public int getResolution() {
		return resolution;
	}

	/**
	 * Checks whether a resolution is within the bounds that the image supports.
	 * @param resolution The resolution to check.
	 * @return true if the resolution is between the minimum and the maximum (inclusive).
	 */
	public boolean isResolutionInBounds(int resolution) {
		return resolution >= minResolution && resolution <= maxResolution;
	}

	/**
	 * Sets the current resolution.
	 * Callers should check the new value with isResolutionInBounds first.
	 * @param resolution The new resolution.
	 * @throws IllegalArgumentException if the resolution is out of bounds.
	 */
	public void setResolution(int resolution) {
		if (!isResolutionInBounds(resolution)) {
			throw new IllegalArgumentException(OUT_OF_BOUNDS_MESSAGE + resolution);
		}
		this.resolution = resolution;
	}

	/**
	 * Returns the current output method.
	 * @return Where the ASCII art is written.
	 */
	public AsciiOutput getOutput() {
		return output;
	}

	/**
	 * Sets the output method for the next runs of the algorithm.
	 * @param output Where the ASCII art will be written.
	 */
	public void setOutput(AsciiOutput output) {
		this.output = output;
	}

	/**
	 * Returns whether the shell keeps reading commands.
	 * @return true until stop is called.
	 */
	public boolean isRunning() {
		return running;
	}

	/**
	 * Stops the session, so the shell stops reading commands.
	 */
	public void stop() {
		running = false;
	}
}
