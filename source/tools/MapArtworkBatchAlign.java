import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

public final class MapArtworkBatchAlign {
    private static final int TILE_SIZE = 16;
    private static final int MAX_CELLS = 127;
    private static final Pattern FILE_NAME =
            Pattern.compile("^(\\d+).*?\\((\\d+)x(\\d+)\\s*o\\)", Pattern.CASE_INSENSITIVE);

    private static final class Artwork {
        final File source;
        final int id;
        final int width;
        final int height;

        Artwork(File source, int id, int width, int height) {
            this.source = source;
            this.id = id;
            this.width = width;
            this.height = height;
        }
    }

    private MapArtworkBatchAlign() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 4) {
            throw new IllegalArgumentException(
                    "Usage: MapArtworkBatchAlign <sourceDir> <referenceDir> <outputDir> <alignmentProperties>");
        }

        File sourceDir = new File(args[0]);
        File referenceDir = new File(args[1]);
        File outputDir = new File(args[2]);
        File alignmentFile = new File(args[3]);
        if (!sourceDir.isDirectory()) throw new IOException("Artwork source directory not found: " + sourceDir);
        if (!referenceDir.isDirectory()) throw new IOException("Map reference directory not found: " + referenceDir);
        if (!alignmentFile.isFile()) throw new IOException("Alignment properties not found: " + alignmentFile);
        if (!outputDir.exists() && !outputDir.mkdirs()) throw new IOException("Cannot create output directory: " + outputDir);
        File[] existing = outputDir.listFiles();
        if (existing == null) throw new IOException("Cannot list output directory: " + outputDir);
        if (existing.length != 0) throw new IOException("Output directory must be empty: " + outputDir);

        Properties transforms = new Properties();
        InputStreamReader reader = new InputStreamReader(new FileInputStream(alignmentFile), StandardCharsets.UTF_8);
        try {
            transforms.load(reader);
        } finally {
            reader.close();
        }

        List<File> files = new ArrayList<File>();
        collectFiles(sourceDir, files);
        Collections.sort(files, new Comparator<File>() {
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });

        List<Artwork> artworks = new ArrayList<Artwork>();
        List<Integer> seenIds = new ArrayList<Integer>();
        for (File file : files) {
            Matcher matcher = FILE_NAME.matcher(file.getName());
            if (!matcher.find()) continue;
            int id = Integer.parseInt(matcher.group(1));
            int width = Integer.parseInt(matcher.group(2));
            int height = Integer.parseInt(matcher.group(3));
            if (width <= 0 || height <= 0 || width > MAX_CELLS || height > MAX_CELLS) {
                throw new IOException("Invalid source grid in filename: " + file.getName());
            }
            if (seenIds.contains(Integer.valueOf(id))) throw new IOException("Duplicate map artwork ID: " + id);
            seenIds.add(Integer.valueOf(id));
            artworks.add(new Artwork(file, id, width, height));
        }
        if (artworks.isEmpty()) throw new IOException("No map artwork filenames matched the expected ID and grid format.");

        StringBuilder ids = new StringBuilder(",");
        Set<String> appliedTransforms = new HashSet<String>();
        int alignedCount = 0;
        int fallbackCount = 0;
        for (Artwork artwork : artworks) {
            String value = transforms.getProperty(Integer.toString(artwork.id));
            if (value == null || value.trim().length() == 0) {
                System.out.println(artwork.id + ": no validated transform; using legacy tile renderer");
                fallbackCount++;
                continue;
            }

            appliedTransforms.add(Integer.toString(artwork.id));
            double[] matrix = parseTransform(artwork.id, value);
            File referenceFile = new File(referenceDir, artwork.id + ".png");
            if (!referenceFile.isFile()) throw new IOException("Missing map reference image: " + referenceFile);
            BufferedImage source = ImageIO.read(artwork.source);
            BufferedImage reference = ImageIO.read(referenceFile);
            if (source == null) throw new IOException("Unsupported artwork image: " + artwork.source);
            if (reference == null) throw new IOException("Unsupported reference image: " + referenceFile);

            int expectedWidth = artwork.width * TILE_SIZE;
            int expectedHeight = artwork.height * TILE_SIZE;
            if (reference.getWidth() != expectedWidth || reference.getHeight() != expectedHeight) {
                throw new IOException("Map " + artwork.id + " grid/reference mismatch: expected "
                        + expectedWidth + "x" + expectedHeight + ", found "
                        + reference.getWidth() + "x" + reference.getHeight());
            }

            AffineTransform transform = new AffineTransform(
                    matrix[0], matrix[3], matrix[1], matrix[4], matrix[2], matrix[5]);
            BufferedImage aligned = new BufferedImage(expectedWidth, expectedHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = aligned.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                graphics.drawImage(reference, 0, 0, null);
                graphics.drawImage(source, transform, null);
            } finally {
                graphics.dispose();
            }

            File output = new File(outputDir, artwork.id + ".png");
            FileOutputStream stream = new FileOutputStream(output);
            try {
                if (!ImageIO.write(aligned, "png", stream)) throw new IOException("No PNG ImageIO writer available.");
            } finally {
                stream.close();
            }
            ids.append(artwork.id).append(',');
            alignedCount++;
            System.out.println(artwork.id + ": registered " + source.getWidth() + "x" + source.getHeight()
                    + " -> " + expectedWidth + "x" + expectedHeight + " (" + output.length() + " bytes)");
        }

        for (String id : transforms.stringPropertyNames()) {
            if (!appliedTransforms.contains(id)) {
                throw new IOException("Alignment transform has no matching source artwork: " + id);
            }
        }
        writeText(new File(outputDir, "ids.txt"), ids.toString());
        System.out.println("Generated " + alignedCount + " aligned map backgrounds; "
                + fallbackCount + " maps remain on the legacy tile renderer.");
    }

    private static double[] parseTransform(int id, String value) throws IOException {
        String[] parts = value.split(",");
        if (parts.length != 6) throw new IOException("Map " + id + " must have six affine values: " + value);
        double[] matrix = new double[6];
        try {
            for (int i = 0; i < parts.length; i++) {
                matrix[i] = Double.parseDouble(parts[i].trim());
                if (Double.isNaN(matrix[i]) || Double.isInfinite(matrix[i])) {
                    throw new NumberFormatException("non-finite value");
                }
            }
        } catch (NumberFormatException e) {
            throw new IOException("Invalid affine transform for map " + id + ": " + value, e);
        }

        double determinant = matrix[0] * matrix[4] - matrix[1] * matrix[3];
        double scaleX = Math.sqrt(matrix[0] * matrix[0] + matrix[3] * matrix[3]);
        double scaleY = Math.sqrt(matrix[1] * matrix[1] + matrix[4] * matrix[4]);
        double normalizedDot = (matrix[0] * matrix[1] + matrix[3] * matrix[4]) / (scaleX * scaleY);
        double rotation = Math.abs(Math.toDegrees(Math.atan2(matrix[3], matrix[0])));
        if (determinant <= 0 || scaleX < 0.25 || scaleX > 1.6 || scaleY < 0.25 || scaleY > 1.6
                || Math.abs(normalizedDot) > 0.02 || rotation > 1.0) {
            throw new IOException("Unsafe affine transform for map " + id + ": " + value);
        }
        return matrix;
    }

    private static void collectFiles(File directory, List<File> files) throws IOException {
        File[] children = directory.listFiles();
        if (children == null) throw new IOException("Cannot list artwork directory: " + directory);
        for (File child : children) {
            if (child.isDirectory()) collectFiles(child, files);
            else if (child.getName().toLowerCase().matches(".*\\.(png|jpe?g)$")) files.add(child);
        }
    }

    private static void writeText(File output, String text) throws IOException {
        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(output), StandardCharsets.US_ASCII));
        try {
            writer.write(text);
        } finally {
            writer.close();
        }
    }
}
