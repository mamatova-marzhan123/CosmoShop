import java.util.*;
import java.text.SimpleDateFormat;

public class Main {
    public static void main(String[] args) {
        CosmoShopApp app = CosmoShopApp.getInstance();
        app.run();
    }
}

class CosmoShopApp {
    private static CosmoShopApp instance;

    private UserManager userManager;
    private ProductManager productManager;
    private StoreManager storeManager;
    private Scanner scanner;
    private User currentUser;

    private CosmoShopApp() {
        userManager = UserManager.getInstance();
        productManager = ProductManager.getInstance();
        storeManager = StoreManager.getInstance();
        scanner = new Scanner(System.in);
        productManager.loadDefaultProducts();
    }

    public static CosmoShopApp getInstance() {
        if (instance == null) {
            instance = new CosmoShopApp();
        }
        return instance;
    }

    public void run() {
        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║        COSMOSHOP APPLICATION       ║");
        System.out.println("║     Cosmetic Purchase Platform    ║");
        System.out.println("╚════════════════════════════════════╝");

        while (true) {
            if (currentUser == null) {
                loginMenu();
            } else {
                mainMenu();
            }
        }
    }


    private void loginMenu() {
        System.out.println("\n1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.print("Choose: ");

        int c = scanner.nextInt();
        scanner.nextLine();

        switch (c) {
            case 1 -> register();
            case 2 -> login();
            case 3 -> System.exit(0);
        }
    }

    private void register() {
        System.out.print("Username: ");
        String u = scanner.nextLine();
        System.out.print("Password: ");
        String p = scanner.nextLine();

        if (userManager.register(u, p)) {
            System.out.println("✓ Registration successful");
        } else {
            System.out.println("✗ Username already exists");
        }
    }

    private void login() {
        System.out.print("Username: ");
        String u = scanner.nextLine();
        System.out.print("Password: ");
        String p = scanner.nextLine();

        currentUser = userManager.login(u, p);
        if (currentUser != null) {
            System.out.println("✓ Welcome, " + u);
        } else {
            System.out.println("✗ Invalid credentials");
        }
    }

    private void mainMenu() {
        System.out.println("\n╔════════ MAIN MENU ════════╗");
        System.out.println("║ 1. Browse Cosmetics       ║");
        System.out.println("║ 2. Buy Cosmetic           ║");
        System.out.println("║ 3. My Orders              ║");
        System.out.println("║ 4. Subscribe to Store     ║");
        System.out.println("║ 5. Logout                 ║");
        System.out.println("╚═══════════════════════════╝");
        System.out.print("Choose: ");

        int c = scanner.nextInt();
        scanner.nextLine();

        switch (c) {
            case 1 -> productManager.showCatalog();
            case 2 -> buyProduct();
            case 3 -> viewOrders();
            case 4 -> subscribe();
            case 5 -> currentUser = null;
        }
    }


    private void buyProduct() {
        List<Cosmetic> products = productManager.getProducts();
        productManager.showCatalog();

        System.out.print("Select product: ");
        int idx = scanner.nextInt() - 1;
        scanner.nextLine();
        if (idx < 0 || idx >= products.size()) return;

        Cosmetic product = products.get(idx);

        System.out.print("Eco packaging? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y"))
            product = new EcoDecorator(product);

        System.out.print("Luxury edition? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y"))
            product = new LuxuryDecorator(product);

        System.out.print("Hypoallergenic? (y/n): ");
        if (scanner.nextLine().equalsIgnoreCase("y"))
            product = new HypoDecorator(product);

        Order order = new Order(currentUser, product);
        currentUser.addOrder(order);

        storeManager.notifyObservers(
                "New purchase: " + product.getName() +
                        " ($" + product.getPrice() + ")"
        );

        order.printReceipt();
    }

    private void viewOrders() {
        if (currentUser.getOrders().isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        for (Order o : currentUser.getOrders()) {
            o.printSummary();
        }
    }

    private void subscribe() {
        storeManager.subscribe(currentUser);
        System.out.println("✓ Subscribed to store notifications");
    }
}

class User implements StoreObserver {
    private String username;
    private String password;
    private List<Order> orders = new ArrayList<>();

    public User(String u, String p) {
        username = u;
        password = p;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public List<Order> getOrders() { return orders; }

    public void addOrder(Order o) {
        orders.add(o);
    }

    @Override
    public void update(String message) {
        System.out.println("\n🔔 Notification for " + username + ": " + message);
    }
}

class UserManager {
    private static UserManager instance;
    private List<User> users = new ArrayList<>();

    private UserManager() {}

    public static UserManager getInstance() {
        if (instance == null) instance = new UserManager();
        return instance;
    }

    public boolean register(String u, String p) {
        for (User user : users)
            if (user.getUsername().equals(u)) return false;
        users.add(new User(u, p));
        return true;
    }

