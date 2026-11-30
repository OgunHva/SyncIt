package app.syncit.extension;

import android.view.View;
import android.view.ViewGroup;

/**
 * Hides the flair and awards chips under posts in the list layout.
 *
 * <p>Compact and smaller card layouts keep theirs, so only the layout the user asked about is
 * changed.
 *
 * @noinspection unused
 */
public final class HideListFlairPatch {
    /** The holder mode of the list layout. */
    private static final int LIST_MODE = 0;

    private HideListFlairPatch() {}

    /**
     * Called after a post holder has decided whether to show its flair row.
     *
     * @param mode  The holder's layout mode.
     * @param extra The chip group holding flair and awards.
     */
    public static void hideForList(int mode, ViewGroup extra) {
        if (mode == LIST_MODE && extra != null) {
            extra.setVisibility(View.GONE);
        }
    }
}
