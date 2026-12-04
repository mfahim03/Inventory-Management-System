package com.myname.backend.config;

import com.myname.backend.model.Product;
import com.myname.backend.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Inserts 50 sample products for development.
 *
 * Only runs when app.seed.products=true, so put that line in
 * application-local.properties and never in the committed file or on a server.
 * It also does nothing if the products table already has data.
 */
@Component
@ConditionalOnProperty(name = "app.seed.products", havingValue = "true")
public class ProductSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    public ProductSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            System.out.println("Skipping product seed: products table is not empty.");
            return;
        }

        List<Product> products = new ArrayList<>();
        add(products, "ELE-001", "Wireless Mouse", "Electronics", "25.90", 120, 30);
        add(products, "ELE-002", "Mechanical Keyboard", "Electronics", "189.00", 45, 15);
        add(products, "ELE-003", "USB-C Hub 7-in-1", "Electronics", "99.00", 8, 10);
        add(products, "ELE-004", "27-inch Monitor", "Electronics", "749.00", 22, 5);
        add(products, "ELE-005", "Webcam HD 1080p", "Electronics", "129.00", 0, 10);
        add(products, "ELE-006", "Laptop Stand", "Electronics", "59.00", 60, 15);
        add(products, "ELE-007", "Bluetooth Headset", "Electronics", "215.00", 33, 10);
        add(products, "ELE-008", "Portable SSD 1TB", "Electronics", "359.00", 14, 8);
        add(products, "ELE-009", "HDMI Cable 2m", "Electronics", "19.90", 200, 50);
        add(products, "ELE-010", "Power Strip 6-Way", "Electronics", "35.50", 75, 20);
        add(products, "OFF-001", "A4 Copier Paper 500 Sheets", "Office Supplies", "14.90", 300, 100);
        add(products, "OFF-002", "Ballpoint Pens (Box of 50)", "Office Supplies", "21.00", 90, 25);
        add(products, "OFF-003", "Stapler Heavy Duty", "Office Supplies", "18.50", 40, 10);
        add(products, "OFF-004", "Staples No.10 (Box)", "Office Supplies", "3.50", 6, 30);
        add(products, "OFF-005", "Sticky Notes 3x3 (12 Pack)", "Office Supplies", "12.90", 150, 40);
        add(products, "OFF-006", "Whiteboard Markers (Set of 8)", "Office Supplies", "17.90", 55, 20);
        add(products, "OFF-007", "File Folders (Pack of 25)", "Office Supplies", "24.00", 70, 20);
        add(products, "OFF-008", "Binder Clips Assorted", "Office Supplies", "8.90", 180, 40);
        add(products, "OFF-009", "Correction Tape (Pack of 5)", "Office Supplies", "9.50", 12, 15);
        add(products, "OFF-010", "Desk Organizer", "Office Supplies", "32.00", 28, 10);
        add(products, "FUR-001", "Ergonomic Office Chair", "Furniture", "549.00", 12, 5);
        add(products, "FUR-002", "Standing Desk 1.4m", "Furniture", "1290.00", 6, 3);
        add(products, "FUR-003", "Filing Cabinet 3-Drawer", "Furniture", "389.00", 9, 4);
        add(products, "FUR-004", "Bookshelf 5-Tier", "Furniture", "275.00", 15, 5);
        add(products, "FUR-005", "Meeting Table 6-Seater", "Furniture", "899.00", 2, 3);
        add(products, "FUR-006", "Adjustable Footrest", "Furniture", "69.00", 25, 8);
        add(products, "FUR-007", "Monitor Arm Single", "Furniture", "145.00", 0, 6);
        add(products, "FUR-008", "Visitor Chair", "Furniture", "159.00", 20, 6);
        add(products, "FUR-009", "Whiteboard 120x90cm", "Furniture", "189.00", 11, 4);
        add(products, "FUR-010", "Cabinet Lock Set", "Furniture", "22.00", 35, 10);
        add(products, "CLN-001", "Hand Sanitizer 500ml", "Cleaning", "11.90", 240, 60);
        add(products, "CLN-002", "Disinfectant Spray 400ml", "Cleaning", "13.50", 110, 40);
        add(products, "CLN-003", "Microfibre Cloths (Pack of 10)", "Cleaning", "15.90", 85, 25);
        add(products, "CLN-004", "Floor Cleaner 1L", "Cleaning", "9.90", 4, 30);
        add(products, "CLN-005", "Trash Bags Large (Pack of 30)", "Cleaning", "8.50", 160, 50);
        add(products, "CLN-006", "Paper Towels (6 Rolls)", "Cleaning", "16.90", 95, 30);
        add(products, "CLN-007", "Tissue Boxes (Pack of 5)", "Cleaning", "10.90", 210, 60);
        add(products, "CLN-008", "Glass Cleaner 500ml", "Cleaning", "7.90", 70, 20);
        add(products, "CLN-009", "Dish Soap 750ml", "Cleaning", "6.50", 130, 30);
        add(products, "CLN-010", "Hand Soap Refill 5L", "Cleaning", "28.00", 18, 10);
        add(products, "PKG-001", "Cardboard Box Small (Bundle of 20)", "Packaging", "22.00", 80, 20);
        add(products, "PKG-002", "Cardboard Box Large (Bundle of 10)", "Packaging", "28.00", 50, 15);
        add(products, "PKG-003", "Packing Tape Roll", "Packaging", "4.90", 260, 80);
        add(products, "PKG-004", "Bubble Wrap 50m", "Packaging", "38.00", 16, 10);
        add(products, "PKG-005", "Shipping Labels A6 (Roll of 500)", "Packaging", "26.00", 0, 12);
        add(products, "PKG-006", "Stretch Film 500mm", "Packaging", "31.00", 24, 10);
        add(products, "PKG-007", "Courier Bags A4 (Pack of 100)", "Packaging", "29.00", 65, 20);
        add(products, "PKG-008", "Permanent Markers (Box of 12)", "Packaging", "19.00", 9, 10);
        add(products, "PKG-009", "Heavy Duty Scissors", "Packaging", "12.90", 42, 10);
        add(products, "PKG-010", "Box Cutter Knife", "Packaging", "6.90", 88, 20);

        productRepository.saveAll(products);
        System.out.println("Seeded " + products.size() + " sample products.");
    }

    private void add(List<Product> list, String sku, String name, String category,
                     String price, int quantity, int reorderLevel) {
        Product p = new Product();
        p.setSku(sku);
        p.setName(name);
        p.setCategory(category);
        p.setPrice(new BigDecimal(price));
        p.setQuantity(quantity);
        p.setReorderLevel(reorderLevel);
        list.add(p);
    }
}