    public User login(String u, String p) {
        for (User user : users)
            if (user.getUsername().equals(u) && user.getPassword().equals(p))
                return user;
        return null;
    }
}

interface Cosmetic {
    String getName();
    String getDescription();
    double getPrice();
}

abstract class CosmeticFactory {
    public abstract Cosmetic create();
}


class Lipstick implements Cosmetic {
    public String getName() { return "Lipstick"; }
    public String getDescription() { return "Matte red lipstick"; }
    public double getPrice() { return 20; }
}

class FaceCream implements Cosmetic {
    public String getName() { return "Face Cream"; }
    public String getDescription() { return "Hydrating face cream"; }
    public double getPrice() { return 35; }
}

class Cleanser implements Cosmetic {
    public String getName() { return "Face Cleanser"; }
    public String getDescription() { return "Gentle facial cleanser"; }
    public double getPrice() { return 18; }
}

class Mascara implements Cosmetic {
    public String getName() { return "Mascara"; }
    public String getDescription() { return "Black volume mascara"; }
    public double getPrice() { return 22; }
}

class Toner implements Cosmetic {
    public String getName() { return "Face Toner"; }
    public String getDescription() { return "Refreshing skin toner"; }
    public double getPrice() { return 20; }
}

class Serum implements Cosmetic {
    public String getName() { return "Face Serum"; }
    public String getDescription() { return "Vitamin C serum"; }
    public double getPrice() { return 40; }
}

class NailPolish implements Cosmetic {
    public String getName() { return "Nail Polish"; }
    public String getDescription() { return "Long-lasting nail polish"; }
    public double getPrice() { return 12; }
}


class LipstickFactory extends CosmeticFactory {
    public Cosmetic create() { return new Lipstick(); }
}
class FaceCreamFactory extends CosmeticFactory {
    public Cosmetic create() { return new FaceCream(); }
}
class CleanserFactory extends CosmeticFactory {
    public Cosmetic create() { return new Cleanser(); }
}
class MascaraFactory extends CosmeticFactory {
    public Cosmetic create() { return new Mascara(); }
}
class TonerFactory extends CosmeticFactory {
    public Cosmetic create() { return new Toner(); }
}
class SerumFactory extends CosmeticFactory {
    public Cosmetic create() { return new Serum(); }
}
class NailPolishFactory extends CosmeticFactory {
    public Cosmetic create() { return new NailPolish(); }
}

class ProductManager {
    private static ProductManager instance;
    private List<Cosmetic> products = new ArrayList<>();

    private ProductManager() {}

    public static ProductManager getInstance() {
        if (instance == null) instance = new ProductManager();
        return instance;
    }

    public void loadDefaultProducts() {
        products.add(new LipstickFactory().create());
        products.add(new FaceCreamFactory().create());
        products.add(new CleanserFactory().create());
        products.add(new MascaraFactory().create());
        products.add(new TonerFactory().create());
        products.add(new SerumFactory().create());
        products.add(new NailPolishFactory().create());
    }

    public List<Cosmetic> getProducts() {
        return products;
    }

    public void showCatalog() {
        System.out.println("\n=== COSMETIC CATALOG ===");
        for (int i = 0; i < products.size(); i++) {
            Cosmetic c = products.get(i);
            System.out.println((i + 1) + ". " + c.getName() +
                    " - $" + c.getPrice());
        }
    }
}

abstract class CosmeticDecorator implements Cosmetic {
    protected Cosmetic cosmetic;
    public CosmeticDecorator(Cosmetic c) { cosmetic = c; }
    public String getName() { return cosmetic.getName(); }
}

class EcoDecorator extends CosmeticDecorator {
    public EcoDecorator(Cosmetic c) { super(c); }
    public String getDescription() {
        return cosmetic.getDescription() + ", eco packaging";
    }
    public double getPrice() { return cosmetic.getPrice() + 5; }
}

class LuxuryDecorator extends CosmeticDecorator {
    public LuxuryDecorator(Cosmetic c) { super(c); }
    public String getDescription() {
        return cosmetic.getDescription() + ", luxury edition";
    }
    public double getPrice() { return cosmetic.getPrice() + 25; }
}

class HypoDecorator extends CosmeticDecorator {
    public HypoDecorator(Cosmetic c) { super(c); }
    public String getDescription() {
        return cosmetic.getDescription() + ", hypoallergenic";
    }
    public double getPrice() { return cosmetic.getPrice() + 10; }
}

class Order {
    private User user;
    private Cosmetic cosmetic;
    private Date date = new Date();

    public Order(User u, Cosmetic c) {
        user = u;
        cosmetic = c;
    }

    public void printReceipt() {
        System.out.println("\n===== RECEIPT =====");
        System.out.println("Customer: " + user.getUsername());
        System.out.println("Product: " + cosmetic.getName());
        System.out.println("Details: " + cosmetic.getDescription());
        System.out.println("Total: $" + cosmetic.getPrice());
        System.out.println("===================");
    }

    public void printSummary() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        System.out.println("- " + cosmetic.getName() +
                " | $" + cosmetic.getPrice() +
                " | " + sdf.format(date));
    }
}

interface StoreObserver {
    void update(String message);
}

class StoreManager {
    private static StoreManager instance;
    private List<StoreObserver> observers = new ArrayList<>();

    private StoreManager() {}

    public static StoreManager getInstance() {
        if (instance == null) instance = new StoreManager();
        return instance;
    }

    public void subscribe(StoreObserver o) {
        observers.add(o);
    }

    public void notifyObservers(String msg) {
        for (StoreObserver o : observers) {
            o.update(msg);
        }
    }
}
