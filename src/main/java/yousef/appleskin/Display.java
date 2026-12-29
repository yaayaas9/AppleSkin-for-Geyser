package yousef.appleskin;

import java.util.regex.Pattern;
import org.geysermc.geyser.session.GeyserSession;
import yousef.hudshare.HudShare;

/** Puts one player's food numbers in the message all HUD mods share. Only touched on that player's Geyser thread. */
final class Display {
    private static final Pattern TOKEN = Pattern.compile("[a-z][0-9A-Z][0-9]");

    final GeyserSession session;
    private String last = "";
    private String tokens = "";

    Display(GeyserSession session) {
        this.session = session;
    }

    void update(String text) {
        if (!text.equals(last)) {
            last = text;
            tokens = TOKEN.matcher(text).replaceAll("u$0");
        }
        HudShare.small(session, "appleskin", text, tokens, "");
    }
}
