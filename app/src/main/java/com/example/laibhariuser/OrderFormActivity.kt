package com.example.laibhariuser

import android.graphics.BitmapFactory
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Base64
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class OrderFormActivity : AppCompatActivity() {

    private lateinit var imgProduct: ImageView
    private lateinit var tvProductName: TextView
    private lateinit var etName: EditText
    private lateinit var etMobile: EditText
    private lateinit var etAddress: EditText
    private lateinit var etPincode: EditText
    private lateinit var etQuantity: EditText
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnSubmitOrder: Button

    private var productId: String = ""
    private var productName: String = ""
    private var productPrice: Double = 0.0
    private var productImage: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_form)

        imgProduct = findViewById(R.id.imgProductOrder)
        tvProductName = findViewById(R.id.tvProductNameOrder)
        etName = findViewById(R.id.etName)
        etMobile = findViewById(R.id.etMobile)
        etAddress = findViewById(R.id.etAddress)
        etPincode = findViewById(R.id.etPincode)
        etQuantity = findViewById(R.id.etQuantity)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        btnSubmitOrder = findViewById(R.id.btnSubmitOrder)

        // Get product data from intent
        productId = intent.getStringExtra("productId") ?: ""
        productName = intent.getStringExtra("productName") ?: ""
        productPrice = intent.getDoubleExtra("productPrice", 0.0)
        productImage = intent.getStringExtra("productImage") ?: ""

        tvProductName.text = productName

        if (productImage.isNotEmpty()) {
            try {
                val imageBytes = Base64.decode(productImage, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                imgProduct.setImageBitmap(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Auto-update total price when quantity changes
        etQuantity.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val qty = s.toString().toIntOrNull() ?: 1
                val total = productPrice * qty
                tvTotalPrice.text = "Total: ₹${"%.2f".format(total)}"
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        btnSubmitOrder.setOnClickListener {
            val name = etName.text.toString().trim()
            val mobile = etMobile.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val pincode = etPincode.text.toString().trim()
            val quantity = etQuantity.text.toString().toIntOrNull() ?: 1
            val total = productPrice * quantity

            if (name.isEmpty() || mobile.isEmpty() || address.isEmpty() || pincode.isEmpty()) {
                Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val orderRef = FirebaseDatabase.getInstance().getReference("Orders")
            val orderId = orderRef.push().key ?: return@setOnClickListener

            val orderData = mapOf(
                "orderId" to orderId,
                "productId" to productId,
                "productName" to productName,
                "productImage" to productImage,
                "customerName" to name,
                "mobile" to mobile,
                "address" to address,
                "pincode" to pincode,
                "quantity" to quantity,
                "totalPrice" to total,
                "status" to "Pending"
            )

            orderRef.child(orderId).setValue(orderData)
                .addOnSuccessListener {
                    Toast.makeText(this, "Order Placed Successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
