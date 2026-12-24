package ml.docilealligator.infinityforreddit.customviews;

import android.view.View;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import ml.docilealligator.infinityforreddit.activities.BaseActivity;
import ml.docilealligator.infinityforreddit.mod69.Mod69Modern;

public class LandscapeExpandedRoundedBottomSheetDialogFragment extends BottomSheetDialogFragment {
    @Override
    public void onStart() {
        super.onStart();
        View parentView = (View) requireView().getParent();
        BottomSheetBehavior.from(parentView).setState(BottomSheetBehavior.STATE_EXPANDED);
        BottomSheetBehavior.from(parentView).setSkipCollapsed(true);
        // 69 mod: grouped rows and rounder corners
        if (getActivity() instanceof BaseActivity && Mod69Modern.on(requireContext())) {
            Mod69Modern.styleSheet(parentView, requireView(), ((BaseActivity) getActivity()).customThemeWrapper.getBackgroundColor());
        }
    }
}
