package com.example.laibhariuser

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class OrdersAdapter(
    private val orders: List<OrderModel>,
    private val onItemClick: (OrderModel) -> Unit,
    private val onCancelClick: (OrderModel) -> Unit
) : RecyclerView.Adapter<OrdersAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgOrder: ImageView = itemView.findViewById(R.id.imgOrder)
        val tvName: TextView = itemView.findViewById(R.id.tvOrderName)
        val tvStatus: TextView = itemView.findViewById(R.id.tvOrderStatus)
        val tvTotal: TextView = itemView.findViewById(R.id.tvOrderTotal)
        val btnCancel: Button = itemView.findViewById(R.id.btnCancelOrder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_order, parent, false)
        return OrderViewHolder(view)
    }

    override fun getItemCount(): Int = orders.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvName.text = order.productName
        holder.tvStatus.text = "Status: ${order.status}"
        holder.tvTotal.text = "Total: ₹${order.totalPrice}"

        try {
            val imageBytes = Base64.decode(order.productImage, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            holder.imgOrder.setImageBitmap(bitmap)
        } catch (e: Exception) {
            holder.imgOrder.setImageResource(R.drawable.abc)
        }

        holder.itemView.setOnClickListener { onItemClick(order) }

        holder.btnCancel.setOnClickListener { onCancelClick(order) }

        if (order.status == "Cancelled" || order.status == "Delivered") {
            holder.btnCancel.visibility = View.GONE
        } else {
            holder.btnCancel.visibility = View.VISIBLE
        }
    }
}
