package app.revanced.extension.tiktok.share;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TikTokLinks {
    private static final Pattern LINK = Pattern.compile(
            "(?i)(?<![\\w:/=])https?://(?:[a-z0-9-]+\\.)*tiktok\\.com/[^\\s<>\"?#]*\\?[^\\s<>\"#]+");
    private static final Pattern TRACKING = Pattern.compile(
            "utm_[a-z0-9_]+|_r|_t|is_from_webapp|sender_device|sender_web_id|share_app_id|"
            + "share_link_id|share_iid|share_scene|social_share_type|"
            + "tt_from|ttclid|u_code|refer|referer_url");

    static String clean(String text) {
        if (text == null || text.indexOf('?') < 0) return text;
        Matcher matcher = LINK.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String url = matcher.group();
            int end = url.length();
            while (".,;:!)]}".indexOf(url.charAt(end - 1)) >= 0) end--;
            int query = url.indexOf('?');
            StringBuilder kept = new StringBuilder(url.substring(0, query));
            boolean first = true;
            for (String part : url.substring(query + 1, end).split("&", -1)) {
                int eq = part.indexOf('=');
                String key = (eq < 0 ? part : part.substring(0, eq)).toLowerCase(Locale.ROOT);
                if (TRACKING.matcher(key).matches()) continue;
                kept.append(first ? '?' : '&').append(part);
                first = false;
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement(kept + url.substring(end)));
        }
        return matcher.appendTail(result).toString();
    }

    private TikTokLinks() {}
}
