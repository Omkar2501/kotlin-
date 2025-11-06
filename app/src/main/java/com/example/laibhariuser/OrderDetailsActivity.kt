package com.example.laibhariuser

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OrderDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_details)

        val imgProduct = findViewById<ImageView>(R.id.imgProductDetail)
        val tvName = findViewById<TextView>(R.id.tvNameDetail)
        val tvSize = findViewById<TextView>(R.id.tvSizeDetail)
        val tvQty = findViewById<TextView>(R.id.tvQtyDetail)
        val tvPrice = findViewById<TextView>(R.id.tvPriceDetail)
        val tvTotal = findViewById<TextView>(R.id.tvTotalDetail)
        val tvPayment = findViewById<TextView>(R.id.tvPaymentDetail)
        val tvStatus = findViewById<TextView>(R.id.tvStatusDetail)

        val productName = intent.getStringExtra("productName")
        val productImage = intent.getStringExtra("productImage")
        val quantity = intent.getIntExtra("quantity", 1)
        val pricePerUnit = intent.getIntExtra("pricePerUnit", 0)
        val totalPrice = intent.getIntExtra("totalPrice", 0)
        val paymentMode = intent.getStringExtra("paymentMode")
        val status = intent.getStringExtra("status")

        tvName.text = productName
        tvQty.text = "Quantity: $quantity"
        tvPrice.text = "Price: ₹$pricePerUnit"
        tvTotal.text = "Total: ₹$totalPrice"
        tvPayment.text = "Payment: $paymentMode"
        tvStatus.text = "Status: $status"

        try {
            val imageBytes = Base64.decode(productImage, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            imgProduct.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // ✅ OPEN PRODUCT DETAILS PAGE ON IMAGE CLICK
        imgProduct.setOnClickListener {
            val intent = Intent(this, ProductDetailsActivity::class.java)
            intent.putExtra("productName", productName)
            intent.putExtra("productImage", productImage)
            intent.putExtra("pricePerUnit", pricePerUnit)
            intent.putExtra("quantity", quantity)
            intent.putExtra("status", status)
            startActivity(intent)
        }
    }
}
