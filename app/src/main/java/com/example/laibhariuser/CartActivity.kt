package com.example.laibhariuser

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.FirebaseDatabase
import CartModel

class CartActivity : AppCompatActivity() {

    private lateinit var rvCart: RecyclerView
    private lateinit var tvTotal: TextView
    private val cartItems = mutableListOf<CartModel>()
    private lateinit var adapter: CartAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        rvCart = findViewById(R.id.rvCart)
        tvTotal = findViewById(R.id.tvTotal)

        rvCart.layoutManager = LinearLayoutManager(this)
        adapter = CartAdapter(cartItems) { item ->
            removeFromCart(item)
        }
        rvCart.adapter = adapter

        loadCart()
    }

    private fun loadCart() {
        val userId = "demoUserId"
        val cartRef = FirebaseDatabase.getInstance().getReference("Carts").child(userId)

        cartRef.get().addOnSuccessListener { snapshot ->
            var total = 0.0
            cartItems.clear()
            for (itemSnapshot in snapshot.children) {
                val cartItem = itemSnapshot.getValue(CartModel::class.java)
                cartItem?.let {
                    it.cartItemId = itemSnapshot.key // ✅ store Firebase key
                    cartItems.add(it)
                    total += it.productPrice?.replace("₹", "")?.toDoubleOrNull() ?: 0.0
                }
            }
            adapter.notifyDataSetChanged()
            tvTotal.text = "Total: ₹$total"
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Failed to load cart: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun removeFromCart(item: CartModel) {
        val userId = "demoUserId"
        val cartRef = FirebaseDatabase.getInstance()
            .getReference("Carts")
            .child(userId)
            .child(item.cartItemId ?: "")

        cartRef.removeValue().addOnSuccessListener {
            Toast.makeText(this, "${item.productName} removed", Toast.LENGTH_SHORT).show()
            cartItems.remove(item)
            adapter.notifyDataSetChanged()
            updateTotal()
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to remove item", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateTotal() {
        val total = cartItems.sumOf { it.productPrice?.replace("₹", "")?.toDoubleOrNull() ?: 0.0 }
        tvTotal.text = "Total: ₹$total"
    }
}
