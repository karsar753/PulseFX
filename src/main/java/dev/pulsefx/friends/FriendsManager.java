package dev.pulsefx.friends;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/** Local-only friend list. Names are stored case-insensitively. */
public final class FriendsManager {

    private static final Set<String> FRIENDS = new LinkedHashSet<>();

    private FriendsManager() {
    }

    public static boolean add(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }

        return FRIENDS.add(name.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean remove(String name) {
        return name != null
                && FRIENDS.remove(name.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean isFriend(String name) {
        return name != null
                && FRIENDS.contains(name.trim().toLowerCase(Locale.ROOT));
    }

    public static Set<String> all() {
        return Collections.unmodifiableSet(FRIENDS);
    }

    public static void replaceWith(Iterable<String> names) {
        FRIENDS.clear();

        for (String name : names) {
            add(name);
        }
    }
}
