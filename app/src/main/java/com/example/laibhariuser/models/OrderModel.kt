package com.example.laibhariuser

data class OrderModel(
    var orderId: String? = null,              // Unique ID for each order
    var userId: String? = null,               // Logged-in user (you can replace with real ID later)
    var userName: String? = null,             // Customer name
    var userMobile: String? = null,           // Customer mobile number
    var userAddress: String? = null,          // Delivery address
    var userPincode: String? = null,          // Delivery pincode
    var productId: String? = null,            // Product ID
    var productName: String? = null,          // Product name
    var productImage: String? = null,         // Product image Base64
    var productSize: String? = null,          // Selected size (S, M, L, etc.)
    var quantity: Int = 1,                    // Quantity ordered
    var pricePerUnit: Int = 0,                // Price of one item
    var totalPrice: Int = 0,                  // Total = quantity × price
    var paymentMode: String? = "Cash on Delivery", // Payment method
    var status: String? = "Pending",          // Current status of the order
    var orderTime: String? = null             // Timestamp
)
