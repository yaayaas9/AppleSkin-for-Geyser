package yousef.appleskin;

/**
 * Turns food numbers into the text the resource pack reads. Uses AppleSkin's drawing rules
 * (squeek502/AppleSkin, public domain). Icon A is the rightmost drumstick.
 *
 * Text: e00 to e27 for exhaustion, then one token per icon to show:
 *   sA3 = saturation outline, pA3 = flashing saturation gained (last digit: quarter to full),
 *   fA1 = flashing hunger gained, rA1 = the same for food that can harm you (0 half, 1 full).
 */
final class HudText {
    static final String EMPTY = "e00";

    private HudText() {}

    static String build(int food, float saturation, float exhaustion, int hunger, float foodSaturation, boolean harmful) {
        StringBuilder out = new StringBuilder(96);
        float ratio = Math.min(1f, Math.max(0f, exhaustion / 4f));
        int steps = Math.round(ratio * 27);
        out.append('e').append((char) ('0' + steps / 10)).append((char) ('0' + steps % 10));
        saturation(out, 's', saturation, 0f);
        if (hunger > 0) {
            int after = Math.min(20, food + hunger);
            for (int i = Math.max(0, food / 2); i < (after + 1) / 2; i++) {
                out.append(harmful ? 'r' : 'f').append((char) ('A' + i)).append(i * 2 + 1 == after ? '0' : '1');
            }
        }
        if (hunger > 0 || foodSaturation > 0) {
            // Saturation can never end up higher than the food level
            float after = Math.min(saturation + foodSaturation, Math.min(20, food + hunger));
            if (after > saturation) {
                saturation(out, 'p', saturation, after - saturation);
            }
        }
        return out.toString();
    }

    private static void saturation(StringBuilder out, char kind, float level, float gained) {
        float after = Math.max(0f, Math.min(level + gained, 20f));
        int start = gained != 0 ? (int) Math.max(level / 2f, 0f) : 0;
        int end = (int) Math.ceil(after / 2f);
        for (int i = start; i < end; i++) {
            float part = after / 2f - i;
            char size = part >= 1f ? '3' : part > .5f ? '2' : part > .25f ? '1' : '0';
            out.append(kind).append((char) ('A' + i)).append(size);
        }
    }
}
