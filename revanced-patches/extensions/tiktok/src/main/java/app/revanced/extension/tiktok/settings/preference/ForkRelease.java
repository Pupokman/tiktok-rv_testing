package app.revanced.extension.tiktok.settings.preference;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ForkRelease {
    static final String REPO = "Pupokman/tiktok-rv_testing";
    static final String URL = "https://github.com/" + REPO;
    static final String TAG = "local"; // Replaced by the release workflow before compilation.
    private static final Pattern FORMAT = Pattern.compile("v([0-9]+)\\.([0-9]+)\\.([0-9]+)-fixed\\.([0-9]+)");

    static boolean newer(String remote, String installed) {
        Matcher left = FORMAT.matcher(remote);
        Matcher right = FORMAT.matcher(installed);
        if (!left.matches() || !right.matches()) throw new IllegalArgumentException("Unknown release tag");
        for (int i = 1; i <= 4; i++) {
            int a = Integer.parseInt(left.group(i));
            int b = Integer.parseInt(right.group(i));
            if (a != b) return a > b;
        }
        return false;
    }

    private ForkRelease() {}
}
