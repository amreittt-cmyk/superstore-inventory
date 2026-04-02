package com.superstore.inventory.config;

import com.superstore.inventory.dto.ProductRequest;
import com.superstore.inventory.dto.PurchaseItemRequest;
import com.superstore.inventory.dto.PurchaseRequest;
import com.superstore.inventory.dto.SupplierRequest;
import com.superstore.inventory.model.Product;
import com.superstore.inventory.model.Role;
import com.superstore.inventory.model.Customer;
import com.superstore.inventory.repository.CustomerRepository;
import com.superstore.inventory.repository.ProductRepository;
import com.superstore.inventory.repository.SupplierRepository;
import com.superstore.inventory.repository.UserRepository;
import com.superstore.inventory.service.ProductService;
import com.superstore.inventory.service.PurchaseService;
import com.superstore.inventory.service.SupplierService;
import com.superstore.inventory.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UserRepository userRepository,
                               SupplierRepository supplierRepository,
                               CustomerRepository customerRepository,
                               ProductRepository productRepository,
                               UserService userService,
                               SupplierService supplierService,
                               ProductService productService,
                               PurchaseService purchaseService) {
        return args -> {
            if (userRepository.count() == 0) {
                userService.createUser("admin", "Admin@123", Role.ADMIN);
                userService.createUser("manager", "Manager@123", Role.MANAGER);
                userService.createUser("staff", "Staff@123", Role.STAFF);
            }

            if (supplierRepository.count() == 0) {
                supplierService.create(new SupplierRequest("Fresh Harvest Produce Co.", "555-1001", "12 Orchard Road"));
                supplierService.create(new SupplierRequest("Daily Dairy Wholesale", "555-1002", "98 Creamery Lane"));
                supplierService.create(new SupplierRequest("Pantry Source Distribution", "555-1003", "15 Market Loop"));
                supplierService.create(new SupplierRequest("Northern Frozen Foods", "555-1004", "88 Cold Storage Blvd"));
                supplierService.create(new SupplierRequest("Clean Living Supplies", "555-1005", "204 Industrial Park"));
                supplierService.create(new SupplierRequest("Bright Home Essentials", "555-1006", "52 Home Center Ave"));
                supplierService.create(new SupplierRequest("Prime Personal Care Ltd.", "555-1007", "77 Wellness Street"));
                supplierService.create(new SupplierRequest("Family Basics Apparel", "555-1008", "44 Garment Drive"));
                supplierService.create(new SupplierRequest("Smart Tech Retail Supply", "555-1009", "301 Device Plaza"));
                supplierService.create(new SupplierRequest("Happy Paws Wholesale", "555-1010", "6 Pet Care Court"));
                supplierService.create(new SupplierRequest("Tiny Steps Baby Goods", "555-1011", "19 Nursery Park"));
                supplierService.create(new SupplierRequest("AutoPro Garage Supply", "555-1012", "501 Service Road"));
            }

            if (customerRepository.count() == 0) {
                customerRepository.save(customer("CUS-100001", "Walk-In Retail", "555-2010", "walkin@superstore.local", 0));
                customerRepository.save(customer("CUS-100002", "Olivia Carter", "555-2011", "olivia.carter@example.com", 185));
                customerRepository.save(customer("CUS-100003", "Daniel Brooks", "555-2012", "daniel.brooks@example.com", 240));
                customerRepository.save(customer("CUS-100004", "Sophia Nguyen", "555-2013", "sophia.nguyen@example.com", 410));
                customerRepository.save(customer("CUS-100005", "Mason Reed", "555-2014", "mason.reed@example.com", 75));
                customerRepository.save(customer("CUS-100006", "Ava Patel", "555-2015", "ava.patel@example.com", 320));
                customerRepository.save(customer("CUS-100007", "Ethan Walker", "555-2016", "ethan.walker@example.com", 90));
                customerRepository.save(customer("CUS-100008", "Isabella Turner", "555-2017", "isabella.turner@example.com", 260));
            }

            if (productRepository.count() == 0) {
                Map<String, Long> supplierIds = supplierService.findAll().stream()
                    .collect(Collectors.toMap(s -> s.getName(), s -> s.getId()));

                for (ProductSeed seed : buildRetailCatalog()) {
                    productService.create(new ProductRequest(
                        seed.name(),
                        seed.sku(),
                        seed.brand(),
                        seed.category(),
                        seed.unit(),
                        seed.aisle(),
                        seed.price(),
                        seed.costPrice(),
                        seed.quantity(),
                        seed.lowStockThreshold(),
                        seed.reorderQuantity(),
                        seed.barcode(),
                        true,
                        supplierIds.get(seed.supplierName())
                    ));
                }

                List<Product> products = productRepository.findAll();
                List<PurchaseItemRequest> firstWave = new ArrayList<>();
                List<PurchaseItemRequest> secondWave = new ArrayList<>();

                for (int i = 0; i < Math.min(8, products.size()); i++) {
                    Product product = products.get(i);
                    firstWave.add(new PurchaseItemRequest(product.getId(), BigDecimal.valueOf(12L + i), product.getCostPrice()));
                }
                for (int i = 8; i < Math.min(16, products.size()); i++) {
                    Product product = products.get(i);
                    secondWave.add(new PurchaseItemRequest(product.getId(), BigDecimal.valueOf(8L + i), product.getCostPrice()));
                }

                if (!firstWave.isEmpty()) {
                    purchaseService.createPurchase(new PurchaseRequest(firstWave));
                }
                if (!secondWave.isEmpty()) {
                    purchaseService.createPurchase(new PurchaseRequest(secondWave));
                }
            }
        };
    }

    private List<ProductSeed> buildRetailCatalog() {
        return List.of(
            seed("Bananas", "PRO-BAN-001", "Fresh Harvest", "Produce", "kg", "A1", "Fresh Harvest Produce Co.", "8800000000001", "1.89", "1.10", 90, 25, 60),
            seed("Red Apples", "PRO-APP-001", "Fresh Harvest", "Produce", "kg", "A1", "Fresh Harvest Produce Co.", "8800000000002", "2.79", "1.70", 70, 20, 50),
            seed("Roma Tomatoes", "PRO-TOM-001", "Fresh Harvest", "Produce", "kg", "A2", "Fresh Harvest Produce Co.", "8800000000003", "3.49", "2.10", 50, 16, 40),
            seed("Potatoes 5lb", "PRO-POT-001", "Farm Select", "Produce", "bag", "A2", "Fresh Harvest Produce Co.", "8800000000004", "4.99", "3.20", 45, 12, 24),
            seed("Onions 3lb", "PRO-ONI-001", "Farm Select", "Produce", "bag", "A2", "Fresh Harvest Produce Co.", "8800000000005", "3.29", "2.00", 36, 12, 24),
            seed("Spinach 250g", "PRO-SPI-001", "Garden Day", "Produce", "pack", "A3", "Fresh Harvest Produce Co.", "8800000000006", "2.99", "1.75", 28, 10, 20),

            seed("Whole Milk 1L", "DAI-MLK-001", "Daily Dairy", "Dairy", "bottle", "B1", "Daily Dairy Wholesale", "8800000000101", "3.25", "2.10", 55, 18, 36),
            seed("Low Fat Milk 1L", "DAI-MLK-002", "Daily Dairy", "Dairy", "bottle", "B1", "Daily Dairy Wholesale", "8800000000102", "3.25", "2.10", 48, 18, 36),
            seed("Greek Yogurt 500g", "DAI-YOG-001", "Cream Valley", "Dairy", "cup", "B2", "Daily Dairy Wholesale", "8800000000103", "4.99", "3.10", 30, 10, 18),
            seed("Cheddar Cheese 400g", "DAI-CHS-001", "Cream Valley", "Dairy", "pack", "B2", "Daily Dairy Wholesale", "8800000000104", "5.99", "3.85", 24, 8, 16),
            seed("Butter 250g", "DAI-BUT-001", "Golden Spread", "Dairy", "pack", "B3", "Daily Dairy Wholesale", "8800000000105", "4.49", "2.95", 26, 8, 18),
            seed("Large Eggs 12ct", "DAI-EGG-001", "Country Brown", "Dairy", "carton", "B3", "Daily Dairy Wholesale", "8800000000106", "4.79", "3.05", 38, 12, 24),

            seed("Rice 5kg", "PAN-RIC-001", "Pantry Source", "Grocery", "bag", "C1", "Pantry Source Distribution", "8800000000201", "12.99", "8.95", 34, 10, 20),
            seed("All Purpose Flour 2kg", "PAN-FLR-001", "Home Baker", "Grocery", "bag", "C1", "Pantry Source Distribution", "8800000000202", "4.99", "3.05", 40, 12, 24),
            seed("Sugar 2kg", "PAN-SUG-001", "Pantry Source", "Grocery", "bag", "C1", "Pantry Source Distribution", "8800000000203", "4.59", "2.80", 44, 12, 24),
            seed("Cooking Oil 2L", "PAN-OIL-001", "SunKitchen", "Grocery", "bottle", "C2", "Pantry Source Distribution", "8800000000204", "8.99", "6.10", 32, 10, 18),
            seed("Pasta Spaghetti 500g", "PAN-PAS-001", "Pasta House", "Grocery", "pack", "C2", "Pantry Source Distribution", "8800000000205", "2.29", "1.20", 65, 20, 40),
            seed("Tomato Sauce 680g", "PAN-SAU-001", "Pantry Source", "Grocery", "jar", "C2", "Pantry Source Distribution", "8800000000206", "3.19", "1.95", 42, 12, 24),
            seed("Corn Flakes 500g", "PAN-CER-001", "Morning Bowl", "Breakfast", "box", "C3", "Pantry Source Distribution", "8800000000207", "4.89", "2.90", 28, 10, 20),
            seed("Peanut Butter 1kg", "PAN-PNB-001", "NutRich", "Breakfast", "jar", "C3", "Pantry Source Distribution", "8800000000208", "6.49", "4.10", 24, 8, 16),
            seed("Instant Coffee 200g", "PAN-COF-001", "Wake Up", "Beverages", "jar", "C4", "Pantry Source Distribution", "8800000000209", "8.99", "5.80", 22, 8, 14),
            seed("Tea Bags 100ct", "PAN-TEA-001", "Morning Leaf", "Beverages", "box", "C4", "Pantry Source Distribution", "8800000000210", "5.49", "3.15", 24, 8, 14),

            seed("Frozen Pizza Margherita", "FRZ-PIZ-001", "Quick Oven", "Frozen", "box", "D1", "Northern Frozen Foods", "8800000000301", "7.99", "5.10", 20, 8, 14),
            seed("Chicken Nuggets 1kg", "FRZ-CHK-001", "Quick Oven", "Frozen", "bag", "D1", "Northern Frozen Foods", "8800000000302", "9.99", "6.80", 20, 8, 12),
            seed("Mixed Vegetables 1kg", "FRZ-VEG-001", "Cool Crop", "Frozen", "bag", "D2", "Northern Frozen Foods", "8800000000303", "4.99", "3.10", 18, 8, 12),
            seed("Vanilla Ice Cream 1.5L", "FRZ-ICE-001", "Cream Cloud", "Frozen", "tub", "D2", "Northern Frozen Foods", "8800000000304", "6.99", "4.20", 16, 6, 10),

            seed("Sliced Bread", "BAK-BRD-001", "Bake House", "Bakery", "loaf", "E1", "Pantry Source Distribution", "8800000000401", "2.79", "1.45", 40, 12, 30),
            seed("Burger Buns 8ct", "BAK-BUN-001", "Bake House", "Bakery", "pack", "E1", "Pantry Source Distribution", "8800000000402", "3.19", "1.70", 24, 8, 16),
            seed("Chocolate Muffins 4ct", "BAK-MUF-001", "Bake House", "Bakery", "pack", "E2", "Pantry Source Distribution", "8800000000403", "4.49", "2.55", 18, 6, 12),

            seed("Cola 2L", "BEV-COL-001", "FizzUp", "Beverages", "bottle", "F1", "Pantry Source Distribution", "8800000000501", "2.49", "1.20", 52, 16, 30),
            seed("Orange Juice 1.5L", "BEV-JUI-001", "SunSip", "Beverages", "bottle", "F1", "Pantry Source Distribution", "8800000000502", "4.29", "2.65", 28, 10, 18),
            seed("Mineral Water 24ct", "BEV-WAT-001", "Clear Spring", "Beverages", "case", "F2", "Pantry Source Distribution", "8800000000503", "5.99", "3.20", 26, 10, 18),
            seed("Sports Drink 750ml", "BEV-SPR-001", "HydraGo", "Beverages", "bottle", "F2", "Pantry Source Distribution", "8800000000504", "1.99", "1.05", 36, 12, 24),

            seed("Potato Chips 200g", "SNK-CHP-001", "Crunch Day", "Snacks", "bag", "G1", "Pantry Source Distribution", "8800000000601", "3.49", "1.95", 34, 10, 24),
            seed("Chocolate Cookies 300g", "SNK-COO-001", "Sweet Crunch", "Snacks", "pack", "G1", "Pantry Source Distribution", "8800000000602", "3.99", "2.20", 30, 10, 20),
            seed("Salted Peanuts 500g", "SNK-NUT-001", "NutRich", "Snacks", "pack", "G2", "Pantry Source Distribution", "8800000000603", "4.99", "2.95", 20, 8, 14),
            seed("Protein Bars 6ct", "SNK-PRT-001", "FitFuel", "Snacks", "box", "G2", "Pantry Source Distribution", "8800000000604", "6.99", "4.05", 18, 6, 12),

            seed("Laundry Detergent 2L", "HOU-LAU-001", "Clean Living", "Household", "bottle", "H1", "Clean Living Supplies", "8800000000701", "10.99", "7.15", 22, 8, 14),
            seed("Dish Soap 750ml", "HOU-DSH-001", "Clean Living", "Household", "bottle", "H1", "Clean Living Supplies", "8800000000702", "3.49", "1.90", 32, 10, 20),
            seed("Paper Towels 6ct", "HOU-PWT-001", "HomeSoft", "Household", "pack", "H2", "Bright Home Essentials", "8800000000703", "8.99", "5.60", 26, 8, 16),
            seed("Toilet Tissue 12ct", "HOU-TTP-001", "HomeSoft", "Household", "pack", "H2", "Bright Home Essentials", "8800000000704", "9.99", "6.25", 24, 8, 16),
            seed("Trash Bags 30ct", "HOU-TRS-001", "Clean Living", "Household", "box", "H3", "Clean Living Supplies", "8800000000705", "6.49", "3.90", 20, 8, 14),
            seed("Glass Cleaner 750ml", "HOU-GLS-001", "Clean Living", "Household", "bottle", "H3", "Clean Living Supplies", "8800000000706", "3.99", "2.25", 20, 8, 14),

            seed("Shampoo 400ml", "PER-SHA-001", "Prime Care", "Personal Care", "bottle", "I1", "Prime Personal Care Ltd.", "8800000000801", "5.99", "3.35", 26, 8, 18),
            seed("Conditioner 400ml", "PER-CON-001", "Prime Care", "Personal Care", "bottle", "I1", "Prime Personal Care Ltd.", "8800000000802", "5.99", "3.35", 24, 8, 18),
            seed("Body Wash 500ml", "PER-BDW-001", "Prime Care", "Personal Care", "bottle", "I1", "Prime Personal Care Ltd.", "8800000000803", "4.99", "2.85", 24, 8, 16),
            seed("Toothpaste 120g", "PER-TTH-001", "SmileBright", "Personal Care", "tube", "I2", "Prime Personal Care Ltd.", "8800000000804", "2.99", "1.45", 40, 12, 24),
            seed("Toothbrush 2pk", "PER-TTB-001", "SmileBright", "Personal Care", "pack", "I2", "Prime Personal Care Ltd.", "8800000000805", "3.49", "1.80", 32, 10, 20),
            seed("Hand Soap 250ml", "PER-HSP-001", "Prime Care", "Personal Care", "bottle", "I2", "Prime Personal Care Ltd.", "8800000000806", "2.49", "1.20", 36, 12, 24),

            seed("Baby Diapers Size 4", "BAB-DIA-001", "Tiny Steps", "Baby", "pack", "J1", "Tiny Steps Baby Goods", "8800000000901", "22.99", "15.40", 18, 6, 10),
            seed("Baby Wipes 80ct", "BAB-WIP-001", "Tiny Steps", "Baby", "pack", "J1", "Tiny Steps Baby Goods", "8800000000902", "3.99", "2.15", 28, 10, 18),
            seed("Baby Lotion 300ml", "BAB-LOT-001", "Tiny Steps", "Baby", "bottle", "J2", "Tiny Steps Baby Goods", "8800000000903", "5.49", "3.05", 16, 6, 10),

            seed("Dry Dog Food 5kg", "PET-DOG-001", "Happy Paws", "Pet Care", "bag", "K1", "Happy Paws Wholesale", "8800000001001", "19.99", "13.50", 18, 6, 10),
            seed("Cat Food 3kg", "PET-CAT-001", "Happy Paws", "Pet Care", "bag", "K1", "Happy Paws Wholesale", "8800000001002", "14.99", "9.85", 16, 6, 10),
            seed("Cat Litter 10kg", "PET-LIT-001", "Happy Paws", "Pet Care", "bag", "K2", "Happy Paws Wholesale", "8800000001003", "11.99", "7.40", 14, 5, 8),
            seed("Dog Treats 500g", "PET-TRT-001", "Happy Paws", "Pet Care", "pack", "K2", "Happy Paws Wholesale", "8800000001004", "5.99", "3.20", 20, 8, 12),

            seed("LED TV 43in", "ELC-TV-001", "VisionMax", "Electronics", "unit", "L1", "Smart Tech Retail Supply", "8800000001101", "279.99", "220.00", 8, 2, 4),
            seed("Wireless Earbuds", "ELC-EAR-001", "SoundGo", "Electronics", "unit", "L1", "Smart Tech Retail Supply", "8800000001102", "39.99", "24.50", 20, 6, 12),
            seed("Phone Charger USB-C", "ELC-CHR-001", "SmartTech", "Electronics", "unit", "L2", "Smart Tech Retail Supply", "8800000001103", "14.99", "8.60", 30, 10, 20),
            seed("Power Bank 10000mAh", "ELC-PWR-001", "SmartTech", "Electronics", "unit", "L2", "Smart Tech Retail Supply", "8800000001104", "29.99", "18.40", 16, 6, 10),

            seed("Bath Towel", "HME-TWL-001", "Bright Home", "Home", "unit", "M1", "Bright Home Essentials", "8800000001201", "8.99", "5.10", 20, 8, 12),
            seed("Queen Bed Sheet Set", "HME-SHT-001", "Bright Home", "Home", "set", "M1", "Bright Home Essentials", "8800000001202", "24.99", "16.00", 12, 4, 8),
            seed("Storage Bin 30L", "HME-BIN-001", "Bright Home", "Home", "unit", "M2", "Bright Home Essentials", "8800000001203", "7.99", "4.25", 18, 6, 10),
            seed("Kitchen Knife Set", "HME-KNF-001", "ChefHome", "Home", "set", "M2", "Bright Home Essentials", "8800000001204", "19.99", "12.80", 10, 4, 6),

            seed("Men's Crew T-Shirt", "APP-MTS-001", "Family Basics", "Apparel", "unit", "N1", "Family Basics Apparel", "8800000001301", "7.99", "4.10", 30, 10, 18),
            seed("Women's Leggings", "APP-WLG-001", "Family Basics", "Apparel", "unit", "N1", "Family Basics Apparel", "8800000001302", "12.99", "7.60", 24, 8, 14),
            seed("Kids School Socks 5pk", "APP-KSO-001", "Family Basics", "Apparel", "pack", "N2", "Family Basics Apparel", "8800000001303", "5.49", "2.95", 26, 8, 16),

            seed("Toy Building Blocks 80pc", "TOY-BLK-001", "PlayTown", "Toys", "box", "O1", "Smart Tech Retail Supply", "8800000001401", "14.99", "9.20", 12, 4, 8),
            seed("Remote Control Car", "TOY-RCC-001", "PlayTown", "Toys", "unit", "O1", "Smart Tech Retail Supply", "8800000001402", "24.99", "16.10", 10, 4, 6),

            seed("Notebook 200 Pages", "STN-NBK-001", "OfficeHub", "Stationery", "unit", "P1", "Bright Home Essentials", "8800000001501", "2.49", "1.20", 48, 16, 30),
            seed("Ball Pens 10pk", "STN-PEN-001", "OfficeHub", "Stationery", "pack", "P1", "Bright Home Essentials", "8800000001502", "3.99", "2.05", 30, 10, 18),

            seed("Motor Oil 5W-30 1qt", "AUT-OIL-001", "AutoPro", "Automotive", "bottle", "Q1", "AutoPro Garage Supply", "8800000001601", "8.99", "5.90", 16, 6, 10),
            seed("Windshield Washer Fluid", "AUT-WSF-001", "AutoPro", "Automotive", "bottle", "Q1", "AutoPro Garage Supply", "8800000001602", "3.49", "1.95", 20, 8, 12)
        );
    }

    private ProductSeed seed(String name,
                             String sku,
                             String brand,
                             String category,
                             String unit,
                             String aisle,
                             String supplierName,
                             String barcode,
                             String price,
                             String costPrice,
                             int quantity,
                             int lowStockThreshold,
                             int reorderQuantity) {
        return new ProductSeed(
            name,
            sku,
            brand,
            category,
            unit,
            aisle,
            supplierName,
            barcode,
            new BigDecimal(price),
            new BigDecimal(costPrice),
            new BigDecimal(quantity + ".000"),
            new BigDecimal(lowStockThreshold + ".000"),
            new BigDecimal(reorderQuantity + ".000")
        );
    }

    private Customer customer(String code, String name, String phone, String email, int loyaltyPoints) {
        Customer customer = new Customer();
        customer.setCustomerCode(code);
        customer.setName(name);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setLoyaltyPoints(loyaltyPoints);
        customer.setActive(true);
        return customer;
    }

    private record ProductSeed(
        String name,
        String sku,
        String brand,
        String category,
        String unit,
        String aisle,
        String supplierName,
        String barcode,
        BigDecimal price,
        BigDecimal costPrice,
        BigDecimal quantity,
        BigDecimal lowStockThreshold,
        BigDecimal reorderQuantity
    ) {
    }
}
