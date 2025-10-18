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
import CartModel

class CartAdapter(
    private val cartItems: List<CartModel>,
    private val onRemoveClick: (CartModel) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProduct: ImageView = itemView.findViewById(R.id.imgCartProduct)
        val tvName: TextView = itemView.findViewById(R.id.tvCartProductName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvCartProductPrice)
        val tvSize: TextView = itemView.findViewById(R.id.tvCartProductSize)
        val btnRemove: Button = itemView.findViewById(R.id.btnRemove)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart_product, parent, false)
        return CartViewHolder(view)
    }

    override fun getItemCount(): Int = cartItems.size

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]

        holder.tvName.text = item.productName ?: "Unnamed"
        holder.tvPrice.text = item.productPrice ?: "₹0"
        holder.tvSize.text = "Size: ${item.productSize ?: "-"}"

        // ✅ Load product image from Base64
        if (!item.productImageBase64.isNullOrEmpty()) {
            try {
                val imageBytes = Base64.decode(item.productImageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                holder.imgProduct.setImageBitmap(bitmap)
            } catch (e: Exception) {
                holder.imgProduct.setImageResource(R.drawable.ic_cart)
            }
        } else {
            holder.imgProduct.setImageResource(R.drawable.ic_profile)
        }

        // ✅ Handle remove click
        holder.btnRemove.setOnClickListener {
            onRemoveClick(item)
        }
    }
}
