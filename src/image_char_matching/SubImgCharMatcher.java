package image_char_matching;

import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Matches an ASCII char to a sub-image with a given brightness.
 * The matcher holds a set of chars, and for a given brightness value returns the char from the set
 * whose normalized brightness is the closest to it.
 * @author Guy Petruschka
 */
public class SubImgCharMatcher {

	// The chars currently in the set (ordered by ASCII value) -> their raw (not normalized)
	// brightness.
	private final TreeMap<Character, Double> charToBrightness;

	// Raw brightness -> all chars currently in the set with that brightness (ordered by ASCII
	// value).
	private final TreeMap<Double, TreeSet<Character>> brightnessToChars;

	/**
	 * Constructs a matcher that uses the given chars.
	 * @param charset The ASCII chars to be used by the algorithm.
	 */
	public SubImgCharMatcher(char[] charset) {
		charToBrightness = new TreeMap<>();
		brightnessToChars = new TreeMap<>();
		for (char c : charset) {
			insertChar(c);
		}
	}

	/**
	 * Returns the char from the set whose brightness is the closest to the given brightness.
	 * If several chars are equally close, the one with the lowest ASCII value is returned.
	 * Notice that
	 * Assumes the set contains at least two chars with different brightness.
	 * @param brightness A normalized sub-image brightness value, between 0 and 1.
	 * @return The char from the set with the closest brightness.
	 */
	public char getCharByImageBrightness(double brightness) {
		double rawBrightness = denormalizeBrightness(brightness);
		Double lowerBrightness = brightnessToChars.floorKey(rawBrightness);
		Double upperBrightness = brightnessToChars.ceilingKey(rawBrightness);
		if (lowerBrightness == null) {
			return lowestCharAt(upperBrightness);
		}
		if (upperBrightness == null) {
			return lowestCharAt(lowerBrightness);
		}
		double distanceToLower = Math.abs(brightness - normalizeBrightness(lowerBrightness));
		double distanceToUpper = Math.abs(brightness - normalizeBrightness(upperBrightness));
		char lowerChar = lowestCharAt(lowerBrightness);
		char upperChar = lowestCharAt(upperBrightness);
		if (distanceToLower < distanceToUpper) {
			return lowerChar;
		}
		if (distanceToUpper < distanceToLower) {
			return upperChar;
		}
		return (char) Math.min(lowerChar, upperChar);
	}

	/**
	 * Adds a char to the set. Adding a char that is already in the set does nothing.
	 * @param c The char to add.
	 */
	public void addChar(char c) {
		insertChar(c);
	}

	/**
	 * Removes a char from the set. Removing a char that is not in the set does nothing.
	 * @param c The char to remove.
	 */
	public void removeChar(char c) {
		Double brightness = charToBrightness.remove(c);
		if (brightness == null) {
			return;
		}
		TreeSet<Character> charsWithThisBrightness = brightnessToChars.get(brightness);
		charsWithThisBrightness.remove(c);
		if (charsWithThisBrightness.isEmpty()) {
			brightnessToChars.remove(brightness);
		}
	}

	/**
	 * Returns the chars currently in the set, sorted by ASCII value.
	 * The returned array is a copy, so changing it does not affect the matcher.
	 * @return The chars in the set, sorted by ASCII value.
	 */
	public char[] getCharset() {
		char[] charSetCopy = new char[charToBrightness.size()];
		int index = 0;
		for (char c : charToBrightness.keySet()) {
			charSetCopy[index] = c;
			index++;
		}
		return charSetCopy;
	}

	/*
	 * Inserts a char into the set, unless it is already there.
	 * Used by the constructor instead of addChar, so the constructor never calls an
	 * overridable method.
	 */
	private void insertChar(char c) {
		if (charToBrightness.containsKey(c)) {
			return;
		}
		double brightness = computeCharBrightness(c);
		charToBrightness.put(c, brightness);
		brightnessToChars.computeIfAbsent(brightness, key -> new TreeSet<>()).add(c);
	}

	/*
	 * Returns the raw brightness of a char: the fraction of white (true) pixels in its
	 * rendered boolean array, a value between 0 and 1.
	 */
	private static double computeCharBrightness(char c) {
		boolean[][] charPixels = CharConverter.convertToBoolArray(c);
		int totalCells = charPixels.length * charPixels[0].length;
		int trueCellsCount = 0;
		for (boolean[] row : charPixels) {
			for (boolean pixel : row) {
				if (pixel) {
					trueCellsCount++;
				}
			}
		}
		return (double) trueCellsCount / totalCells;
	}

	/*
	 * Linearly stretches a raw brightness according to the min and max raw brightness in the set.
	 * Assumes the set has at least two chars with different brightness, so the denominator is not 0.
	 */
	private double normalizeBrightness(double rawBrightness) {
		double minBrightness = brightnessToChars.firstKey();
		double maxBrightness = brightnessToChars.lastKey();
		return (rawBrightness - minBrightness) / (maxBrightness - minBrightness);
	}

	/*
	 * Converts a brightness in the normalized scale back to the raw scale of the set.
	 * The inverse of normalizeBrightness.
	 */
	private double denormalizeBrightness(double normalizedBrightness) {
		double minBrightness = brightnessToChars.firstKey();
		double maxBrightness = brightnessToChars.lastKey();
		return normalizedBrightness * (maxBrightness - minBrightness) + minBrightness;
	}

	/*
	 * Returns the lowest-ASCII char among the chars with the given raw brightness.
	 */
	private char lowestCharAt(double rawBrightness) {
		return brightnessToChars.get(rawBrightness).first();
	}
}
