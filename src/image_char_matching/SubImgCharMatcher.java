package image_char_matching;

import java.util.HashMap;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Matches an ASCII char to a sub-image with a given brightness.
 * The matcher holds a set of chars, and for a given brightness value returns the char from the set
 * whose normalized brightness is the closest to it.
 * @author Guy Petruschka
 */
public class SubImgCharMatcher {

	// Number of pixels in the boolean array of a rendered char.
	private static final int PIXELS_PER_CHAR =
			CharConverter.DEFAULT_PIXEL_RESOLUTION * CharConverter.DEFAULT_PIXEL_RESOLUTION;

	// Raw (not normalized) brightness -> all chars in the set with that brightness, in ASCII order.
	private final TreeMap<Double, TreeSet<Character>> brightnessToChars;

	// Cache of raw brightness per char, so a char is rendered only once.
	private final HashMap<Character, Double> charToBrightness;

	/**
	 * Constructs a matcher that uses the given chars.
	 * @param charset The ASCII chars to be used by the algorithm.
	 */
	public SubImgCharMatcher(char[] charset) {
		brightnessToChars = new TreeMap<>();
		charToBrightness = new HashMap<>();
		// TODO: insert every char of charset (reuse insertChar).
	}

	/**
	 * Returns the char from the set whose brightness is the closest to the given brightness.
	 * If several chars are equally close, the one with the lowest ASCII value is returned.
	 * @param brightness A sub-image brightness value, between 0 and 1.
	 * @return The char from the set with the closest brightness.
	 */
	public char getCharByImageBrightness(double brightness) {
		// TODO: find the closest char (floorKey / ceilingKey, compare normalized distances,
		//  on a tie take the lower ASCII char).
		return ' '; // placeholder, replace
	}

	/**
	 * Adds a char to the set. Adding a char that is already in the set does nothing.
	 * @param c The char to add.
	 */
	public void addChar(char c) {
		// TODO: reuse insertChar.
	}

	/**
	 * Removes a char from the set. Removing a char that is not in the set does nothing.
	 * @param c The char to remove.
	 */
	public void removeChar(char c) {
		// TODO: remove c from its brightness set; remove the key when its set becomes empty.
	}

	/*
	 * Inserts a char into the set, unless it is already there.
	 * Shared by the constructor and addChar.
	 */
	private void insertChar(char c) {
		// TODO
	}

	/*
	 * Returns the raw brightness of a char: the fraction of white (true) pixels in its
	 * rendered boolean array, a value between 0 and 1.
	 */
	private double computeCharBrightness(char c) {
		boolean[][] charPixels = CharConverter.convertToBoolArray(c);
		// TODO: count true cells, divide by PIXELS_PER_CHAR.
		return 0; // placeholder, replace
	}

	/*
	 * Linearly stretches a raw brightness according to the min and max raw brightness in the set.
	 * Assumes the set has at least two chars with different brightness, so the denominator is not 0.
	 */
	private double normalizeBrightness(double rawBrightness) {
		// TODO: (raw - min) / (max - min), min/max from brightnessToChars.firstKey()/lastKey().
		return 0; // placeholder, replace
	}
}
