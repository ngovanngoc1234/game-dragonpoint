import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

public final class MapArtworkBatchResize {
    private static final int MAX_CELLS = 127;
    private static final int TILE_SIZE = 16;
    private static final Pattern FILE_NAME = Pattern.compile("^(\\d+).*?\\((\\d+)x(\\d+)\\s*o\\)", Pattern.CASE_INSENSITIVE);

    private static final class Artwork {
        final File source;
        final int id;
        final int baseWidth;
        final int baseHeight;

        Artwork(File source, int id, int baseWidth, int baseHeight) {
            this.source = source;
            this.id = id;
            this.baseWidth = baseWidth;
            this.baseHeight = baseHeight;
        }
    }

    private MapArtworkBatchResize() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 3) {
            throw new IllegalArgumentException("Usage: MapArtworkBatchResize <sourceDir> <outputDir> <expansionProperties>");
        }
        File sourceDir = new File(args[0]);
        File outputDir = new File(args[1]);
        File expansionFile = new File(args[2]);
        if (!sourceDir.isDirectory()) throw new IOException("Artwork source directory not found: " + sourceDir);
        if (!outputDir.exists() && !outputDir.mkdirs()) throw new IOException("Cannot create output directory: " + outputDir);
        if (!expansionFile.getParentFile().exists() && !expansionFile.getParentFile().mkdirs()) {
            throw new IOException("Cannot create expansion config directory: " + expansionFile.getParentFile());
        }

        List<File> files = new ArrayList<File>();
        collectFiles(sourceDir, files);
        Collections.sort(files, new Comparator<File>() {
            public int compare(File a, File b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });

        List<Artwork> artworks = new ArrayList<Artwork>();
        Set<Integer> ids = new HashSet<Integer>();
        for (File file : files) {
            Matcher matcher = FILE_NAME.matcher(file.getName());
            if (!matcher.find()) continue;
            int id = Integer.parseInt(matcher.group(1));
            int baseWidth = Integer.parseInt(matcher.group(2));
            int baseHeight = Integer.parseInt(matcher.group(3));
            if (baseWidth <= 0 || baseHeight <= 0 || baseWidth > MAX_CELLS || baseHeight > MAX_CELLS) {
                throw new IOException("Invalid source grid in filename: " + file.getName());
            }
            if (!ids.add(Integer.valueOf(id))) throw new IOException("Duplicate map artwork ID: " + id);
            BufferedImage image = ImageIO.read(file);
            if (image == null) throw new IOException("Unsupported artwork image: " + file);
            artworks.add(new Artwork(file, id, baseWidth, baseHeight));
        }
        if (artworks.isEmpty()) throw new IOException("No map artwork filenames matched the expected ID and grid format.");

        TreeMap<Integer, String> expansionRows = new TreeMap<Integer, String>();
        StringBuilder idList = new StringBuilder(",");
        for (Artwork artwork : artworks) {
            int width = artwork.baseWidth * TILE_SIZE;
            int height = artwork.baseHeight * TILE_SIZE;
            BufferedImage source = ImageIO.read(artwork.source);
            BufferedImage resized = resize(source, width, height);
            File output = new File(outputDir, artwork.id + ".png");
            writePng(resized, output);
            expansionRows.put(Integer.valueOf(artwork.id), artwork.id + "=off");
            idList.append(artwork.id).append(',');
            System.out.println(artwork.id + ": map " + artwork.baseWidth + "x" + artwork.baseHeight
                    + " cells; full-map artwork " + width + "x" + height + " px, "
                    + output.length() + " bytes");
        }

        writeIds(new File(outputDir, "ids.txt"), idList.toString());
        writeExpansionConfig(expansionFile, expansionRows);
        System.out.println("Generated " + artworks.size() + " backgrounds; expansion config: " + expansionFile);
    }

    private static void collectFiles(File directory, List<File> files) {
        File[] children = directory.listFiles();
        if (children == null) return;
        for (File child : children) {
            if (child.isDirectory()) collectFiles(child, files);
            else if (child.getName().toLowerCase().matches(".*\\.(png|jpe?g)$")) files.add(child);
        }
    }

    private static BufferedImage resize(BufferedImage source, int width, int height) {
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = result.createGraphics();
        try {
            graphics.setColor(Color.BLACK);
            graphics.fillRect(0, 0, width, height);
            Object interpolation = width <= source.getWidth() && height <= source.getHeight()
                    ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR
                    : RenderingHints.VALUE_INTERPOLATION_BICUBIC;
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.drawImage(source, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }
        return result;
    }

    private static void writePng(BufferedImage image, File output) throws IOException {
        OutputStream stream = new FileOutputStream(output);
        try {
            if (!ImageIO.write(image, "png", stream)) throw new IOException("No PNG ImageIO writer available.");
        } finally {
            stream.close();
        }
    }

    private static void writeIds(File output, String ids) throws IOException {
        writeText(output, ids, "US-ASCII");
    }

    private static void writeExpansionConfig(File output, TreeMap<Integer, String> rows) throws IOException {
        StringBuilder text = new StringBuilder();
        text.append("# Artwork is a complete map background; keep those maps at their source grid size.\n");
        text.append("# Manual values in mapexpand.properties override these settings.\n\n");
        for (String row : rows.values()) text.append(row).append('\n');
        writeText(output, text.toString(), "UTF-8");
    }

    private static void writeText(File output, String text, String charset) throws IOException {
        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(output), charset));
        try {
            writer.write(text);
        } finally {
            writer.close();
        }
    }
}
