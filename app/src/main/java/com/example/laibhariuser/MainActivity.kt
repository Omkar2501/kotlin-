package com.example.laibhariuser

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.database.*
import ProductModel


class MainActivity : AppCompatActivity() {

    private lateinit var recyclerProducts: RecyclerView
    private lateinit var productList: MutableList<ProductModel>
    private lateinit var productAdapter: ProductAdapter
    private lateinit var catShirtLayout: LinearLayout
    private lateinit var catPantsLayout: LinearLayout
    private lateinit var catJacketLayout: LinearLayout
    private lateinit var catBlazerLayout: LinearLayout

    private lateinit var bottomNavigationView: BottomNavigationView
    private lateinit var tvSeeAll: TextView
    private lateinit var etSearch: EditText
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoProducts: TextView

    private var allProducts: MutableList<ProductModel> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerProducts = findViewById(R.id.recyclerProducts)
        recyclerProducts.layoutManager = GridLayoutManager(this, 2)

        productList = mutableListOf()
        productAdapter = ProductAdapter(productList)
        recyclerProducts.adapter = productAdapter

        catShirtLayout = findViewById(R.id.catShirtLayout)
        catPantsLayout = findViewById(R.id.catPantsLayout)
        catJacketLayout = findViewById(R.id.catJacketLayout)
        catBlazerLayout = findViewById(R.id.catBlazerLayout)
        tvSeeAll = findViewById(R.id.tvSeeAll)
        etSearch = findViewById(R.id.etSearch)
        bottomNavigationView = findViewById(R.id.bottomNavigationView)
        progressBar = findViewById(R.id.progressBar)
        tvNoProducts = findViewById(R.id.tvNoResults)

        loadProductsFromFirebase()
        setupCategoryClicks()
        setupBottomNavigation()
        setupSearchBar()

        tvSeeAll.setOnClickListener { showAllProducts() }
    }

    private fun loadProductsFromFirebase() {
        progressBar.visibility = View.VISIBLE
        val dbRef = FirebaseDatabase.getInstance().getReference("Products")
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allProducts.clear()
                for (productSnap in snapshot.children) {
                    val product = productSnap.getValue(ProductModel::class.java)
                    product?.let { allProducts.add(it) }
                }

                allProducts.sortByDescending { it.timestamp }

                productList.clear()
                productList.addAll(allProducts)
                productAdapter.notifyDataSetChanged()

                progressBar.visibility = View.GONE
                checkIfEmpty()
            }

            override fun onCancelled(error: DatabaseError) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@MainActivity, "Failed to load products", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupCategoryClicks() {
        catShirtLayout.setOnClickListener { filterProductsByCategory("Shirts") }
        catPantsLayout.setOnClickListener { filterProductsByCategory("Pants") }
        catJacketLayout.setOnClickListener { filterProductsByCategory("Jackets") }
        catBlazerLayout.setOnClickListener { filterProductsByCategory("Blazers") }
    }

    private fun filterProductsByCategory(category: String) {
        val filtered = allProducts.filter { it.category.equals(category, true) }
        productList.clear()
        productList.addAll(filtered)
        productAdapter.notifyDataSetChanged()
        checkIfEmpty()
    }

    private fun setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_cart -> { startActivity(Intent(this, CartActivity::class.java)); true }
                R.id.nav_orders -> { startActivity(Intent(this, OrdersActivity::class.java)); true }
                R.id.nav_reviews -> { startActivity(Intent(this, ReviewsActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }

    private fun showAllProducts() {
        productList.clear()
        productList.addAll(allProducts)
        productAdapter.notifyDataSetChanged()
        checkIfEmpty()
        Toast.makeText(this, "Showing all products", Toast.LENGTH_SHORT).show()
    }

    private fun setupSearchBar() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                if (query.isEmpty()) showAllProducts() else searchProducts(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun searchProducts(query: String) {
        val filtered = allProducts.filter { product ->
            product.productName.contains(query, ignoreCase = true) ||
                    product.productDescription.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true)
        }
        productList.clear()
        productList.addAll(filtered)
        productAdapter.notifyDataSetChanged()
        checkIfEmpty()
    }

    private fun checkIfEmpty() {
        if (productList.isEmpty())
        {
            tvNoProducts.visibility = View.VISIBLE
            recyclerProducts.visibility = View.GONE
        }
        else
        {
            tvNoProducts.visibility = View.GONE
            recyclerProducts.visibility = View.VISIBLE
        }
    }
}
