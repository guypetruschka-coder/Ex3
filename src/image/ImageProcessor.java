package image;

import java.awt.Color;

/**
 * Image processing operations: padding an image, splitting it into square sub-images,
 * and computing an image's brightness.
 * @author Guy Petruschka
 */
public class ImageProcessor {

	// Weights for converting a color to gray.
	private static final double RED_WEIGHT = 0.2126;
	private static final double GREEN_WEIGHT = 0.7152;
	private static final double BLUE_WEIGHT = 0.0722;

	// The maximal value of a color component.
	private static final int MAX_RGB_VALUE = 255;

	// The padding of each dimension is split equally between its two opposite sides.
	private static final int SIDES_PER_DIMENSION = 2;

	// Not meant to be instantiated: all methods are static.
	private ImageProcessor() {
	}

	/**
	 * Returns a copy of the image, padded symmetrically with white pixels so its width and
	 * height are the smallest powers of 2 that are at least the original ones.
	 * The given image is not changed.
	 * @param image The image to pad. Its width and height are assumed to be even.
	 * @return The padded image.
	 */
	public static Image pad(Image image) {
		int heightWithPadding = nextPowerOfTwo(image.getHeight());
		int topPad = (heightWithPadding - image.getHeight()) / SIDES_PER_DIMENSION;

		int widthWithPadding = nextPowerOfTwo(image.getWidth());
		int leftPad = (widthWithPadding - image.getWidth()) / SIDES_PER_DIMENSION;

		// Starting before the image's first row and column leaves white margins on the top and
		// left, and ending after its last row and column leaves them on the bottom and right.
		return copyRegion(image, -topPad, -leftPad, heightWithPadding, widthWithPadding);
	}

	/**
	 * Splits the image into equal square sub-images that together cover it without overlapping.
	 * @param image The image to split. Its width and height must be powers of 2.
	 * @param subImagesInRow The number of sub-images in each row: a power of 2, at most the
	 *                       image width, and small enough that the square sub-images fit the
	 *                       image height.
	 * @return The sub-images, ordered by [row][column].
	 */
	public static Image[][] splitToSubImages(Image image, int subImagesInRow) {
		int subImageSize = image.getWidth() / subImagesInRow;
		int subImagesInColumn = image.getHeight() / subImageSize;
		Image[][] subImages = new Image[subImagesInColumn][subImagesInRow];
		for (int row = 0; row < subImagesInColumn; row++) {
			for (int col = 0; col < subImagesInRow; col++) {
				subImages[row][col] = copyRegion(image, subImageSize * row, subImageSize * col,
						subImageSize, subImageSize);
			}
		}
		return subImages;
	}

	/**
	 * Computes the brightness of the image: the average gray level of its pixels.
	 * @param image The image.
	 * @return The brightness, between 0 (black) and 1 (white).
	 */
	public static double computeBrightness(Image image) {
		double brightnessSum = 0;
		for (int row = 0; row < image.getHeight(); row++) {
			for (int col = 0; col < image.getWidth(); col++) {
				brightnessSum += grayValue(image.getPixel(row, col));
			}
		}
		return brightnessSum / ((double) image.getHeight() * image.getWidth() * MAX_RGB_VALUE);
	}

	/*
	 * Copies a rectangle of the source into a new image. Pixels outside the source are white.
	 * Shared by pad and splitToSubImages, so there is only one copy loop.
	 */
	private static Image copyRegion(Image source, int startRow, int startCol, int height,
									int width) {
		Color[][] pixels = new Color[height][width];
		for (int row = 0; row < height; row++) {
			for (int col = 0; col < width; col++) {
				int sourceRow = startRow + row;
				int sourceCol = startCol + col;
				pixels[row][col] = isInsideImage(source, sourceRow, sourceCol) ?
						source.getPixel(sourceRow, sourceCol) : Color.WHITE;
			}
		}
		return new Image(pixels, width, height);
	}

	// Returns whether the given row and column are inside the image.
	private static boolean isInsideImage(Image image, int row, int col) {
		return row >= 0 && row < image.getHeight() && col >= 0 && col < image.getWidth();
	}

	// Returns the smallest power of 2 that is at least n.
	private static int nextPowerOfTwo(int n) {
		int powerOfTwo = 1;
		while (powerOfTwo < n) {
			powerOfTwo *= 2;
		}
		return powerOfTwo;
	}

	// Returns the gray value of a color, between 0 and 255.
	private static double grayValue(Color color) {
		return color.getRed() * RED_WEIGHT +
				color.getGreen() * GREEN_WEIGHT +
				color.getBlue() * BLUE_WEIGHT;
	}
}