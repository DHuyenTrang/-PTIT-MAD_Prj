package com.n3t.mobile.ui.routing.adapter
import androidx.recyclerview.widget.RecyclerView
/** Mo ta vai tro cua ItemWaypointAdapter trong module hien tai. */
class ItemWaypointAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    /** Xu ly nghiep vu cua ham onCreateViewHolder. */
    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): RecyclerView.ViewHolder = object : RecyclerView.ViewHolder(android.view.View(parent.context)) {}
    /** Xu ly nghiep vu cua ham onBindViewHolder. */
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {}
    /** Xu ly nghiep vu cua ham getItemCount. */
    override fun getItemCount(): Int = 0
}
