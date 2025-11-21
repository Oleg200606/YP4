package com.example.demo.config;

import com.example.demo.model.SportProduct;
import com.example.demo.model.User;
import com.example.demo.service.SportProductService;
import com.example.demo.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final SportProductService productService;

    public DataInitializer(UserService userService, SportProductService productService) {
        this.userService = userService;
        this.productService = productService;
    }

    @Override
    public void run(String... args) throws Exception {
        createUserIfNotExists("admin", "admin@sportnutrition.ru", "Admin123!", "ROLE_ADMIN");
        createUserIfNotExists("manager", "manager@sportnutrition.ru", "Manager123!", "ROLE_MANAGER");
        createUserIfNotExists("user", "user@sportnutrition.ru", "User123!", "ROLE_USER");
        
        createSportProducts();
    }

    private void createUserIfNotExists(String username, String email, String password, String role) {
        if (userService.findByUsername(username).isEmpty()) {
            try {
                User user = new User();
                user.setUsername(username);
                user.setEmail(email);
                user.setPassword(password);
                user.setRole(role);
                user.setEnabled(true);
                
                User savedUser = userService.registerNewUser(user);
                System.out.println("✅ Создан пользователь: " + username + " с ролью: " + role);
            } catch (Exception e) {
                System.err.println("❌ Ошибка создания пользователя " + username + ": " + e.getMessage());
            }
        }
    }
    
    private void createSportProducts() {
        if (productService.count() == 0) {
            // Протеины
            SportProduct p1 = new SportProduct();
            p1.setName("Whey Protein 100% Gold Standard");
            p1.setDescription("Премиальный сывороточный протеин с высокой биологической ценностью. Идеален для восстановления после тренировок.");
            p1.setPrice(new BigDecimal("3599.99"));
            p1.setStockQuantity(50);
            p1.setCategory("Протеин");
            p1.setBrand("Optimum Nutrition");
            p1.setFlavor("Двойной шоколад");
            p1.setWeight(2.27);
            p1.setServings(74);
            p1.setImageUrl("/images/whey-protein.jpg");
            p1.setDeleted(false);
            
            SportProduct p2 = new SportProduct();
            p2.setName("Casein Pro");
            p2.setDescription("Медленный протеин для длительного насыщения мышц аминокислотами. Отлично подходит для приема перед сном.");
            p2.setPrice(new BigDecimal("4199.99"));
            p2.setStockQuantity(30);
            p2.setCategory("Протеин");
            p2.setBrand("BSN");
            p2.setFlavor("Ванильное мороженое");
            p2.setWeight(1.81);
            p2.setServings(58);
            p2.setImageUrl("/images/casein-protein.jpg");
            p2.setDeleted(false);
            
            // Аминокислоты
            SportProduct p3 = new SportProduct();
            p3.setName("BCAA 2:1:1 5000");
            p3.setDescription("Аминокислоты с разветвленной цепью для предотвращения катаболизма и ускорения восстановления.");
            p3.setPrice(new BigDecimal("1899.99"));
            p3.setStockQuantity(100);
            p3.setCategory("Аминокислоты");
            p3.setBrand("Scitec Nutrition");
            p3.setFlavor("Апельсин");
            p3.setWeight(0.3);
            p3.setServings(60);
            p3.setImageUrl("/images/bcaa.jpg");
            p3.setDeleted(false);
            
            // Креатин
            SportProduct p4 = new SportProduct();
            p4.setName("Creatine Monohydrate");
            p4.setDescription("Чистый креатин моногидрат для увеличения силы и мышечной массы. Проверенная временем формула.");
            p4.setPrice(new BigDecimal("1299.99"));
            p4.setStockQuantity(80);
            p4.setCategory("Креатин");
            p4.setBrand("MyProtein");
            p4.setFlavor("Без вкуса");
            p4.setWeight(0.5);
            p4.setServings(100);
            p4.setImageUrl("/images/creatine.jpg");
            p4.setDeleted(false);
            
            // Предтренировочные комплексы
            SportProduct p5 = new SportProduct();
            p5.setName("Pre-Workout Explosion");
            p5.setDescription("Мощный предтренировочный комплекс для повышения энергии, фокуса и выносливости.");
            p5.setPrice(new BigDecimal("2799.99"));
            p5.setStockQuantity(40);
            p5.setCategory("Предтренировочные");
            p5.setBrand("MuscleTech");
            p5.setFlavor("Фруктовый пунш");
            p5.setWeight(0.4);
            p5.setServings(30);
            p5.setImageUrl("/images/preworkout.jpg");
            p5.setDeleted(false);
            
            productService.save(p1);
            productService.save(p2);
            productService.save(p3);
            productService.save(p4);
            productService.save(p5);
            
            System.out.println("✅ Созданы тестовые товары спортпита");
        }
    }
}