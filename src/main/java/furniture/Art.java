package furniture;

import java.awt.image.BufferedImage;
import java.util.Map;

/** Hand-drawn pixel art that upstream does not have. */
final class Art {
    private static final String[] WEATHER = {
        "ssssssssssssssssssssss", "ssyyyssssssswwwwssssss", "syyYyyssssswwwwwwwssss", "syYYYysssswwwwwwwwwsss",
        "syyYyysssggggggggggsss", "ssyyysssssrsssrsssrsss", "ssssssssssssrsssrsssss", "hhhhsssssssssssssshhhh",
        "hhhhhhhsssshhhhhhhhhhh", "HHHhhhhhhhhhhhhHHHHHhh", "bbbbbbbbbbbbbbbbbbbbbb", "bwbwwbbwwbwbbbbwwbwbbb"};
    private static final String[] MATCH = {
        "cdcddcdcdcdccdcddcdcdc", "dcdccdcddcdcdccdcdcddc", "wwwwwwwwwwwwwwwwwwwwww", "aaaAAAaaaAAwaaaAAAaaaA",
        "aafAAAaaaAAwaaaAAAwwwA", "aaRRAAaaaAAwaaaAAAwaaw", "aaRAAAaaaAwawaaAfAwaaw", "aRaRAAaaaAwawaaBBAwaaw",
        "aaaAAAakaAAwaaaABAwwwA", "aaaAAAkWkAAwaaaBABaaaA", "aaaAAAakaAAwaaaAAAaaaA", "aaaAAAaaaAAwaaaAAAaaaA"};
    private static final String[] CARTOON = {
        "nnnnnnnnnnnnnnnnnnnnnn", "nnnnwnnnnnnnnnnnnnYYnn", "nwnnnoonnnnnoonnnYYYYn", "nnnnnooonnnooonnnYYYYn",
        "nnnnnopoooooponnnnYYnn", "nnnnnooooooooonnnnnnnn", "nnwnnokkoookkonnnnnwnn", "nnnnnokkoookkonnnnnnnn",
        "nnnnnowwwkwwwonnnnnnnn", "nnnnnnowwwwwonnnnwnnnn", "vvvvvvvvvvvvvvvvvvvvvv", "VVVVVVVVVVVVVVVVVVVVVV"};
    private static final String[] TOAST = {
        "................", "................", "...cccccccccc...", "..cttttttttttc..", "..ctTtttttTttc..", "..cttttttttttc..",
        "...cttttTtttc...", "...cttttttttc...", "...ctTttttttc...", "...cttttttTtc...", "...cttttttttc...", "...cttTtttttc...",
        "...cttttttttc...", "...cccccccccc...", "................", "................"};
    private static final String[] SLICE = {
        "cccccccccccccccc", "cccccccccccccccc", "cccccccccccccccc", "cccccccccccccccc", "cccccccccccccccc", "cccccccccccccccc",
        "cccccccccccccccc", "cccccccccccccccc", "cccccccccccccccc", "ttttttttTttttttt", "tttttttttttttttt", "tttttTtttttttttt",
        "tttttttttttTtttt", "tttttttttttttttt", "tttttttttttttttt", "tttttttttttttttt"};
    private static final Map<Character, Integer> COLORS = Map.ofEntries(
        Map.entry('s', 0x6fb7e8), Map.entry('y', 0xf2c23c), Map.entry('Y', 0xffe58a), Map.entry('w', 0xf4f6f7), Map.entry('g', 0xc3ccd4),
        Map.entry('r', 0x3f76c8), Map.entry('h', 0x6fae4a), Map.entry('H', 0x4f8a38), Map.entry('b', 0x26406e), Map.entry('c', 0x8a5a2b),
        Map.entry('d', 0x5b6b8c), Map.entry('a', 0x5fa845), Map.entry('A', 0x529a3b), Map.entry('f', 0xe0a878), Map.entry('R', 0xc0392f),
        Map.entry('B', 0x3558b0), Map.entry('k', 0x2a2a2e), Map.entry('W', 0xffffff), Map.entry('n', 0x2b2a55), Map.entry('o', 0xe08a3a),
        Map.entry('p', 0xf2b9a0), Map.entry('v', 0x5a4a8c), Map.entry('V', 0x453872), Map.entry('t', 0xdca35a), Map.entry('T', 0xb97a38));

    static BufferedImage television() {
        BufferedImage image = new BufferedImage(64, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) for (int x = 0; x < 64; x++) image.setRGB(x, y, 0xff101014);
        paint(image, 0, 0, WEATHER, 22);
        paint(image, 22, 0, MATCH, 22);
        paint(image, 0, 12, CARTOON, 22);
        return image;
    }

    static BufferedImage toast() { return paint(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), 0, 0, TOAST, 16); }

    static BufferedImage slice() { return paint(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), 0, 0, SLICE, 16); }

    private static BufferedImage paint(BufferedImage image, int left, int top, String[] rows, int width) {
        for (int y = 0; y < rows.length; y++) {
            if (rows[y].length() != width) throw new IllegalStateException("row " + y + " " + rows[y]);
            for (int x = 0; x < width; x++) if (rows[y].charAt(x) != '.')
                image.setRGB(left + x, top + y, 0xff000000 | COLORS.get(rows[y].charAt(x)));
        }
        return image;
    }
}
