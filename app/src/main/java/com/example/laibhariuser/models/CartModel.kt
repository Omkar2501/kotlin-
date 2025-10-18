data class CartModel(
    var cartItemId: String? = "",   // 🔹 New field
    var productId: String? = "",
    var productName: String? = "",
    var productPrice: String? = "",
    var productImageBase64: String? = "",
    var productSize: String? = ""
)
