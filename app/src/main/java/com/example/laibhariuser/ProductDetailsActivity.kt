package com.example.laibhariuser

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import ProductModel
import CartModel
import android.content.Intent

class ProductDetailsActivity : AppCompatActivity() {

    private var product: ProductModel? = null
    private lateinit var imgProduct: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvPrice: TextView
    private lateinit var btnCart: Button
    private lateinit var btnOrder: Button
    private lateinit var spinnerSize: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_details)

        imgProduct = findViewById(R.id.imgProduct)
        tvName = findViewById(R.id.tvName)
        tvDescription = findViewById(R.id.tvDescription)
        tvPrice = findViewById(R.id.tvPrice)
        btnCart = findViewById(R.id.btnCart)
        btnOrder = findViewById(R.id.btnOrderNow)
        spinnerSize = findViewById(R.id.spinnerSize)

        val productId = intent.getStringExtra("productId") ?: return

        val dbRef = FirebaseDatabase.getInstance().getReference("Products").child(productId)
        dbRef.get().addOnSuccessListener { snapshot ->
            product = snapshot.getValue(ProductModel::class.java)
            product?.let {
                tvName.text = it.productName
                tvDescription.text = it.productDescription
                tvPrice.text = "₹${it.productPrice}"

                if (!it.imageBase64.isNullOrEmpty()) {
                    try {
                        val imageBytes = Base64.decode(it.imageBase64, Base64.DEFAULT)
                        val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        imgProduct.setImageBitmap(bitmap)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else {
                    imgProduct.setImageResource(R.drawable.ic_profile)
                }
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to load product", Toast.LENGTH_SHORT).show()
        }

        // Spinner for sizes
        val sizes = arrayOf("S", "M", "L", "XL")
        val sizeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sizes)
        sizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSize.adapter = sizeAdapter

        btnCart.setOnClickListener {
            val selectedSize = spinnerSize.selectedItem.toString()
            val currentProduct = product
            if (currentProduct == null) {
                Toast.makeText(this, "Product data not loaded yet", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val userId = "demoUserId"
            val cartRef = FirebaseDatabase.getInstance().getReference("Carts").child(userId)

            // ✅ Check if product (same ID & size) already exists
            cartRef.orderByChild("productId").equalTo(productId)
                .addListenerForSingleValueEvent(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        var alreadyInCart = false
                        for (child in snapshot.children) {
                            val existingItem = child.getValue(CartModel::class.java)
                            if (existingItem?.productSize == selectedSize) {
                                alreadyInCart = true
                                break
                            }
                        }

                        if (alreadyInCart) {
                            Toast.makeText(
                                this@ProductDetailsActivity,
                                "Product already in cart",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            // ✅ Create and add new cart item
                            val cartItem = CartModel(
                                productId = productId,
                                productName = currentProduct.productName,
                                productPrice = "₹${currentProduct.productPrice}",
                                productImageBase64 = currentProduct.imageBase64 ?: "",
                                productSize = selectedSize
                            )

                            cartRef.push().setValue(cartItem).addOnSuccessListener {
                                Toast.makeText(
                                    this@ProductDetailsActivity,
                                    "Added to Cart",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.addOnFailureListener { e ->
                                Toast.makeText(
                                    this@ProductDetailsActivity,
                                    "Failed to add: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }

                    override fun onCancelled(error: DatabaseError) {
                        Toast.makeText(
                            this@ProductDetailsActivity,
                            "Error checking cart: ${error.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        }

        btnOrder.setOnClickListener {
            val currentProduct = product ?: return@setOnClickListener
            val intent = Intent(this, OrderFormActivity::class.java)
            intent.putExtra("productId", currentProduct.productId)
            intent.putExtra("productName", currentProduct.productName)
            intent.putExtra("productPrice", currentProduct.productPrice?.toDouble() ?: 0.0)
            intent.putExtra("productImage", currentProduct.imageBase64 ?: "")
            startActivity(intent)
        }

    }
}
