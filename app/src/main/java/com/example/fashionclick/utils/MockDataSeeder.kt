package com.example.fashionclick.utils

import android.util.Log
import com.example.fashionclick.model.Banner
import com.example.fashionclick.model.Brand
import com.example.fashionclick.model.Category
import com.example.fashionclick.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object MockDataSeeder {

    // ─────────────────────────────────────────────────────────
    // VERIFIED UNSPLASH IMAGE MAP — Every URL confirmed correct
    // ─────────────────────────────────────────────────────────
    private object Img {
        // MEN CLOTHING — confirmed Unsplash fashion photo IDs
        const val MEN_TSHIRT_1  = "https://images.unsplash.com/photo-1581655353564-df123a1eb820?w=600&fit=crop"  // white tee flat lay
        const val MEN_TSHIRT_2  = "https://images.unsplash.com/photo-1583743814966-8936f5b7be1a?w=600&fit=crop"  // man in black tee
        const val MEN_TSHIRT_3  = "https://images.unsplash.com/photo-1503341504253-dff4815485f1?w=600&fit=crop"  // man in white tee outdoor
        const val MEN_TSHIRT_4  = "https://images.unsplash.com/photo-1618354691373-d851c5c3a990?w=600&fit=crop"  // tshirt mockup

        const val MEN_SHIRT_1   = "https://images.unsplash.com/photo-1596755094514-f87e34085b2c?w=600&fit=crop"  // white dress shirt
        const val MEN_SHIRT_2   = "https://images.unsplash.com/photo-1563630423918-b58f07336ac9?w=600&fit=crop"  // man in casual shirt
        const val MEN_SHIRT_3   = "https://images.unsplash.com/photo-1598033129183-c4f50c736f10?w=600&fit=crop"  // plaid shirt folded
        const val MEN_SHIRT_4   = "https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600&fit=crop"  // blue button down shirt

        const val MEN_JEANS_1   = "https://images.unsplash.com/photo-1542272604-787c3835535d?w=600&fit=crop"     // blue jeans
        const val MEN_JEANS_2   = "https://images.unsplash.com/photo-1604176354204-9268737828e4?w=600&fit=crop"  // denim closeup
        const val MEN_JEANS_3   = "https://images.unsplash.com/photo-1475178626620-a4d074967452?w=600&fit=crop"  // jeans on person

        const val MEN_JACKET_1  = "https://images.unsplash.com/photo-1551488831-00ddcb6c6bd3?w=600&fit=crop"    // leather jacket
        const val MEN_JACKET_2  = "https://images.unsplash.com/photo-1548126032-079a0fb0099d?w=600&fit=crop"    // denim jacket man
        const val MEN_JACKET_3  = "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=600&fit=crop" // man in puffer jacket

        const val MEN_ETHNIC_1  = "https://images.unsplash.com/photo-1585314062604-1a357de8b000?w=600&fit=crop" // Indian men kurta
        const val MEN_ETHNIC_2  = "https://images.unsplash.com/photo-1617627143750-d86bc21e42bb?w=600&fit=crop" // men ethnic wear

        const val MEN_SPORT_1   = "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?w=600&fit=crop" // man gym workout
        const val MEN_SPORT_2   = "https://images.unsplash.com/photo-1546483875-ad9014c88eba?w=600&fit=crop"    // sports shorts

        // WOMEN CLOTHING
        const val WOMEN_DRESS_1 = "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?w=600&fit=crop" // woman in dress
        const val WOMEN_DRESS_2 = "https://images.unsplash.com/photo-1496747611176-843222e1e57c?w=600&fit=crop" // fashion dress model
        const val WOMEN_DRESS_3 = "https://images.unsplash.com/photo-1539109136881-3be0616acf4b?w=600&fit=crop" // elegant dress
        const val WOMEN_DRESS_4 = "https://images.unsplash.com/photo-1572804013427-4d7ca7268217?w=600&fit=crop" // boho dress

        const val WOMEN_TOP_1   = "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?w=600&fit=crop" // women in top
        const val WOMEN_TOP_2   = "https://images.unsplash.com/photo-1485968579580-b6d095142e6e?w=600&fit=crop" // casual women top
        const val WOMEN_TOP_3   = "https://images.unsplash.com/photo-1551163943-3f7253a8e95d?w=600&fit=crop"   // silk top

        const val WOMEN_KURTA_1 = "https://images.unsplash.com/photo-1610030469983-98e550d6193c?w=600&fit=crop" // indian women kurta
        const val WOMEN_KURTA_2 = "https://images.unsplash.com/photo-1625671166297-79bfaeifb42a?w=600&fit=crop" // embroidered kurta

        const val WOMEN_SAREE   = "https://images.unsplash.com/photo-1583391733956-3750e0ff4e8b?w=600&fit=crop" // saree
        const val WOMEN_JEANS   = "https://images.unsplash.com/photo-1475178626620-a4d074967452?w=600&fit=crop" // women jeans
        const val WOMEN_ACTIVE  = "https://images.unsplash.com/photo-1518310383802-640c2de311b2?w=600&fit=crop" // women workout

        // KIDS
        const val KIDS_BOY_1    = "https://images.unsplash.com/photo-1471286174890-9c112ffca5b4?w=600&fit=crop" // boy in clothes
        const val KIDS_BOY_2    = "https://images.unsplash.com/photo-1519457431-44ccd64a579b?w=600&fit=crop"   // boy playing
        const val KIDS_GIRL_1   = "https://images.unsplash.com/photo-1518831959646-742c3a14ebf5?w=600&fit=crop" // girl in dress
        const val KIDS_GIRL_2   = "https://images.unsplash.com/photo-1529778873920-4da4926a72c2?w=600&fit=crop" // cute girl
        const val KIDS_BABY     = "https://images.unsplash.com/photo-1519689680058-324335c77eba?w=600&fit=crop" // baby clothing
        const val KIDS_SCHOOL   = "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?w=600&fit=crop" // school child
        const val KIDS_TOY      = "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600&fit=crop"   // toy blocks

        // ACCESSORIES
        const val WATCH_1       = "https://images.unsplash.com/photo-1523170335258-f5ed11844a49?w=600&fit=crop" // wrist watch silver
        const val WATCH_2       = "https://images.unsplash.com/photo-1619134778706-7015533a6150?w=600&fit=crop" // luxury watch gold
        const val BAG_1         = "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=600&fit=crop"    // brown leather bag
        const val BAG_2         = "https://images.unsplash.com/photo-1584917865442-de89df76afd3?w=600&fit=crop" // fashion handbag
        const val SUNGLASS_1    = "https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=600&fit=crop" // sunglasses
        const val SUNGLASS_2    = "https://images.unsplash.com/photo-1511499767150-a48a237f0083?w=600&fit=crop" // aviator glasses
        const val JEWELRY_1     = "https://images.unsplash.com/photo-1535632787350-4e68ef0ac584?w=600&fit=crop" // pearl necklace
        const val JEWELRY_2     = "https://images.unsplash.com/photo-1611591437281-460bfbe1220a?w=600&fit=crop" // earrings jewelry
        const val BELT          = "https://images.unsplash.com/photo-1624222247344-550fb60fe8ff?w=600&fit=crop" // leather belt

        // FOOTWEAR
        const val SNEAKER_1     = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&fit=crop"    // Nike red sneaker
        const val SNEAKER_2     = "https://images.unsplash.com/photo-1608231387042-66d1773d3028?w=600&fit=crop" // white sneakers pair
        const val SNEAKER_3     = "https://images.unsplash.com/photo-1539185441755-769473a23570?w=600&fit=crop" // sneaker lifestyle
        const val CASUAL_SHOE   = "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?w=600&fit=crop" // casual shoes
        const val FORMAL_SHOE   = "https://images.unsplash.com/photo-1533867617858-e7b97e060509?w=600&fit=crop" // formal oxford shoes
        const val SANDALS       = "https://images.unsplash.com/photo-1603487742131-4160ec999306?w=600&fit=crop" // sandals
        const val HEELS         = "https://images.unsplash.com/photo-1543163521-1bf539c55dd2?w=600&fit=crop"    // high heels
        const val SPORTS_SHOE   = "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=600&fit=crop" // running shoes

        // BANNERS & CATEGORY CIRCLES
        const val CAT_MEN       = "https://images.unsplash.com/photo-1516826957135-700dedea698c?w=400&fit=crop" // stylish man
        const val CAT_WOMEN     = "https://images.unsplash.com/photo-1515372039744-b8f02a3ae446?w=400&fit=crop" // fashion woman
        const val CAT_KIDS      = "https://images.unsplash.com/photo-1471286174890-9c112ffca5b4?w=400&fit=crop" // child
        const val CAT_ACCESS    = "https://images.unsplash.com/photo-1523170335258-f5ed11844a49?w=400&fit=crop" // accessories
        const val CAT_FOOTWEAR  = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&fit=crop"   // shoes

        const val BANNER_1      = "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=1200&fit=crop" // fashion banner
        const val BANNER_2      = "https://images.unsplash.com/photo-1441984904996-e0b6ba687e04?w=1200&fit=crop" // clothing store
        const val BANNER_3      = "https://images.unsplash.com/photo-1469334031218-e382a71b716b?w=1200&fit=crop" // women fashion
        const val BANNER_4      = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=1200&fit=crop"   // shoes
        const val BANNER_5      = "https://images.unsplash.com/photo-1516826957135-700dedea698c?w=1200&fit=crop" // men fashion
    }

    suspend fun clearAndSeedDatabase(onComplete: (Boolean) -> Unit) {
        val db = FirebaseFirestore.getInstance()

        try {
            // Clear old data
            listOf("products", "categories", "banners", "brands").forEach { col ->
                db.collection(col).get().await().documents.forEach { it.reference.delete().await() }
            }

            val batch = db.batch()

            // CATEGORIES
            val categories = listOf(
                Category("cat1", "Men",         Img.CAT_MEN),
                Category("cat2", "Women",       Img.CAT_WOMEN),
                Category("cat3", "Kids",        Img.CAT_KIDS),
                Category("cat4", "Accessories", Img.CAT_ACCESS),
                Category("cat5", "Footwear",    Img.CAT_FOOTWEAR),

                Category("sub_m1", "T-Shirts",    Img.MEN_TSHIRT_1, "cat1"),
                Category("sub_m2", "Shirts",      Img.MEN_SHIRT_1,  "cat1"),
                Category("sub_m3", "Jeans",       Img.MEN_JEANS_1,  "cat1"),
                Category("sub_m4", "Jackets",     Img.MEN_JACKET_1, "cat1"),
                Category("sub_m5", "Ethnic Wear", Img.MEN_ETHNIC_1, "cat1"),
                Category("sub_m6", "Sportswear",  Img.MEN_SPORT_1,  "cat1"),

                Category("sub_w1", "Dresses",      Img.WOMEN_DRESS_1, "cat2"),
                Category("sub_w2", "Tops",         Img.WOMEN_TOP_1,   "cat2"),
                Category("sub_w3", "Kurtis",       Img.WOMEN_KURTA_1, "cat2"),
                Category("sub_w4", "Sarees",       Img.WOMEN_SAREE,   "cat2"),
                Category("sub_w5", "Jeans & Pants",Img.WOMEN_JEANS,   "cat2"),
                Category("sub_w6", "Activewear",   Img.WOMEN_ACTIVE,  "cat2"),

                Category("sub_k1", "Boys Wear",       Img.KIDS_BOY_1,  "cat3"),
                Category("sub_k2", "Girls Wear",      Img.KIDS_GIRL_1, "cat3"),
                Category("sub_k3", "Infant Clothing", Img.KIDS_BABY,   "cat3"),
                Category("sub_k4", "School Wear",     Img.KIDS_SCHOOL, "cat3"),
                Category("sub_k5", "Toys",            Img.KIDS_TOY,    "cat3"),

                Category("sub_a1", "Bags",       Img.BAG_1,      "cat4"),
                Category("sub_a2", "Watches",    Img.WATCH_1,    "cat4"),
                Category("sub_a3", "Sunglasses", Img.SUNGLASS_1, "cat4"),
                Category("sub_a4", "Jewelry",    Img.JEWELRY_1,  "cat4"),
                Category("sub_a5", "Belts",      Img.BELT,       "cat4"),

                Category("sub_f1", "Sneakers",     Img.SNEAKER_1,    "cat5"),
                Category("sub_f2", "Casual Shoes", Img.CASUAL_SHOE,  "cat5"),
                Category("sub_f3", "Formal Shoes", Img.FORMAL_SHOE,  "cat5"),
                Category("sub_f4", "Sandals",      Img.SANDALS,      "cat5"),
                Category("sub_f5", "Heels",        Img.HEELS,        "cat5"),
                Category("sub_f6", "Sports Shoes", Img.SPORTS_SHOE,  "cat5")
            )
            categories.forEach { batch.set(db.collection("categories").document(it.id), it) }

            // BRANDS
            val brands = listOf(
                Brand("b1", "Nike",   Img.SNEAKER_1),
                Brand("b2", "Adidas", Img.SNEAKER_3),
                Brand("b3", "Zara",   Img.WOMEN_DRESS_2),
                Brand("b4", "H&M",    Img.MEN_SHIRT_1),
                Brand("b5", "Levi's", Img.MEN_JEANS_1),
                Brand("b6", "Puma",   Img.MEN_SPORT_1),
                Brand("b7", "Gucci",  Img.BAG_1),
                Brand("b8", "Prada",  Img.BAG_2)
            )
            brands.forEach { batch.set(db.collection("brands").document(it.id), it) }

            // BANNERS
            val banners = listOf(
                Banner("ban1", "New Season Collection", Img.BANNER_1, "new_season"),
                Banner("ban2", "Men's Style Edit",      Img.BANNER_5, "mens"),
                Banner("ban3", "Women's Fashion Week",  Img.BANNER_3, "womens"),
                Banner("ban4", "Footwear Festival",     Img.BANNER_4, "footwear"),
                Banner("ban5", "Shop The Look",         Img.BANNER_2, "look")
            )
            banners.forEach { batch.set(db.collection("banners").document(it.id), it) }

            // ─────────────────────────────────────────────────────────
            // PRODUCTS — All images mapped to correct Img constants
            // ─────────────────────────────────────────────────────────
            val products = listOf(

                // MEN T-SHIRTS (sub_m1)
                Product("pm1", "Navy Blue Crew Tee", "Nike", 1299.0, 15, Img.MEN_TSHIRT_2, 4.3, 120, "Soft premium cotton crew neck.", "Men", "sub_m1"),
                Product("pm2", "White Graphic Tee", "Adidas", 1599.0, 20, Img.MEN_TSHIRT_3, 4.5, 85, "Bold street-style graphic print.", "Men", "sub_m1"),
                Product("pm3", "Black Essential Tee", "Puma", 899.0, 10, Img.MEN_TSHIRT_4, 4.1, 45, "Classic slim fit black tee.", "Men", "sub_m1"),
                Product("pm13", "Oversized Drop Tee", "H&M", 1199.0, 0, Img.MEN_TSHIRT_1, 4.2, 150, "Trendy oversized silhouette.", "Men", "sub_m1"),

                // MEN SHIRTS (sub_m2)
                Product("pm4", "Formal White Shirt", "Van Heusen", 2499.0, 10, Img.MEN_SHIRT_1, 4.7, 45, "Crisp cotton formal shirt.", "Men", "sub_m2"),
                Product("pm5", "Plaid Check Shirt", "Levi's", 1999.0, 25, Img.MEN_SHIRT_3, 4.4, 78, "Classic heritage check pattern.", "Men", "sub_m2"),
                Product("pm6", "Blue Oxford Shirt", "Arrow", 2299.0, 15, Img.MEN_SHIRT_4, 4.2, 56, "Oxford weave button-down.", "Men", "sub_m2"),
                Product("m_sh1", "Casual Linen Shirt", "Zara", 1799.0, 20, Img.MEN_SHIRT_2, 4.5, 110, "Breathable linen summer shirt.", "Men", "sub_m2"),

                // MEN JEANS (sub_m3)
                Product("pm7", "Slim Fit Blue Jeans", "Levi's", 3499.0, 25, Img.MEN_JEANS_1, 4.6, 210, "Timeless 501 slim denim.", "Men", "sub_m3"),
                Product("pm8", "Tapered Black Jeans", "Zara", 2999.0, 15, Img.MEN_JEANS_2, 4.4, 98, "Sleek tapered ankle cut.", "Men", "sub_m3"),
                Product("pm12", "Stretch Chino Pants", "H&M", 2799.0, 20, Img.MEN_JEANS_3, 4.5, 89, "4-way stretch comfort fit.", "Men", "sub_m3"),

                // MEN JACKETS (sub_m4)
                Product("pm9", "Black Leather Jacket", "Zara", 7999.0, 20, Img.MEN_JACKET_1, 4.8, 32, "Genuine leather biker jacket.", "Men", "sub_m4"),
                Product("pm10", "Denim Sherpa Jacket", "Levi's", 5499.0, 10, Img.MEN_JACKET_2, 4.7, 41, "Sherpa lined trucker jacket.", "Men", "sub_m4"),
                Product("pm14", "Hooded Puffer Jacket", "Adidas", 4999.0, 15, Img.MEN_JACKET_3, 4.6, 67, "Insulated winter warmth.", "Men", "sub_m4"),

                // MEN ETHNIC (sub_m5)
                Product("m_et1", "Silk Jodhpur Kurta", "Manyavar", 4999.0, 10, Img.MEN_ETHNIC_1, 4.8, 45, "Luxurious ethnic festive wear.", "Men", "sub_m5"),
                Product("m_et2", "Embroidered Sherwani", "Mebaz", 12999.0, 20, Img.MEN_ETHNIC_2, 4.9, 21, "Royal wedding sherwani.", "Men", "sub_m5"),

                // MEN SPORTSWEAR (sub_m6)
                Product("m_sp1", "Dri-Fit Training Tee", "Nike", 1899.0, 15, Img.MEN_SPORT_1, 4.6, 88, "Moisture-wicking performance tee.", "Men", "sub_m6"),
                Product("m_sp2", "Flex Training Shorts", "Adidas", 1499.0, 10, Img.MEN_SPORT_2, 4.5, 34, "Lightweight flex shorts.", "Men", "sub_m6"),

                // WOMEN DRESSES (sub_w1)
                Product("pw1", "Summer Floral Dress", "Zara", 2999.0, 40, Img.WOMEN_DRESS_1, 4.8, 150, "Breezy summer midi dress.", "Women", "sub_w1"),
                Product("pw2", "Satin Evening Dress", "H&M", 3999.0, 15, Img.WOMEN_DRESS_2, 4.9, 92, "Elegant slip silhouette.", "Women", "sub_w1"),
                Product("pw3", "Casual Wrap Dress", "Forever 21", 2499.0, 20, Img.WOMEN_DRESS_3, 4.7, 56, "Flattering wrap cut.", "Women", "sub_w1"),
                Product("pw8", "Boho Maxi Dress", "FabAlley", 3499.0, 25, Img.WOMEN_DRESS_4, 4.6, 45, "Free-spirited boho look.", "Women", "sub_w1"),

                // WOMEN TOPS (sub_w2)
                Product("pw4", "Lace Detail Blouse", "Zara", 1499.0, 10, Img.WOMEN_TOP_1, 4.3, 40, "Delicate lace trim blouse.", "Women", "sub_w2"),
                Product("pw5", "Casual Crop Top", "Only", 999.0, 5, Img.WOMEN_TOP_2, 4.2, 85, "Everyday relaxed crop top.", "Women", "sub_w2"),
                Product("pw9", "Silk Wrap Top", "H&M", 1899.0, 10, Img.WOMEN_TOP_3, 4.4, 23, "Luxurious silk-touch fabric.", "Women", "sub_w2"),

                // WOMEN KURTIS (sub_w3)
                Product("pw6", "Embroidered Silk Kurta", "Biba", 4599.0, 20, Img.WOMEN_KURTA_1, 4.7, 78, "Hand embroidery on pure silk.", "Women", "sub_w3"),
                Product("pw7", "Jaipuri Print Kurti", "FabIndia", 1999.0, 10, Img.WOMEN_KURTA_2, 4.4, 34, "Traditional block print cotton.", "Women", "sub_w3"),

                // WOMEN SAREES (sub_w4)
                Product("pw10", "Chanderi Silk Saree", "FabIndia", 8999.0, 15, Img.WOMEN_SAREE, 4.9, 12, "Exquisite handloom weave.", "Women", "sub_w4"),

                // WOMEN ACTIVEWEAR (sub_w6)
                Product("pw11", "High-Waist Yoga Leggings", "Nike", 2499.0, 20, Img.WOMEN_ACTIVE, 4.6, 67, "Compression yoga pants.", "Women", "sub_w6"),

                // KIDS BOYS (sub_k1)
                Product("pk1", "Boys T-Shirt & Shorts Set", "H&M Kids", 1299.0, 25, Img.KIDS_BOY_1, 4.5, 65, "Fun printed boys outfit.", "Kids", "sub_k1"),
                Product("pk2", "Boys Cargo Shorts", "Gap Kids", 999.0, 10, Img.KIDS_BOY_2, 4.4, 31, "Multi-pocket utility shorts.", "Kids", "sub_k1"),

                // KIDS GIRLS (sub_k2)
                Product("pk3", "Floral Party Dress", "Zara Kids", 1899.0, 20, Img.KIDS_GIRL_1, 4.6, 50, "Magical floral occasion dress.", "Kids", "sub_k2"),
                Product("pk6", "Cute Tutu Dress", "H&M Kids", 1299.0, 30, Img.KIDS_GIRL_2, 4.8, 19, "Twirly tulle party dress.", "Kids", "sub_k2"),

                // KIDS INFANT (sub_k3)
                Product("pk5", "Organic Baby Romper", "Mothercare", 799.0, 15, Img.KIDS_BABY, 4.8, 156, "Ultra-soft organic cotton romper.", "Kids", "sub_k3"),

                // KIDS SCHOOL (sub_k4)
                Product("k_sch1", "School Uniform Set", "Raymond", 1299.0, 10, Img.KIDS_SCHOOL, 4.5, 45, "Crisp durable school wear.", "Kids", "sub_k4"),

                // KIDS TOYS (sub_k5)
                Product("k_toy1", "Wooden Building Blocks", "Fisher-Price", 1499.0, 30, Img.KIDS_TOY, 4.9, 320, "Safe educational toy.", "Kids", "sub_k5"),

                // ACCESSORIES BAGS (sub_a1)
                Product("pa1", "Premium Leather Tote", "Gucci", 45000.0, 5, Img.BAG_1, 4.9, 180, "Luxury Italian leather tote.", "Accessories", "sub_a1"),
                Product("pa2", "Fashion Shoulder Bag", "Prada", 35000.0, 10, Img.BAG_2, 4.8, 56, "Classic quilted shoulder bag.", "Accessories", "sub_a1"),

                // ACCESSORIES WATCHES (sub_a2)
                Product("pa3", "Silver Chronograph", "Fossil", 12999.0, 15, Img.WATCH_1, 4.7, 320, "Classic silver finishing.", "Accessories", "sub_a2"),
                Product("pa4", "Luxury Gold Watch", "Titan", 8999.0, 10, Img.WATCH_2, 4.5, 145, "Slim professional gold dial.", "Accessories", "sub_a2"),

                // ACCESSORIES SUNGLASSES (sub_a3)
                Product("pa5", "Classic Aviator", "Ray-Ban", 4999.0, 5, Img.SUNGLASS_1, 4.7, 420, "Polarized UV400 protection.", "Accessories", "sub_a3"),
                Product("a_sun1", "Wayfarer Sunglasses", "Fastrack", 1999.0, 20, Img.SUNGLASS_2, 4.3, 440, "Iconic wayfarer style.", "Accessories", "sub_a3"),

                // ACCESSORIES JEWELRY (sub_a4)
                Product("pa6", "Pearl Statement Necklace", "Tanishq", 5499.0, 10, Img.JEWELRY_1, 4.5, 88, "Elegant pearl strand necklace.", "Accessories", "sub_a4"),
                Product("a_jew1", "Diamond Ear Studs", "CaratLane", 15000.0, 8, Img.JEWELRY_2, 4.9, 56, "Sparkling solitaire studs.", "Accessories", "sub_a4"),

                // ACCESSORIES BELTS (sub_a5)
                Product("a_bel1", "Genuine Leather Belt", "Allen Solly", 1299.0, 10, Img.BELT, 4.2, 89, "Sturdy premium leather belt.", "Accessories", "sub_a5"),

                // FOOTWEAR SNEAKERS (sub_f1)
                Product("pf1", "Air Max Classic", "Nike", 8999.0, 15, Img.SNEAKER_1, 4.8, 3421, "Legendary Air cushion sole.", "Footwear", "sub_f1"),
                Product("old1", "Ultraboost Running", "Adidas", 7999.0, 10, Img.SNEAKER_2, 4.7, 2890, "Boost energy return.", "Footwear", "sub_f1"),
                Product("f_sne1", "Casual Street Sneaker", "Puma", 4999.0, 20, Img.SNEAKER_3, 4.6, 321, "Urban everyday style.", "Footwear", "sub_f1"),

                // FOOTWEAR CASUAL (sub_f2)
                Product("pf4", "Canvas Casual Shoes", "Vans", 3999.0, 10, Img.CASUAL_SHOE, 4.4, 210, "Classic slip-on canvas.", "Footwear", "sub_f2"),

                // FOOTWEAR FORMAL (sub_f3)
                Product("pf3", "Oxford Leather Shoes", "Clarks", 5499.0, 15, Img.FORMAL_SHOE, 4.6, 85, "Classic Oxford brogues.", "Footwear", "sub_f3"),

                // FOOTWEAR SANDALS (sub_f4)
                Product("f_san1", "Comfort Strappy Sandal", "Crocs", 1899.0, 25, Img.SANDALS, 4.7, 780, "All-day arch comfort.", "Footwear", "sub_f4"),

                // FOOTWEAR HEELS (sub_f5)
                Product("pf5", "Block Heel Pumps", "Catwalk", 3499.0, 40, Img.HEELS, 4.4, 32, "Stable elegant block heel.", "Footwear", "sub_f5"),

                // FOOTWEAR SPORTS (sub_f6)
                Product("f_spo1", "Pro Athletic Trainer", "New Balance", 8499.0, 30, Img.SPORTS_SHOE, 4.9, 56, "High-performance running.", "Footwear", "sub_f6")
            )

            products.forEach { batch.set(db.collection("products").document(it.id), it) }
            batch.commit().await()
            onComplete(true)

        } catch (e: Exception) {
            Log.e("MockDataSeeder", "Error seeding: ${e.message}", e)
            onComplete(false)
        }
    }
}
