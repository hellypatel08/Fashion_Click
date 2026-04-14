package com.example.fashionclick.model

object MockData {
    val banners = listOf(
        Banner("banner1", "New Season Collection", "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?auto=format&fit=crop&w=1200"),
        Banner("banner2", "Premium Streetwear", "https://images.unsplash.com/photo-1523381210434-271e8be1f52b?auto=format&fit=crop&w=1200"),
        Banner("banner3", "Luxury Accessories", "https://images.unsplash.com/photo-1492707892479-7bc8d5a4ee93?auto=format&fit=crop&w=1200"),
        Banner("banner4", "Summer Essentials", "https://images.unsplash.com/photo-1469334031218-e382a71b716b?auto=format&fit=crop&w=1200")
    )



    val categories = listOf(
        Category("cat1", "Men", "https://images.unsplash.com/photo-1488161628813-04466f872be2?auto=format&fit=crop&w=400"),
        Category("cat2", "Women", "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=400"),
        Category("cat3", "Kids", "https://images.unsplash.com/photo-1514090458221-65bb69af63e6?auto=format&fit=crop&w=400"),
        Category("cat4", "Accessories", "https://images.unsplash.com/photo-1601121141461-9d6647bca1ed?auto=format&fit=crop&w=400"),
        Category("cat5", "Footwear", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=400"),
        Category("cat6", "Beauty", "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?auto=format&fit=crop&w=400")
    )

    val featuresProducts = listOf(
        Product("p1", "Premium White Sneakers", "Nike", 4999.0, 20, "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=600", 4.5, 1240),
        Product("p2", "Classic Denim Jacket", "Levi's", 3500.0, 15, "https://images.unsplash.com/photo-1576871337622-98d48d1cf531?auto=format&fit=crop&w=600", 4.2, 850),
        Product("p3", "Designer Leather Tote", "Gucci", 85000.0, 10, "https://images.unsplash.com/photo-1584916201218-f4242ceb4809?auto=format&fit=crop&w=600", 4.8, 420),
        Product("p4", "Floral Silk Dress", "Zara", 2999.0, 30, "https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?auto=format&fit=crop&w=600", 4.0, 2100)
    )

    val trendingProducts = listOf(
        Product("p5", "Urban Sunglasses", "Ray-Ban", 8999.0, 0, "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=600", 4.7, 3400),
        Product("p6", "Steel Chronograph", "G-Shock", 12500.0, 25, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=600", 4.6, 5100),
        Product("p7", "Slim Fit Chinos", "H&M", 1999.0, 50, "https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?auto=format&fit=crop&w=600", 4.1, 1500),
        Product("p8", "Performance Runners", "Adidas", 7999.0, 20, "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?auto=format&fit=crop&w=600", 4.9, 8900),
        Product("p9", "Essential Cotton Tee", "Uniqlo", 999.0, 0, "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?auto=format&fit=crop&w=600", 4.4, 2300),
        Product("p10", "18K Gold Chain", "Cartier", 125000.0, 5, "https://images.unsplash.com/photo-1599643478524-fb524419912c?auto=format&fit=crop&w=600", 5.0, 120),
        Product("p11", "Vintage Overcoat", "Burberry", 45000.0, 15, "https://images.unsplash.com/photo-1539533018447-63fcce2678e3?auto=format&fit=crop&w=600", 4.7, 85),
        Product("p12", "Suede Loafers", "Prada", 32000.0, 10, "https://images.unsplash.com/photo-1533867617858-e7b97e060509?auto=format&fit=crop&w=600", 4.6, 310)
    )

    val popularBrands = listOf(
        Brand("b1", "Nike", "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a6/Logo_NIKE.svg/256px-Logo_NIKE.svg.png"),
        Brand("b2", "Adidas", "https://upload.wikimedia.org/wikipedia/commons/thumb/2/20/Adidas_Logo.svg/256px-Adidas_Logo.svg.png"),
        Brand("b3", "Puma", "https://upload.wikimedia.org/wikipedia/commons/thumb/8/88/Puma_complete_logo.svg/256px-Puma_complete_logo.svg.png"),
        Brand("b4", "Zara", "https://upload.wikimedia.org/wikipedia/commons/thumb/f/fd/Zara_Logo.svg/512px-Zara_Logo.svg.png"),
        Brand("b5", "H&M", "https://upload.wikimedia.org/wikipedia/commons/thumb/5/53/H%26M-Logo.svg/256px-H%26M-Logo.svg.png"),
        Brand("b6", "Levi's", "https://upload.wikimedia.org/wikipedia/commons/thumb/1/15/Levi%27s_logo.svg/256px-Levi%27s_logo.svg.png")
    )
}
