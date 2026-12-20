package app.revanced.extension.tiktok.settings.preference;

public class ForkReleaseTest {
    public static void main(String[] args) {
        String current = "v48.3.3-fixed.2";
        for (String latest : new String[]{"v48.3.3-fixed.10", "v48.3.4-fixed.1",
                "v48.10.1-fixed.1", "v49.0.0-fixed.1"}) {
            if (!ForkRelease.newer(latest, current)) throw new AssertionError(latest);
            if (ForkRelease.newer(current, latest)) throw new AssertionError(current);
        }
        if (ForkRelease.newer(current, current)) throw new AssertionError("same build");
        try {
            ForkRelease.newer("v48.3.3-fixed.3/other", current);
            throw new AssertionError("invalid tag accepted");
        } catch (IllegalArgumentException expected) {
            System.out.println("Release comparison tests passed");
        }
    }
}
