
package com.liquidglass.launcher.launcher

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

class AppDragController(
    private val adapter: AppAdapter
) : ItemTouchHelper.SimpleCallback(
    ItemTouchHelper.UP or
        ItemTouchHelper.DOWN or
        ItemTouchHelper.LEFT or
        ItemTouchHelper.RIGHT,
    0
) {

    override fun isLongPressDragEnabled() = true

    override fun isItemViewSwipeEnabled() = false

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {

        adapter.moveItem(
            viewHolder.bindingAdapterPosition,
            target.bindingAdapterPosition
        )

        return true
    }

    override fun onSwiped(
        viewHolder: RecyclerView.ViewHolder,
        direction: Int
    ) {
        // Swipe actions are intentionally disabled.
    }

    override fun onSelectedChanged(
        viewHolder: RecyclerView.ViewHolder?,
        actionState: Int
    ) {

        super.onSelectedChanged(viewHolder, actionState)

        if (actionState == ItemTouchHelper.ACTION_STATE_DRAG &&
            viewHolder != null
        ) {
            viewHolder.itemView.performHapticFeedback(
                HapticFeedbackConstants.LONG_PRESS
            )

            viewHolder.itemView.animate()
                .scaleX(1.08f)
                .scaleY(1.08f)
                .setDuration(130)
                .start()
        }
    }

    override fun clearView(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ) {

        super.clearView(recyclerView, viewHolder)

        viewHolder.itemView.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(160)
            .start()
    }
}
