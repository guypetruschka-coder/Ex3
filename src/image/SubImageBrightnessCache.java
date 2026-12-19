package image;

/**
 * Provides the brightness of every sub-image of an image at a given resolution.
 * Keeps the result of the last resolution, so asking for it again does not recompute it.
 * @author Guy Petruschka
 */
public class SubImageBrightnessCache {

	// The padded image whose sub-images are measured.
	private final Image image;

	// The resolution of the cached grid: the number of sub-images in each row.
	private int cachedSubImagesInRow;

	// The brightness of the sub-images at that resolution, ordered by [row][column]. null until
	// the first request.
	private double[][] cachedBrightness;

	/**
	 * Constructs a cache for the sub-images of the given image.
	 * @param image The image, already padded so its dimensions are powers of 2.
	 */
	public SubImageBrightnessCache(Image image) {
		this.image = image;
	}

	/**
	 * Returns the brightness of each sub-image, ordered by [row][column].
	 * @param subImagesInRow The number of sub-images in each row.
	 * @return A copy of the brightness grid.
	 */
	public double[][] getBrightness(int subImagesInRow) {
		if (cachedBrightness == null || cachedSubImagesInRow != subImagesInRow) {
			cachedSubImagesInRow = subImagesInRow;
			cachedBrightness = computeBrightnessGrid(subImagesInRow);
		}

		double[][] copy = new double[cachedBrightness.length][];
		for (int row = 0; row < cachedBrightness.length; row++) {
			copy[row] = cachedBrightness[row].clone();
		}
		return copy;
	}

	// Splits the image and computes the brightness of every sub-image.
	private double[][] computeBrightnessGrid(int subImagesInRow) {
		Image[][] subImages = ImageProcessor.splitToSubImages(image, subImagesInRow);

		double[][] brightnessGrid = new double[subImages.length][subImages[0].length];
		for (int row = 0; row < brightnessGrid.length; row++) {
			for (int col = 0; col < brightnessGrid[0].length; col++) {
				brightnessGrid[row][col] = ImageProcessor.computeBrightness(subImages[row][col]);
			}
		}

		return brightnessGrid;
	}
}
