package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ecommerce.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TAG = "DatabaseHelper";

    private final Context myContext;
    private static String DB_PATH = "";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.myContext = context;
        if (context != null) {
            DB_PATH = context.getDatabasePath(DATABASE_NAME).getPath();
            createDataBase();
        }
    }

    public void createDataBase() {
        java.io.File dbFile = new java.io.File(DB_PATH);
        if (!dbFile.exists()) {
            try {
                java.io.File parentDir = dbFile.getParentFile();
                if (parentDir != null && !parentDir.exists()) {
                    parentDir.mkdirs();
                }
                copyDataBase();
                Log.d(TAG, "Database copied from assets successfully!");
            } catch (Exception e) {
                Log.e(TAG, "Error copying database: " + e.getMessage());
            }
        }
    }

    private void copyDataBase() throws java.io.IOException {
        java.io.InputStream myInput = myContext.getAssets().open(DATABASE_NAME);
        java.io.OutputStream myOutput = new java.io.FileOutputStream(DB_PATH);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = myInput.read(buffer)) > 0) {
            myOutput.write(buffer, 0, length);
        }
        myOutput.flush();
        myOutput.close();
        myInput.close();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Category Table
        db.execSQL("CREATE TABLE Category (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE, " +
                "tiki_id TEXT, " +
                "url TEXT" +
                ")");

        // 2. Product Table
        db.execSQL("CREATE TABLE Product (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "original_price REAL, " +
                "promotional_price REAL, " +
                "image_url TEXT, " +
                "rating REAL, " +
                "description TEXT, " +
                "category_id INTEGER, " +
                "FOREIGN KEY(category_id) REFERENCES Category(id)" +
                ")");

        // 3. User Table
        db.execSQL("CREATE TABLE User (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL UNIQUE, " +
                "password TEXT NOT NULL, " +
                "full_name TEXT, " +
                "email TEXT, " +
                "phone TEXT, " +
                "address TEXT, " +
                "role TEXT DEFAULT 'customer'" +
                ")");

        // 4. Cart Table
        db.execSQL("CREATE TABLE Cart (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "product_id INTEGER, " +
                "quantity INTEGER, " +
                "FOREIGN KEY(user_id) REFERENCES User(id), " +
                "FOREIGN KEY(product_id) REFERENCES Product(id)" +
                ")");

        // 5. Orders Table
        db.execSQL("CREATE TABLE Orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "order_date TEXT, " +
                "total_amount REAL, " +
                "status TEXT, " +
                "FOREIGN KEY(user_id) REFERENCES User(id)" +
                ")");

        // 6. OrderDetail Table
        db.execSQL("CREATE TABLE OrderDetail (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER, " +
                "product_id INTEGER, " +
                "quantity INTEGER, " +
                "price REAL, " +
                "FOREIGN KEY(order_id) REFERENCES Orders(id), " +
                "FOREIGN KEY(product_id) REFERENCES Product(id)" +
                ")");

        // --- SEED DATA ---
        seedDatabase(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS OrderDetail");
        db.execSQL("DROP TABLE IF EXISTS Orders");
        db.execSQL("DROP TABLE IF EXISTS Cart");
        db.execSQL("DROP TABLE IF EXISTS User");
        db.execSQL("DROP TABLE IF EXISTS Product");
        db.execSQL("DROP TABLE IF EXISTS Category");
        onCreate(db);
    }

    private void seedDatabase(SQLiteDatabase db) {
        try {
            // Seed 10 Users (with phone, address, role as required by spec)
            String[] phones = {"0901111111", "0902222222", "0903333333", "0904444444", "0905555555",
                    "0906666666", "0907777777", "0908888888", "0909999999", "0900000000"};
            String[] addresses = {
                    "123 Nguyễn Huệ, Q.1, TP.HCM", "45 Lê Lợi, Q.3, TP.HCM",
                    "67 Trần Hưng Đạo, Q.5, TP.HCM", "89 Đinh Tiên Hoàng, Q.Bình Thạnh, TP.HCM",
                    "12 Cộng Hòa, Q.Tân Bình, TP.HCM", "34 Hoàng Văn Thụ, Q.Phú Nhuận, TP.HCM",
                    "56 Điện Biên Phủ, Q.Bình Thạnh, TP.HCM", "78 Võ Văn Tần, Q.3, TP.HCM",
                    "90 Nam Kỳ Khởi Nghĩa, Q.1, TP.HCM", "11 Pasteur, Q.1, TP.HCM"
            };
            for (int i = 1; i <= 10; i++) {
                ContentValues userValues = new ContentValues();
                userValues.put("id", i);
                userValues.put("username", "user" + i);
                userValues.put("password", "123456");
                userValues.put("full_name", "Khách Hàng " + i);
                userValues.put("email", "user" + i + "@example.com");
                userValues.put("phone", phones[i - 1]);
                userValues.put("address", addresses[i - 1]);
                userValues.put("role", "customer");
                db.insertWithOnConflict("User", null, userValues, SQLiteDatabase.CONFLICT_REPLACE);
            }

            // Seed 1 Admin user
            ContentValues adminValues = new ContentValues();
            adminValues.put("id", 99);
            adminValues.put("username", "admin");
            adminValues.put("password", "admin123");
            adminValues.put("full_name", "Quản Trị Viên");
            adminValues.put("email", "admin@ainhi.shop");
            adminValues.put("phone", "0999999999");
            adminValues.put("address", "Căn cứ Admin, TP.HCM");
            adminValues.put("role", "admin");
            db.insertWithOnConflict("User", null, adminValues, SQLiteDatabase.CONFLICT_REPLACE);

            // Seed 10 Categories (with tiki_id and url as required by spec)
            String[] categories = {
                    "Nhà Sách Tiki", "Nhà Cửa Đời Sống", "Điện Thoại - Tablet",
                    "Đồ Chơi Mẹ & Bé", "Thiết Bị Số", "Điện Gia Dụng",
                    "Làm Đẹp - Sức Khỏe", "Ô Tô - Xe Máy", "Thời Trang Nữ", "Bách Hóa Online"
            };
            int[] categoryIds = {8322, 1883, 1789, 2549, 1815, 1882, 1520, 8594, 931, 4384};
            String[] categoryUrls = {
                    "https://tiki.vn/nha-sach-tiki/c8322",
                    "https://tiki.vn/nha-cua-doi-song/c1883",
                    "https://tiki.vn/dien-thoai-may-tinh-bang/c1789",
                    "https://tiki.vn/do-choi-me-be/c2549",
                    "https://tiki.vn/thiet-bi-kts-phu-kien-so/c1815",
                    "https://tiki.vn/dien-gia-dung/c1882",
                    "https://tiki.vn/lam-dep-suc-khoe/c1520",
                    "https://tiki.vn/o-to-xe-may-xe-dap/c8594",
                    "https://tiki.vn/thoi-trang-nu/c931",
                    "https://tiki.vn/bach-hoa-online/c4384"
            };
            for (int i = 0; i < categories.length; i++) {
                ContentValues catValues = new ContentValues();
                catValues.put("id", categoryIds[i]);
                catValues.put("name", categories[i]);
                catValues.put("tiki_id", String.valueOf(categoryIds[i]));
                catValues.put("url", categoryUrls[i]);
                db.insertWithOnConflict("Category", null, catValues, SQLiteDatabase.CONFLICT_REPLACE);
            }

            // Seed 10 Products (at least 1 per category, some categories get more)
            // Product Name, Original Price, Promo Price, Image, Rating, Category ID
            String[][] mockProducts = {
                    {"Sách Đắc Nhân Tâm", "120000", "79000", "https://salt.tikicdn.com/ts/product/c3/91/9f/fa0afa86c4a92c4cd71dcfcc8513b632.jpg", "4.8", "8322", "Cuốn sách hay nhất mọi thời đại về đắc nhân tâm."},
                    {"Bộ Lau Nhà 360 Độ", "350000", "249000", "https://salt.tikicdn.com/ts/product/f0/cb/cb/4d3e8e82ef6ee0ee7ff0eeb7b3fe65c8.jpg", "4.5", "1883", "Cây lau nhà tự vắt thông minh, xoay 360 độ tiện lợi."},
                    {"Điện thoại Samsung Galaxy A05", "3090000", "2690000", "https://salt.tikicdn.com/ts/product/de/13/2b/969f1092e071c36087d0e405a41cf124.jpg", "4.6", "1789", "Màn hình lớn 6.7 inch cực sắc nét, pin 5000mAh dùng cả ngày."},
                    {"Tã Quần Bobby Size L 68 Miếng", "420000", "319000", "https://salt.tikicdn.com/ts/product/88/ab/5c/0d908200b3e551322ab590ef5950d604.jpg", "4.7", "2549", "Tã quần Bobby lõi nén cotton-soft mỏng nhẹ, thấm hút vượt trội."},
                    {"Tai Nghe Bluetooth Chụp Tai Havit", "550000", "299000", "https://salt.tikicdn.com/ts/product/f4/19/2f/18e547ff566df39e248b11155cc0852e.jpg", "4.3", "1815", "Tai nghe chụp tai Havit H2232D âm thanh bass cực đỉnh."},
                    {"Nồi Chiên Không Dầu Sunhouse", "1990000", "1190000", "https://salt.tikicdn.com/ts/product/b6/2a/3a/0d0279c6563bbfe65a19bb6cdab9bb6f.jpg", "4.4", "1882", "Dung tích lớn 6L, công nghệ Rapid Air giảm 80% dầu mỡ dư thừa."},
                    {"Sữa Rửa Mặt Cetaphil 500ml", "380000", "285000", "https://salt.tikicdn.com/ts/product/e1/91/9f/fa0afa86c4a92c4cd71dcfcc8513b632.jpg", "4.9", "1520", "Sữa rửa mặt dịu lành cho da nhạy cảm, làm sạch sâu, giữ ẩm."},
                    {"Mũ Bảo Hiểm Nửa Đầu Andes", "280000", "199000", "https://salt.tikicdn.com/ts/product/40/0d/18/f726cb3dbfe65a19bb6cdab9bb6fa077.jpg", "4.5", "8594", "Mũ bảo hiểm Andes chính hãng bảo vệ an toàn cho bạn."},
                    {"Đầm Váy Hoa Voan Nữ Dáng Xoè", "250000", "159000", "https://salt.tikicdn.com/ts/product/7e/15/8e/3ffdb7dbfafd5f8330783e1df20747f6.jpg", "4.2", "931", "Đầm voan hoa nhí dáng xoè sang chảnh đi chơi dạo phố."},
                    {"Nước Giặt Omo Matic 3.6kg", "210000", "175000", "https://salt.tikicdn.com/ts/product/2e/ff/3d/00941c9eb338ea62a47d5b1e042843d8.jpg", "4.7", "4384", "Xoáy bay vết bẩn cứng đầu ngay trong lồng giặt, hương thơm mát."},
                    {"Sách Thói Quen Thứ 8", "160000", "99000", "https://salt.tikicdn.com/ts/product/1c/aa/8b/d4a85924758b5c36f3b1c43b6843f52d.jpg", "4.9", "8322", "Cuốn sách khai phá tiềm năng vô hạn của bản thân."},
                    {"Bộ Bát Đĩa Sứ Minh Long", "850000", "599000", "https://salt.tikicdn.com/ts/product/9d/28/7f/d5a6b58f21fbcad0d201480c987f8defe.jpg", "4.7", "1883", "Bát đĩa sứ cao cấp Minh Long sáng bóng, bền đẹp, sang trọng."}
            };

            for (int i = 0; i < mockProducts.length; i++) {
                ContentValues prodValues = new ContentValues();
                prodValues.put("id", i + 1);
                prodValues.put("name", mockProducts[i][0]);
                prodValues.put("original_price", Double.parseDouble(mockProducts[i][1]));
                prodValues.put("promotional_price", Double.parseDouble(mockProducts[i][2]));
                prodValues.put("image_url", mockProducts[i][3]);
                prodValues.put("rating", Double.parseDouble(mockProducts[i][4]));
                prodValues.put("category_id", Integer.parseInt(mockProducts[i][5]));
                prodValues.put("description", mockProducts[i][6]);
                db.insertWithOnConflict("Product", null, prodValues, SQLiteDatabase.CONFLICT_REPLACE);
            }

            // Seed 10 Cart items (spread over users)
            for (int i = 1; i <= 10; i++) {
                ContentValues cartValues = new ContentValues();
                cartValues.put("id", i);
                cartValues.put("user_id", (i % 10) + 1); // User 1 to 10
                cartValues.put("product_id", (i % 12) + 1); // Product 1 to 12
                cartValues.put("quantity", (i % 3) + 1); // Qty 1 to 3
                db.insertWithOnConflict("Cart", null, cartValues, SQLiteDatabase.CONFLICT_REPLACE);
            }

            // Seed 10 Paid Orders with details (Question 10 requires Admin to display paid orders)
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            for (int i = 1; i <= 10; i++) {
                int userId = i;
                int productId1 = (i % 12) + 1;
                int productId2 = ((i + 1) % 12) + 1;
                double price1 = 100000 * i;
                double price2 = 50000 * i;
                double total = price1 + price2;

                // Insert Orders
                ContentValues orderValues = new ContentValues();
                orderValues.put("id", i);
                orderValues.put("user_id", userId);
                orderValues.put("order_date", sdf.format(new Date(System.currentTimeMillis() - (10L - i) * 3600000))); // Spread in time
                orderValues.put("total_amount", total);
                orderValues.put("status", "Paid");
                db.insertWithOnConflict("Orders", null, orderValues, SQLiteDatabase.CONFLICT_REPLACE);

                // Insert OrderDetail 1
                ContentValues od1 = new ContentValues();
                od1.put("order_id", i);
                od1.put("product_id", productId1);
                od1.put("quantity", 1);
                od1.put("price", price1);
                db.insert("OrderDetail", null, od1);

                // Insert OrderDetail 2
                ContentValues od2 = new ContentValues();
                od2.put("order_id", i);
                od2.put("product_id", productId2);
                od2.put("quantity", 1);
                od2.put("price", price2);
                db.insert("OrderDetail", null, od2);
            }
            Log.d(TAG, "Database seeded successfully!");
        } catch (Exception e) {
            Log.e(TAG, "Error seeding database: " + e.getMessage());
        }
    }

    // --- USER MANAGEMENT ---
    public long registerUser(String username, String password, String fullName, String email) {
        return registerUserFull(username, password, fullName, email, "", "");
    }

    public long registerUserFull(String username, String password, String fullName, String email, String phone, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("password", password);
        values.put("full_name", fullName);
        values.put("email", email);
        values.put("phone", phone);
        values.put("address", address);
        values.put("role", "customer");
        return db.insert("User", null, values);
    }

    public int authenticateUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM User WHERE username = ? AND password = ?", new String[]{username, password});
        int userId = -1;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                userId = cursor.getInt(0);
            }
            cursor.close();
        }
        return userId;
    }

    /** Returns the role string ('customer' or 'admin') for a given userId, or 'customer' as default. */
    public String getUserRole(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM User WHERE id = ?", new String[]{String.valueOf(userId)});
        String role = "customer";
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String r = cursor.getString(0);
                if (r != null && !r.isEmpty()) role = r;
            }
            cursor.close();
        }
        return role;
    }

    public Cursor getUserDetails(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM User WHERE id = ?", new String[]{String.valueOf(userId)});
    }

    // --- CATEGORIES ---
    public void insertCategory(int id, String name, String tikId, String url) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("name", name);
        values.put("tiki_id", tikId);
        values.put("url", url);
        db.insertWithOnConflict("Category", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public Cursor getAllCategories() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM Category ORDER BY name ASC", null);
    }

    // --- PRODUCTS ---
    public void insertProduct(int id, String name, double originalPrice, double promotionalPrice, String imageUrl, double rating, String description, int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("name", name);
        values.put("original_price", originalPrice);
        values.put("promotional_price", promotionalPrice);
        values.put("image_url", imageUrl);
        values.put("rating", rating);
        values.put("description", description);
        values.put("category_id", categoryId);
        db.insertWithOnConflict("Product", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    // Question 4 & 5: Lazy Loading, Keyword Search (LIKE), Price Range Filter
    public Cursor getProductsLazy(int categoryId, String searchKeyword, double minPrice, double maxPrice, int limit, int offset) {
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder sql = new StringBuilder("SELECT * FROM Product WHERE 1=1");
        
        // Category Filter
        if (categoryId != -1) {
            sql.append(" AND category_id = ").append(categoryId);
        }
        
        // Search Keyword
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            sql.append(" AND name LIKE ").append(android.database.DatabaseUtils.sqlEscapeString("%" + searchKeyword + "%"));
        }
        
        // Price Filter
        if (minPrice >= 0) {
            sql.append(" AND promotional_price >= ").append(minPrice);
        }
        if (maxPrice > 0 && maxPrice >= minPrice) {
            sql.append(" AND promotional_price <= ").append(maxPrice);
        }
        
        // Sort & Limits
        sql.append(" ORDER BY id DESC LIMIT ").append(limit).append(" OFFSET ").append(offset);
        
        return db.rawQuery(sql.toString(), null);
    }

    // =====================================================================
    // CART MANAGEMENT — Question 6 (1.0 point)
    // Yêu cầu: INSERT, UPDATE (tăng/giảm qty), DELETE, kiểm tra trùng lặp
    // =====================================================================

    /**
     * Q6 — INSERT hoặc UPDATE cart:
     * Kiểm tra logic: nếu product_id đã tồn tại trong Cart của user
     *   → UPDATE quantity (không tạo row mới)
     * Nếu chưa tồn tại → INSERT row mới vào bảng Cart.
     */
    public boolean addToCart(int userId, int productId, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Kiểm tra xem sản phẩm đã tồn tại trong giỏ chưa
        Cursor cursor = db.rawQuery(
                "SELECT id, quantity FROM Cart WHERE user_id = ? AND product_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(productId)});

        boolean success;
        if (cursor != null && cursor.moveToFirst()) {
            // Sản phẩm ĐÃ có trong giỏ → UPDATE quantity (tăng thêm, không INSERT mới)
            int existingQuantity = cursor.getInt(1);
            int newQuantity = existingQuantity + quantity;
            ContentValues values = new ContentValues();
            values.put("quantity", newQuantity);
            int rows = db.update("Cart", values,
                    "user_id = ? AND product_id = ?",
                    new String[]{String.valueOf(userId), String.valueOf(productId)});
            success = rows > 0;
            cursor.close();
        } else {
            // Sản phẩm CHƯA có trong giỏ → INSERT row mới
            ContentValues values = new ContentValues();
            values.put("user_id",    userId);
            values.put("product_id", productId);
            values.put("quantity",   quantity);
            long rowId = db.insert("Cart", null, values);
            success = rowId != -1;
            if (cursor != null) cursor.close();
        }
        return success;
    }

    /**
     * Q6 — UPDATE quantity theo nút +/- trong giỏ hàng.
     * change = +1 (tăng) hoặc -1 (giảm).
     * Nếu quantity mới <= 0 → tự động DELETE row khỏi Cart.
     */
    public boolean updateCartQuantity(int userId, int productId, int change) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, quantity FROM Cart WHERE user_id = ? AND product_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(productId)});

        if (cursor != null && cursor.moveToFirst()) {
            int newQuantity = cursor.getInt(1) + change;
            cursor.close();
            if (newQuantity <= 0) {
                // quantity = 0 → DELETE row khỏi Cart
                return removeFromCart(userId, productId);
            } else {
                // quantity > 0 → UPDATE quantity mới
                ContentValues values = new ContentValues();
                values.put("quantity", newQuantity);
                int rows = db.update("Cart", values,
                        "user_id = ? AND product_id = ?",
                        new String[]{String.valueOf(userId), String.valueOf(productId)});
                return rows > 0;
            }
        }
        if (cursor != null) cursor.close();
        return false;
    }

    /**
     * Q6 — DELETE: xóa một sản phẩm khỏi giỏ hàng.
     */
    public boolean removeFromCart(int userId, int productId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("Cart",
                "user_id = ? AND product_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(productId)});
        return rows > 0;
    }

    /**
     * Q6 — SELECT: lấy toàn bộ cart items của user, JOIN với Product để lấy tên và giá.
     */
    public Cursor getCartItems(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT c.quantity, p.id AS product_id, p.name, p.promotional_price, p.image_url " +
                "FROM Cart c JOIN Product p ON c.product_id = p.id " +
                "WHERE c.user_id = ?", new String[]{String.valueOf(userId)});
    }


    // --- CHECKOUT TRANSACTION (Question 7) ---
    // Sequence: Save to Orders → Copy Cart→OrderDetail → Delete Cart (atomic transaction)
    public boolean checkoutCart(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Fetch all items in the user's cart
            Cursor cursor = db.rawQuery(
                    "SELECT c.product_id, c.quantity, p.promotional_price " +
                    "FROM Cart c JOIN Product p ON c.product_id = p.id " +
                    "WHERE c.user_id = ?",
                    new String[]{String.valueOf(userId)});

            if (cursor == null || cursor.getCount() == 0) {
                if (cursor != null) cursor.close();
                return false; // Empty cart — nothing to checkout
            }

            // 2. Read all cart rows into memory (Android cursor is forward-only)
            double totalAmount = 0;
            java.util.List<int[]> cartRows = new java.util.ArrayList<>(); // [productId, quantity, price*100]
            java.util.List<Double> prices = new java.util.ArrayList<>();
            while (cursor.moveToNext()) {
                int productId = cursor.getInt(0);
                int quantity  = cursor.getInt(1);
                double price  = cursor.getDouble(2);
                totalAmount  += price * quantity;
                cartRows.add(new int[]{productId, quantity});
                prices.add(price);
            }
            cursor.close();

            // 3. INSERT into Orders table
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            ContentValues orderValues = new ContentValues();
            orderValues.put("user_id",      userId);
            orderValues.put("order_date",   sdf.format(new Date()));
            orderValues.put("total_amount", totalAmount);
            orderValues.put("status",       "Paid");
            long orderId = db.insert("Orders", null, orderValues);
            if (orderId == -1) return false;

            // 4. Transfer Cart → OrderDetail
            for (int i = 0; i < cartRows.size(); i++) {
                int productId = cartRows.get(i)[0];
                int quantity  = cartRows.get(i)[1];
                double price  = prices.get(i);

                ContentValues detailValues = new ContentValues();
                detailValues.put("order_id",   orderId);
                detailValues.put("product_id", productId);
                detailValues.put("quantity",   quantity);
                detailValues.put("price",      price);
                long detailId = db.insert("OrderDetail", null, detailValues);
                if (detailId == -1) return false;
            }

            // 5. DELETE old data in Cart for this user
            db.delete("Cart", "user_id = ?", new String[]{String.valueOf(userId)});

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Checkout failed: " + e.getMessage());
            return false;
        } finally {
            db.endTransaction();
        }
    }

    // --- STATISTICS AND DATA MANAGEMENT ---

    // Question 8: Analyzing Price Structure by Category
    public Cursor getPriceAnalysisReport() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT c.name AS category_name, " +
                "AVG(p.promotional_price) AS avg_price, " +
                "MIN(p.promotional_price) AS min_price, " +
                "MAX(p.promotional_price) AS max_price " +
                "FROM Category c JOIN Product p ON c.id = p.category_id " +
                "GROUP BY c.id, c.name", null);
    }

    // Question 9: Filtering Potential Products (Highest discount and rating >= 4.0)
    public Cursor getTop10PotentialProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT name, " +
                "original_price AS old_price, " +
                "promotional_price AS new_price, " +
                "(original_price - promotional_price) AS saved_amount, " +
                "rating " +
                "FROM Product " +
                "WHERE rating >= 4.0 " +
                "AND original_price > promotional_price " +
                "ORDER BY saved_amount DESC " +
                "LIMIT 10", null);
    }

    // Question 10: Order Management for Admin (Paid Orders, Paginated)
    public Cursor getPaidOrdersPaginated(int limit, int offset) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Q10: JOIN Orders with User, filter paid, paginate with LIMIT OFFSET
        return db.rawQuery("SELECT o.id AS order_id, " +
                "o.order_date, " +
                "o.total_amount, " +
                "o.status, " +
                "u.username, " +
                "u.full_name, " +
                "u.phone " +
                "FROM Orders o JOIN User u ON o.user_id = u.id " +
                "WHERE o.status = 'Paid' " +
                "ORDER BY o.order_date DESC " +
                "LIMIT ? OFFSET ?", new String[]{String.valueOf(limit), String.valueOf(offset)});
    }

    // =====================================================================
    // DATABASE EXPORT — Admin utility
    // Sao chép working database (internal storage) → Downloads folder
    // để admin có thể mở bằng DB Browser for SQLite và kiểm tra dữ liệu
    // =====================================================================

    /** Trả về đường dẫn thực của database đang chạy (internal storage) */
    public String getDbPath() {
        return DB_PATH;
    }

    /**
     * Export working database sang thư mục External Files của ứng dụng:
     * Android/data/com.example.myapplication/files/ecommerce_export.db
     * Thư mục này không cần xin quyền lưu trữ từ Android 10+ và hiển thị rõ ràng trong Device File Explorer.
     * @return path của file xuất, hoặc null nếu thất bại
     */
    public String exportDatabase() {
        try {
            // Đảm bảo đóng kết nối để ghi hết dữ liệu tạm từ RAM vào file
            this.getWritableDatabase().close();

            java.io.File sourceDb = new java.io.File(DB_PATH);
            if (!sourceDb.exists()) return null;

            // Lấy thư mục External Files của ứng dụng
            java.io.File destDir = myContext.getExternalFilesDir(null);
            if (destDir == null) return null;
            if (!destDir.exists()) {
                destDir.mkdirs();
            }

            java.io.File destDb = new java.io.File(destDir, "ecommerce_export.db");

            java.io.InputStream in   = new java.io.FileInputStream(sourceDb);
            java.io.OutputStream out = new java.io.FileOutputStream(destDb);
            byte[] buffer = new byte[4096];
            int len;
            while ((len = in.read(buffer)) > 0) out.write(buffer, 0, len);
            out.flush();
            out.close();
            in.close();

            Log.d(TAG, "DB exported to project assets: " + destDb.getAbsolutePath());
            return destDb.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "Export failed: " + e.getMessage());
            return null;
        }
    }
}

