package ml.docilealligator.infinityforreddit.mod69;

import android.annotation.SuppressLint;
import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceGroupAdapter;
import androidx.recyclerview.widget.RecyclerView;

import ml.docilealligator.infinityforreddit.R;
import ml.docilealligator.infinityforreddit.customtheme.CustomThemeWrapper;
import ml.docilealligator.infinityforreddit.customviews.preference.CustomFontPreferenceWithBackground;

/** Settings rows in rounded groups with small gaps, like the settings of Android 16. */
@SuppressLint("RestrictedApi")
public final class Mod69SettingsLook extends RecyclerView.ItemDecoration {
    private final int rowColor;
    private final int textColor;

    public Mod69SettingsLook(CustomThemeWrapper theme) {
        textColor = theme.getPrimaryTextColor();
        rowColor = rowColor(theme);
    }

    /** Black rows on a black page (AMOLED) would not be seen as groups, so they get a little lighter. */
    public static int rowColor(CustomThemeWrapper theme) {
        int row = theme.getFilledCardViewBackgroundColor();
        return Mod69Modern.blendsIn(row, theme.getBackgroundColor())
                ? Mod69Modern.lift(theme.getBackgroundColor(), theme.getPrimaryTextColor(), 0.1f) : row;
    }

    @Override
    public void getItemOffsets(@NonNull Rect out, @NonNull View child, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        int pos = parent.getChildAdapterPosition(child);
        if (pos == RecyclerView.NO_POSITION || !(parent.getAdapter() instanceof PreferenceGroupAdapter)) return;
        PreferenceGroupAdapter adapter = (PreferenceGroupAdapter) parent.getAdapter();
        if (pos >= adapter.getItemCount()) return;
        Preference p = adapter.getItem(pos);
        if (!isRow(p)) return;
        boolean first = pos == 0 || !isRow(adapter.getItem(pos - 1));
        boolean last = pos == adapter.getItemCount() - 1 || !isRow(adapter.getItem(pos + 1));
        int side = Mod69Modern.dp(parent.getContext(), 16);
        int gap = Mod69Modern.dp(parent.getContext(), 1);
        out.set(side, first ? (pos == 0 ? side : gap) : gap, side, last ? Mod69Modern.dp(parent.getContext(), 8) : gap);

        int key = 4 | (first ? 1 : 0) | (last ? 2 : 0);
        // rows are reused and get their plain background back in between, so look at the background itself
        Object old = child.getTag(R.id.mod69_modern);
        if (old instanceof Shape && ((Shape) old).key == key && child.getBackground() == ((Shape) old).background) return;
        android.graphics.drawable.Drawable background =
                Mod69Modern.groupRow(parent.getContext(), rowColor, textColor, first, last);
        child.setBackground(background);
        child.setTag(R.id.mod69_modern, new Shape(key, background));
    }

    private static boolean isRow(@Nullable Preference p) {
        return p != null && !(p instanceof PreferenceCategory) && !(p instanceof CustomFontPreferenceWithBackground);
    }

    private static final class Shape {
        final int key;
        final android.graphics.drawable.Drawable background;

        Shape(int key, android.graphics.drawable.Drawable background) {
            this.key = key;
            this.background = background;
        }
    }
}
