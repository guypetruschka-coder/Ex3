package ascii_art;

import image.SubImageBrightnessCache;
import image_char_matching.SubImgCharMatcher;

/**
 * A single run of the ASCII art algorithm: replaces every sub-image of an image with the char
 * whose brightness is the closest to it.
 * A new instance is created for every run. The data that does not depend on the run (the
 * brightness of the chars and of the sub-images) is kept by the objects passed to the constructor.
 * @author Guy Petruschka
 */
public class AsciiArtAlgorithm {

	// The brightness of the image's sub-images.
	private final SubImageBrightnessCache brightnessCache;

	// The resolution of this run: the number of sub-images (chars) in each row.
	private final int subImagesInRow;

	// The charset of this run, and the matching of a brightness to a char.
	private final SubImgCharMatcher charMatcher;

	/**
	 * Constructs a run of the algorithm with the given parameters.
	 * @param brightnessCache The brightness of the sub-images of the image to convert.
	 * @param subImagesInRow The number of sub-images (chars) in each row.
	 * @param charMatcher The charset to use. It must contain at least two chars with different
	 *                    brightness.
	 */
	public AsciiArtAlgorithm(SubImageBrightnessCache brightnessCache, int subImagesInRow,
							 SubImgCharMatcher charMatcher) {
		this.brightnessCache = brightnessCache;
		this.subImagesInRow = subImagesInRow;
		this.charMatcher = charMatcher;
	}

	/**
	 * Runs the algorithm.
	 * @return The ASCII art: the char that replaces every sub-image, ordered by [row][column].
	 */
	public char[][] run() {
		double[][] brightnessGrid = brightnessCache.getBrightness(subImagesInRow);
		char[][] asciiArt = new char[brightnessGrid.length][brightnessGrid[0].length];
		for (int row = 0; row < brightnessGrid.length; row++) {
			for (int col = 0; col < brightnessGrid[0].length; col++) {
				asciiArt[row][col] = charMatcher.getCharByImageBrightness(brightnessGrid[row][col]);
			}
		}
		return asciiArt;
	}
}
