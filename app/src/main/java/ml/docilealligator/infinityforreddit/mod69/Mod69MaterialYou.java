package ml.docilealligator.infinityforreddit.mod69;

import android.content.Context;
import android.os.Build;

import androidx.annotation.RequiresApi;
import androidx.core.graphics.ColorUtils;

import ml.docilealligator.infinityforreddit.customtheme.CustomTheme;

/**
 * The "Material You" themes with the surfaces Android's own apps use since Material 3: bars in the colour
 * of the page, cards one step brighter, and the wallpaper's colour only on what you can press.
 */
@RequiresApi(Build.VERSION_CODES.S)
public final class Mod69MaterialYou {
    /** Raise when the colours below change, so people who already use the theme get the new ones. */
    private static final int VERSION = 1;

    private Mod69MaterialYou() {}

    /** Changes with the wallpaper colours and with {@link #VERSION}. */
    public static int sentry(Context c) {
        return c.getColor(android.R.color.system_accent1_100) ^ VERSION;
    }

    private static int mix(int a, int b, float part) {
        return ColorUtils.blendARGB(a, b, part);
    }

    public static void apply(Context c, CustomTheme light, CustomTheme dark, CustomTheme amoled) {
        int n10 = c.getColor(android.R.color.system_neutral1_10);
        int n50 = c.getColor(android.R.color.system_neutral1_50);
        int n100 = c.getColor(android.R.color.system_neutral1_100);
        int n800 = c.getColor(android.R.color.system_neutral1_800);
        int n900 = c.getColor(android.R.color.system_neutral1_900);

        int lightPage = mix(n50, n100, 0.25f);
        int lightBar = mix(n50, n100, 0.7f);
        light.colorPrimary = lightPage;
        light.colorPrimaryDark = lightPage;
        light.colorPrimaryLightTheme = c.getColor(android.R.color.system_accent1_100);
        light.colorAccent = c.getColor(android.R.color.system_accent1_600);
        light.fabIconColor = c.getColor(android.R.color.system_accent1_10);
        light.backgroundColor = lightPage;
        light.cardViewBackgroundColor = n10;
        light.filledCardViewBackgroundColor = n10;
        light.commentBackgroundColor = n10;
        light.bottomAppBarBackgroundColor = lightBar;
        light.navBarColor = lightBar;
        light.primaryTextColor = n900;
        light.secondaryTextColor = c.getColor(android.R.color.system_neutral2_700);
        light.primaryIconColor = c.getColor(android.R.color.system_accent1_600);
        light.bottomAppBarIconColor = c.getColor(android.R.color.system_neutral2_700);
        light.toolbarPrimaryTextAndIconColor = n900;
        light.toolbarSecondaryTextColor = c.getColor(android.R.color.system_neutral2_700);
        light.tabLayoutWithCollapsedCollapsingToolbarTabIndicator = c.getColor(android.R.color.system_accent1_600);
        light.tabLayoutWithCollapsedCollapsingToolbarTabBackground = lightPage;
        light.tabLayoutWithCollapsedCollapsingToolbarTextColor = n900;
        light.tabLayoutWithExpandedCollapsingToolbarTabBackground = lightPage;
        light.tabLayoutWithExpandedCollapsingToolbarTabIndicator = c.getColor(android.R.color.system_accent1_600);
        light.tabLayoutWithExpandedCollapsingToolbarTextColor = n900;
        light.dividerColor = c.getColor(android.R.color.system_neutral2_200);

        int darkCard = mix(n900, n800, 0.55f);
        int darkBar = mix(n900, n800, 0.8f);
        dark.colorPrimary = n900;
        dark.colorPrimaryDark = n900;
        dark.colorPrimaryLightTheme = c.getColor(android.R.color.system_accent1_200);
        dark.colorAccent = c.getColor(android.R.color.system_accent1_200);
        dark.buttonTextColor = c.getColor(android.R.color.system_accent1_900);
        dark.fabIconColor = c.getColor(android.R.color.system_accent1_800);
        dark.backgroundColor = n900;
        dark.cardViewBackgroundColor = darkCard;
        dark.filledCardViewBackgroundColor = darkCard;
        dark.commentBackgroundColor = darkCard;
        dark.bottomAppBarBackgroundColor = darkBar;
        dark.navBarColor = darkBar;
        dark.primaryTextColor = n100;
        dark.secondaryTextColor = c.getColor(android.R.color.system_neutral2_300);
        dark.primaryIconColor = c.getColor(android.R.color.system_accent1_200);
        dark.bottomAppBarIconColor = c.getColor(android.R.color.system_neutral2_200);
        dark.toolbarPrimaryTextAndIconColor = n100;
        dark.toolbarSecondaryTextColor = c.getColor(android.R.color.system_neutral2_300);
        dark.tabLayoutWithCollapsedCollapsingToolbarTabIndicator = c.getColor(android.R.color.system_accent1_200);
        dark.tabLayoutWithCollapsedCollapsingToolbarTabBackground = n900;
        dark.tabLayoutWithCollapsedCollapsingToolbarTextColor = n100;
        dark.tabLayoutWithExpandedCollapsingToolbarTabBackground = n900;
        dark.tabLayoutWithExpandedCollapsingToolbarTabIndicator = c.getColor(android.R.color.system_accent1_200);
        dark.tabLayoutWithExpandedCollapsingToolbarTextColor = n100;
        dark.dividerColor = c.getColor(android.R.color.system_neutral2_700);

        // AMOLED stays really black; only the coloured parts follow the wallpaper
        amoled.colorPrimaryLightTheme = c.getColor(android.R.color.system_accent1_200);
        amoled.colorAccent = c.getColor(android.R.color.system_accent1_200);
        amoled.buttonTextColor = c.getColor(android.R.color.system_accent1_900);
        amoled.fabIconColor = c.getColor(android.R.color.system_accent1_800);
        amoled.primaryIconColor = c.getColor(android.R.color.system_accent1_200);
        amoled.tabLayoutWithCollapsedCollapsingToolbarTabIndicator = c.getColor(android.R.color.system_accent1_200);
        amoled.tabLayoutWithExpandedCollapsingToolbarTabIndicator = c.getColor(android.R.color.system_accent1_200);
    }
}
