package yousef.appleskin;

import java.util.List;
import java.util.Set;

/** The two rows of small icons under a food's name. The characters are drawn by the pack's glyph_E7.png. */
public final class FoodIcons {
    /**
     * Foods that come out of a crafting grid. Geyser sends crafting results without extra lines, and Bedrock only
     * stacks items that match exactly, so these get their icons beside the name, from the pack's language files.
     */
    private static final Set<String> CRAFTED = Set.of("bread", "cookie", "golden_apple", "golden_carrot",
        "pumpkin_pie", "dried_kelp", "honey_bottle", "mushroom_stew", "beetroot_soup", "rabbit_stew", "suspicious_stew");
    private static final Set<String> HARMFUL = Set.of("pufferfish", "chicken", "rotten_flesh", "spider_eye", "poisonous_potato");

    private FoodIcons() {}

    /** Whether adding lines to this food would stop freshly crafted ones from stacking with it. */
    public static boolean mustStayPlain(String item) {
        return CRAFTED.contains(item);
    }

    public static List<String> lines(String item, int hunger, float saturation) {
        if (hunger <= 0) {
            return List.of();
        }
        int first = HARMFUL.contains(item) ? 2 : 0;
        StringBuilder top = new StringBuilder("§r§f");
        if (hunger % 2 != 0) {
            top.append(icon(first));
        }
        top.repeat(icon(first + 1), Math.min(10, hunger / 2));
        if (saturation <= 0) {
            return List.of(top.toString());
        }
        StringBuilder bottom = new StringBuilder("§r§f");
        for (int i = Math.min(10, (int) Math.ceil(saturation / 2f)) - 1; i >= 0; i--) {
            float part = saturation / 2f - i;
            bottom.append(icon(part >= 1f ? 7 : part > .5f ? 6 : part > .25f ? 5 : 4));
        }
        return List.of(top.toString(), bottom.toString());
    }

    /** Takes the icons back out of a name, for example when the anvil's text field sends it back. */
    public static String strip(String name) {
        return name.replaceAll("\\n?(§r§f)?[\uE710-\uE717]+", "");
    }

    private static char icon(int index) {
        return (char) (0xE710 + index);
    }
}
