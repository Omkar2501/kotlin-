package com.example.laibhariuser

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class OrdersActivity : AppCompatActivity() {

    private lateinit var recyclerOrders: RecyclerView
    private lateinit var orderList: ArrayList<OrderModel>
    private lateinit var adapter: OrdersAdapter
    private lateinit var databaseRef: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_orders)

        recyclerOrders = findViewById(R.id.recyclerOrders)
        recyclerOrders.layoutManager = LinearLayoutManager(this)
        orderList = arrayListOf()

        adapter = OrdersAdapter(
            orderList,
            onItemClick = { order ->
                val intent = Intent(this, OrderDetailsActivity::class.java)
                intent.putExtra("productName", order.productName)
                intent.putExtra("productImage", order.productImage)
                intent.putExtra("quantity", order.quantity)
                intent.putExtra("pricePerUnit", order.pricePerUnit)
                intent.putExtra("totalPrice", order.totalPrice)
                intent.putExtra("paymentMode", order.paymentMode)
                intent.putExtra("status", order.status)
                intent.putExtra("userName", order.userName)
                intent.putExtra("userMobile", order.userMobile)
                intent.putExtra("userAddress", order.userAddress)
                intent.putExtra("userPincode", order.userPincode)
                startActivity(intent)
            },
            onCancelClick = { order ->
                cancelOrder(order)
            }
        )

        recyclerOrders.adapter = adapter

        databaseRef = FirebaseDatabase.getInstance().getReference("Orders")

        loadOrders()
    }

    private fun loadOrders() {
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                orderList.clear()
                for (data in snapshot.children) {
                    val order = data.getValue(OrderModel::class.java)
                    if (order != null) {
                        order.orderId = data.key ?: ""    // ✅ store correct ID
                        orderList.add(order)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun cancelOrder(order: OrderModel) {

        val ref = FirebaseDatabase.getInstance()
            .getReference("Orders")
            .child(order.orderId.toString())   // ✅ FIX

        ref.child("status").setValue("Cancelled")
            .addOnSuccessListener {
                Toast.makeText(this, "Order Cancelled", Toast.LENGTH_SHORT).show()
            }
    }

}
