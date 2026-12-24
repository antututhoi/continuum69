package ml.docilealligator.infinityforreddit.mod69;

import android.animation.AnimatorInflater;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.ColorUtils;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.tabs.TabLayout;
import com.libRG.CustomTextView;

import java.util.ArrayList;
import java.util.List;

import ml.docilealligator.infinityforreddit.R;

/**
 * The "Modern look" of the 69 mod, after Android 16's Material 3 Expressive style: big round cards without
 * shadows, buttons in soft pills, groups of connected buttons and rows with small gaps between them.
 *
 * All soft colours are mixed from the theme's own text and background colour, so every theme
 * (also a self-made one) keeps working.
 */
public final class Mod69Modern {
    private static final float CARD_RADIUS = 28;
    private static final float PILL_RADIUS = 20;
    private static final float INNER_RADIUS = 6;
    private static final float GROUP_RADIUS = 22;
    private static final float GROUP_INNER_RADIUS = 5;

    private Mod69Modern() {}

    public static boolean on(Context c) {
        return PreferenceManager.getDefaultSharedPreferences(c).getBoolean(Mod69Prefs.MODERN_LOOK, true);
    }

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics()));
    }

    /** The soft colour behind buttons: a little of the text colour, see-through so read posts work too. */
    @ColorInt
    public static int soft(@ColorInt int textColor) {
        boolean lightText = ColorUtils.calculateLuminance(textColor | 0xFF000000) > 0.5;
        return ColorUtils.setAlphaComponent(textColor, lightText ? 0x1C : 0x12);
    }

    /** {@code background} with a little of {@code textColor} mixed in, not see-through. */
    @ColorInt
    public static int lift(@ColorInt int background, @ColorInt int textColor, float amount) {
        // rounding can leave 254 of 255, which the contrast check refuses
        return ColorUtils.blendARGB(background | 0xFF000000, textColor | 0xFF000000, amount) | 0xFF000000;
    }

    /** True when a surface of the one colour can hardly be seen on the other. */
    static boolean blendsIn(@ColorInt int a, @ColorInt int b) {
        return ColorUtils.calculateContrast(a | 0xFF000000, b | 0xFF000000) < 1.04;
    }

    // ---- shapes -----------------------------------------------------------------------------------

    private static GradientDrawable round(@ColorInt int color, float[] radii) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadii(radii);
        return d;
    }

    /** One part of a connected group: round outside, small corners inside, fully round while pressed. */
    static Drawable segment(Context c, @ColorInt int color, @ColorInt int rippleFrom, boolean roundStart, boolean roundEnd,
                            boolean vertical, float outerDp, float innerDp, boolean morph) {
        float o = dp(c, outerDp);
        float i = dp(c, innerDp);
        boolean rtl = c.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        float tl;
        float tr;
        float br;
        float bl;
        if (vertical) {
            tl = tr = roundStart ? o : i;
            bl = br = roundEnd ? o : i;
        } else {
            boolean left = rtl ? roundEnd : roundStart;
            boolean right = rtl ? roundStart : roundEnd;
            tl = bl = left ? o : i;
            tr = br = right ? o : i;
        }
        float[] radii = {tl, tl, tr, tr, br, br, bl, bl};
        float[] full = {o, o, o, o, o, o, o, o};
        Drawable content;
        if (morph) {
            StateListDrawable s = new StateListDrawable();
            s.setEnterFadeDuration(90);
            s.setExitFadeDuration(220);
            s.addState(new int[]{android.R.attr.state_pressed}, round(color, full));
            s.addState(new int[]{}, round(color, radii));
            content = s;
        } else {
            content = round(color, radii);
        }
        return new RippleDrawable(ColorStateList.valueOf(ColorUtils.setAlphaComponent(rippleFrom, 0x24)),
                content, round(Color.WHITE, radii));
    }

    private static void springy(View v) {
        v.setStateListAnimator(AnimatorInflater.loadStateListAnimator(v.getContext(), R.animator.mod69_press));
    }

    // ---- posts ------------------------------------------------------------------------------------

    /**
     * Shapes one item of the feed. Safe to call on every bind: the lasting parts are done once per view.
     *
     * @param card the colour of the card, {@code page} the colour behind it
     */
    public static void styleFeedItem(View item, @ColorInt int card, @ColorInt int page, @ColorInt int textColor,
                                     @Nullable ImageView icon, @Nullable TextView name, @Nullable TextView title) {
        if (item.getTag(R.id.mod69_modern) != null) return;
        item.setTag(R.id.mod69_modern, Boolean.TRUE);
        Context c = item.getContext();
        if (item instanceof MaterialCardView) {
            MaterialCardView cv = (MaterialCardView) item;
            cv.setRadius(dp(c, CARD_RADIUS));
            cv.setCardElevation(0);
            cv.setMaxCardElevation(0);
            // black on black (AMOLED) or white on white would melt together without a thin line
            if (blendsIn(card, page)) {
                cv.setStrokeWidth(Math.max(1, dp(c, 1)));
                cv.setStrokeColor(lift(card, textColor, 0.16f));
            } else {
                cv.setStrokeWidth(0);
            }
            ViewGroup.LayoutParams lp = item.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams && !(lp instanceof StaggeredGridLayoutManager.LayoutParams)) {
                ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
                if (m.getMarginStart() == 0 && m.getMarginEnd() == 0) {
                    m.setMarginStart(dp(c, 10));
                    m.setMarginEnd(dp(c, 10));
                    m.topMargin = m.bottomMargin = dp(c, 5);
                    item.setLayoutParams(m);
                }
            }
        }
        if (icon != null && icon.getParent() instanceof ConstraintLayout && icon.getLayoutParams().width == dp(c, 24)) {
            ViewGroup.LayoutParams lp = icon.getLayoutParams();
            lp.width = lp.height = dp(c, 38);
            icon.setLayoutParams(lp);
            for (View v : siblings(icon)) {
                if (v instanceof TextView && v.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
                    ConstraintLayout.LayoutParams l = (ConstraintLayout.LayoutParams) v.getLayoutParams();
                    if (l.startToEnd == icon.getId() && l.getMarginStart() == dp(c, 16)) {
                        l.setMarginStart(dp(c, 12));
                        v.setLayoutParams(l);
                    }
                }
            }
        }
        weight(name, 600);
        weight(title, 600);
        styleChips(item);
    }

    private static List<View> siblings(View v) {
        List<View> out = new ArrayList<>();
        ViewGroup p = (ViewGroup) v.getParent();
        for (int i = 0; i < p.getChildCount(); i++) out.add(p.getChildAt(i));
        return out;
    }

    private static void weight(@Nullable TextView t, int weight) {
        if (t == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            t.setTypeface(Typeface.create(t.getTypeface(), weight, false));
        } else {
            t.setTypeface(t.getTypeface(), Typeface.BOLD);
        }
    }

    /** The little labels (type, NSFW, flair, …) become pills. */
    public static void styleChips(View v) {
        if (v instanceof CustomTextView) {
            Context c = v.getContext();
            ((CustomTextView) v).mod69Pill(dp(c, 10), dp(c, 4));
        } else if (v instanceof ViewGroup && !(v instanceof androidx.recyclerview.widget.RecyclerView)) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) styleChips(g.getChildAt(i));
        }
    }

    /**
     * The two button rows of a post: votes and score in one pill, comments in another, save and share as
     * soft round buttons, and Hide / Download / Block as one connected group.
     */
    public static void stylePostButtons(@Nullable View up, @Nullable TextView score, @Nullable View down,
                                        @Nullable MaterialButton comments, @Nullable MaterialButton save,
                                        @Nullable MaterialButton share, @Nullable Mod69Ui.ActionRow row,
                                        @ColorInt int textColor) {
        if (row != null) styleRow(row, textColor);
        if (score == null || !(score.getParent() instanceof ConstraintLayout)) return;
        ConstraintLayout bar = (ConstraintLayout) score.getParent();
        if (bar.getTag(R.id.mod69_modern) != null) return;
        bar.setTag(R.id.mod69_modern, Boolean.TRUE);
        Context c = bar.getContext();
        int soft = soft(textColor);

        if (up != null && down != null && up.getParent() == bar && down.getParent() == bar) {
            ViewGroup.LayoutParams sl = score.getLayoutParams();
            if (sl.width == dp(c, 64)) {
                // small phones: the pill must not run into the save button
                boolean narrow = c.getResources().getConfiguration().screenWidthDp < 385;
                sl.width = dp(c, narrow ? 40 : 52);
                score.setLayoutParams(sl);
                if (narrow) {
                    for (View v : new View[]{up, down}) {
                        ViewGroup.LayoutParams vl = v.getLayoutParams();
                        vl.width = dp(c, 38);
                        v.setLayoutParams(vl);
                        v.setMinimumWidth(0);
                        if (v instanceof MaterialButton) ((MaterialButton) v).setMinWidth(0);
                    }
                }
            }
            // the second row lines up with the first
            if (row != null) row.row.setPadding(dp(c, 15), dp(c, 4), dp(c, 15), dp(c, 12));
            View pill = new View(c);
            pill.setId(View.generateViewId());
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(soft);
            bg.setCornerRadius(dp(c, PILL_RADIUS));
            pill.setBackground(bg);
            ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(0, dp(c, 40));
            lp.startToStart = up.getId();
            lp.endToEnd = down.getId();
            lp.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
            lp.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
            bar.addView(pill, 0, lp);
        }
        if (comments != null && comments.getParent() == bar) {
            soften(comments, soft, textColor);
            comments.setIconSize(dp(c, 20));
            comments.setIconPadding(dp(c, 6));
            comments.setPaddingRelative(dp(c, 12), comments.getPaddingTop(), dp(c, 14), comments.getPaddingBottom());
            margins(comments, 8, 0);
        }
        if (save != null && save.getParent() == bar) {
            soften(save, soft, textColor);
            save.setIconSize(dp(c, 20));
        }
        if (share != null && share.getParent() == bar) {
            soften(share, soft, textColor);
            share.setIconSize(dp(c, 20));
            margins(share, 0, 8);
        }
    }

    private static void soften(MaterialButton b, @ColorInt int soft, @ColorInt int textColor) {
        b.setBackgroundTintList(ColorStateList.valueOf(soft));
        b.setRippleColor(ColorStateList.valueOf(ColorUtils.setAlphaComponent(textColor, 0x24)));
        springy(b);
    }

    private static void margins(View v, int startDp, int endDp) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (!(lp instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
        if (startDp > 0) m.setMarginStart(dp(v.getContext(), startDp));
        if (endDp > 0) m.setMarginEnd(dp(v.getContext(), endDp));
        v.setLayoutParams(m);
    }

    /** Hide / Download / Block as one group; the corners follow which of them are shown. */
    static void styleRow(Mod69Ui.ActionRow row, @ColorInt int textColor) {
        ImageView[] all = {row.hide, row.select, row.download, row.block};
        List<ImageView> shown = new ArrayList<>();
        int mask = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i].getVisibility() == View.VISIBLE) {
                shown.add(all[i]);
                mask |= 1 << i;
            }
        }
        if (row.modernMask == mask) return;
        boolean firstTime = row.modernMask < 0;
        row.modernMask = mask;
        Context c = row.row.getContext();
        if (firstTime) row.row.setPadding(dp(c, 8), dp(c, 4), dp(c, 8), dp(c, 10));
        int soft = soft(textColor);
        for (int i = 0; i < shown.size(); i++) {
            ImageView v = shown.get(i);
            boolean first = i == 0;
            boolean last = i == shown.size() - 1;
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
            lp.height = dp(c, 40);
            lp.setMargins(dp(c, 1), 0, dp(c, 1), 0);
            v.setLayoutParams(lp);
            if (firstTime) springy(v);
            if (v == row.download) {
                row.modernPlain = () -> segment(c, soft, textColor, first, last, false, PILL_RADIUS, INNER_RADIUS, true);
                row.modernDone = () -> segment(c, 0xFFFF4500, 0xFF000000, first, last, false, PILL_RADIUS, INNER_RADIUS, true);
                row.setDownloaded(row.downloaded);
            } else {
                v.setBackground(segment(c, soft, textColor, first, last, false, PILL_RADIUS, INNER_RADIUS, true));
            }
        }
    }

    // ---- lists of rows ----------------------------------------------------------------------------

    /** The background of one row in a group of rows (settings, menus from the bottom). */
    public static Drawable groupRow(Context c, @ColorInt int color, @ColorInt int textColor, boolean first, boolean last) {
        return segment(c, color, textColor, first, last, true, GROUP_RADIUS, GROUP_INNER_RADIUS, false);
    }

    /** The menus that slide up from the bottom: big round corners and grouped rows. */
    public static void styleSheet(View sheet, View content, @ColorInt int pageColor) {
        LinearLayout list = findRows(content, 0);
        if (list == null) return;
        int text = 0;
        for (int i = 0; i < list.getChildCount(); i++) {
            if (isMenuRow(list.getChildAt(i))) {
                text = ((TextView) list.getChildAt(i)).getCurrentTextColor();
                break;
            }
        }
        Context c = sheet.getContext();
        int sheetColor = lift(pageColor, text, 0.04f);
        // the text colour of the menus follows light/dark only; a very own theme may not fit it
        if (ColorUtils.calculateContrast(text | 0xFF000000, sheetColor) < 4.5) return;
        if (sheet.getBackground() instanceof MaterialShapeDrawable) {
            MaterialShapeDrawable d = (MaterialShapeDrawable) sheet.getBackground();
            d.setFillColor(ColorStateList.valueOf(sheetColor));
            d.setShapeAppearanceModel(d.getShapeAppearanceModel().toBuilder()
                    .setTopLeftCorner(CornerFamily.ROUNDED, dp(c, 32))
                    .setTopRightCorner(CornerFamily.ROUNDED, dp(c, 32)).build());
        }
        int rowColor = lift(sheetColor, text, 0.07f);
        int textColor = text;
        shapeRows(list, rowColor, textColor);
        // rows can be shown or hidden a moment later
        list.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (b - t != ob - ot) list.post(() -> shapeRows(list, rowColor, textColor));
        });
    }

    private static boolean isMenuRow(View v) {
        return v instanceof TextView && v.isClickable() && !(v instanceof android.widget.Button)
                && !(v instanceof android.widget.EditText)
                && v.getLayoutParams().width == ViewGroup.LayoutParams.MATCH_PARENT;
    }

    @Nullable
    private static LinearLayout findRows(View v, int depth) {
        if (!(v instanceof ViewGroup) || depth > 3) return null;
        ViewGroup g = (ViewGroup) v;
        if (g instanceof LinearLayout && ((LinearLayout) g).getOrientation() == LinearLayout.VERTICAL) {
            int rows = 0;
            for (int i = 0; i < g.getChildCount(); i++) if (isMenuRow(g.getChildAt(i))) rows++;
            if (rows >= 2) return (LinearLayout) g;
        }
        for (int i = 0; i < g.getChildCount(); i++) {
            LinearLayout f = findRows(g.getChildAt(i), depth + 1);
            if (f != null) return f;
        }
        return null;
    }

    private static void shapeRows(LinearLayout list, @ColorInt int rowColor, @ColorInt int textColor) {
        Context c = list.getContext();
        List<View> visible = new ArrayList<>();
        for (int i = 0; i < list.getChildCount(); i++) {
            if (list.getChildAt(i).getVisibility() != View.GONE) visible.add(list.getChildAt(i));
        }
        for (int i = 0; i < visible.size(); i++) {
            View v = visible.get(i);
            if (!isMenuRow(v)) continue;
            boolean first = i == 0 || !isMenuRow(visible.get(i - 1));
            boolean last = i == visible.size() - 1 || !isMenuRow(visible.get(i + 1));
            int key = (first ? 1 : 0) | (last ? 2 : 0);
            Object old = v.getTag(R.id.mod69_modern);
            if (old instanceof Integer && (Integer) old == key) continue;
            v.setTag(R.id.mod69_modern, key);
            v.setBackground(groupRow(c, rowColor, textColor, first, last));
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
            lp.setMargins(dp(c, 16), first ? dp(c, 4) : dp(c, 1), dp(c, 16), last ? dp(c, 12) : dp(c, 1));
            v.setLayoutParams(lp);
            if (old == null) {
                v.setPaddingRelative(dp(c, 20), v.getPaddingTop(), dp(c, 20), v.getPaddingBottom());
                if (((TextView) v).getCompoundDrawablePadding() > dp(c, 20)) {
                    ((TextView) v).setCompoundDrawablePadding(dp(c, 20));
                }
            }
        }
    }

    // ---- bars -------------------------------------------------------------------------------------

    /** Round upper corners for the bar at the bottom. */
    public static void styleBottomBar(@Nullable View bar) {
        if (bar == null || !(bar.getBackground() instanceof MaterialShapeDrawable) || !on(bar.getContext())) return;
        MaterialShapeDrawable d = (MaterialShapeDrawable) bar.getBackground();
        float r = dp(bar.getContext(), 26);
        d.setShapeAppearanceModel(d.getShapeAppearanceModel().toBuilder()
                .setTopLeftCorner(CornerFamily.ROUNDED, r)
                .setTopRightCorner(CornerFamily.ROUNDED, r).build());
    }

    /** A short round line under the tab's name that stretches while moving. */
    public static void styleTabs(TabLayout tabs) {
        Context c = tabs.getContext();
        if (!on(c)) return;
        GradientDrawable line = new GradientDrawable();
        float r = dp(c, 4);
        line.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        line.setColor(Color.WHITE);
        line.setSize(dp(c, 24), dp(c, 4));
        tabs.setSelectedTabIndicator(line);
        tabs.setTabIndicatorFullWidth(false);
        tabs.setTabIndicatorAnimationMode(TabLayout.INDICATOR_ANIMATION_MODE_ELASTIC);
    }
}
