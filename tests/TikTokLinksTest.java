package app.revanced.extension.tiktok.share;

public class TikTokLinksTest {
    private static void check(String input, String expected) {
        String actual = TikTokLinks.clean(input);
        if (!expected.equals(actual)) throw new AssertionError(input + " -> " + actual);
        if (!actual.equals(TikTokLinks.clean(actual))) throw new AssertionError("Not idempotent");
    }

    public static void main(String[] args) {
        String url = "https://www.tiktok.com/@name/video/123";
        check(url + "?_t=aa&_r=1", url);
        check(url + "?t=38&UTM_Source=x&x=a%2Bb&x=c#p", url + "?t=38&x=a%2Bb&x=c#p");
        check("Смотри " + url + "?share_link_id=5. И https://vm.tiktok.com/a/?tt_from=x!",
                "Смотри " + url + ". И https://vm.tiktok.com/a/!");
        check(url + "?token=abc$1&lang=ru", url + "?token=abc$1&lang=ru");
        for (String value : new String[]{"", "no link", url, "https://tiktok.com.example.org/?_t=x",
                "https://example.org/?url=" + url + "?_t=x", "https://example.org/?utm_source=tt"}) {
            check(value, value);
        }
        if (TikTokLinks.clean(null) != null) throw new AssertionError("null input");
        System.out.println("TikTok link tests passed");
    }
}
