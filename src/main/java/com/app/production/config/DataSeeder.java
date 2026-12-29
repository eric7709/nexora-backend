package com.app.production.config;


import com.app.production.productionOrder.ProductionOrderItem;
import com.app.production.productionOrder.ProductionOrderItemRepository;

import com.app.production.category.Category;
import com.app.production.category.CategoryRepository;
import com.app.production.company.Company;
import com.app.production.company.CompanyRepository;
import com.app.production.customer.Customer;
import com.app.production.customer.CustomerRepository;
import com.app.production.customer.enums.CustomerTitle;
import com.app.production.product.Product;
import com.app.production.product.ProductRepository;
import com.app.production.product.enums.Measurement;
import com.app.production.productionOrder.ProductionOrder;
import com.app.production.productionOrder.ProductionOrderRepository;
import com.app.production.batch.BatchRepository;
import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.purchase.PurchaseRepository;
import com.app.production.productionOrder.enums.PaymentStatus;
import com.app.production.staff.Staff;
import com.app.production.staff.StaffRepository;
import com.app.production.notification.Notification;
import com.app.production.notification.NotificationRepository;
import com.app.production.staff.enums.StaffRole;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedDatabase(
        CustomerRepository customerRepository,
        CompanyRepository companyRepository,
        CategoryRepository categoryRepository,
        ProductRepository productRepository,
        ProductionOrderRepository productionOrderRepository,
        ProductionOrderItemRepository orderItemRepository,
        StaffRepository staffRepository,
        PasswordEncoder passwordEncoder,
        NotificationRepository notificationRepository,
        BatchRepository batchRepository,
        BillOfMaterialsRepository billOfMaterialsRepository,
        PurchaseRepository purchaseRepository
    ) {
        return args -> {
            List<Customer> customers = seedCustomers(customerRepository);
            List<Category> categories = seedCategories(categoryRepository);
            List<Company> companies = seedCompanies(companyRepository, customers);
            List<Product> products = seedProducts(productRepository, companies, categories);

            seedProductionOrders(productionOrderRepository, products, customers);
            seedStaff(staffRepository, passwordEncoder);
            seedNotifications(notificationRepository, staffRepository);
        };
    }

    private List<Customer> seedCustomers(CustomerRepository repository) {
        if (repository.count() >= 10) {
            return repository.findAll().stream().limit(10).toList();
        }

        List<String> names = List.of(
            "Adebayo Johnson", "Chioma Okafor", "Ibrahim Musa", "Ngozi Eze",
            "Tunde Bakare", "Amaka Nwosu", "Yusuf Bello", "Kemi Adeyemi",
            "Chinedu Obi", "Fatima Sani"
        );
        List<CustomerTitle> titles = List.of(
            CustomerTitle.MR, CustomerTitle.MRS, CustomerTitle.MR, CustomerTitle.MS,
            CustomerTitle.MR, CustomerTitle.MISS, CustomerTitle.DR, CustomerTitle.MRS,
            CustomerTitle.MR, CustomerTitle.MS
        );

        for (int i = (int) repository.count(); i < 10; i++) {
            Customer customer = new Customer();
            customer.setTitle(titles.get(i));
            customer.setFullName(names.get(i));
            customer.setPhone(String.format("0803%07d", 1000000 + i));
            customer.setEmail("customer" + (i + 1) + "@example.com");
            repository.save(customer);
        }

        return repository.findAll().stream().limit(10).toList();
    }

    private List<Category> seedCategories(CategoryRepository repository) {
        if (repository.count() >= 10) {
            return repository.findAll().stream().limit(10).toList();
        }

        List<String> names = List.of(
            "Beverages", "Bakery", "Dairy", "Snacks", "Grains",
            "Household", "Personal Care", "Frozen Foods", "Condiments", "Cereals"
        );

        for (int i = (int) repository.count(); i < 10; i++) {
            Category category = new Category();
            category.setName(names.get(i));
            category.setDescription("Products and materials in the " + names.get(i).toLowerCase() + " category.");
            repository.save(category);
        }

        return repository.findAll().stream().limit(10).toList();
    }

    private List<Company> seedCompanies(
        CompanyRepository repository,
        List<Customer> customers
    ) {
        if (repository.count() >= 10) {
            return repository.findAll().stream().limit(10).toList();
        }

        List<String> names = List.of(
            "Apex Foods Ltd", "Greenfield Manufacturing", "Lagos Consumer Goods",
            "Prime Harvest Industries", "Bluewave Products", "Sunrise Foods Nigeria",
            "Evergreen Supplies", "Metro Manufacturing Co", "Golden Palm Ventures",
            "Unity Industrial Partners"
        );

        for (int i = (int) repository.count(); i < 10; i++) {
            Company company = new Company();
            company.setName(names.get(i));
            company.setAddress((i + 1) + " Industrial Avenue, Ikeja, Lagos, Nigeria");
            company.setEmail("company" + (i + 1) + "@example.com");
            company.setPhone(String.format("0805%07d", 2000000 + i));
            company.setCustomer(customers.get(i));
            repository.save(company);
        }

        return repository.findAll().stream().limit(10).toList();
    }

    private List<Product> seedProducts(
        ProductRepository repository,
        List<Company> companies,
        List<Category> categories
    ) {
        if (repository.count() >= 10) {
            return repository.findAll().stream().limit(10).toList();
        }

        List<String> names = List.of(
            "Classic Malt Drink", "Whole Wheat Bread", "Powdered Milk",
            "Plantain Chips", "Premium Rice", "Liquid Detergent",
            "Herbal Body Lotion", "Frozen Chicken", "Tomato Ketchup", "Corn Flakes"
        );

        for (int i = (int) repository.count(); i < 10; i++) {
            Product product = new Product();
            product.setProductName(names.get(i));
            product.setCompany(companies.get(i));
            product.setCategory(categories.get(i));
            product.setUnit(BigDecimal.valueOf((i + 1) * 5L));
            product.setPrice(BigDecimal.valueOf(1500L + (i * 375L)));
            product.setMeasurement(i % 2 == 0 ? Measurement.KG : Measurement.G);
            repository.save(product);
        }

        return repository.findAll().stream().limit(10).toList();
    }

    private void seedProductionOrders(
        ProductionOrderRepository repository,
        List<Product> products,
        List<Customer> customers
    ) {
        if (repository.count() >= 10) {
            return;
        }

        PaymentStatus[] paymentStatuses = PaymentStatus.values();

        for (int i = (int) repository.count(); i < 10; i++) {
            ProductionOrder order = new ProductionOrder();
            order.setPaymentStatus(paymentStatuses[i % paymentStatuses.length]);
            ProductionOrderItem item = new ProductionOrderItem();
            item.setProduct(products.get(i));
            item.setQuantity(BigDecimal.valueOf(100L + (i * 25L)));
            item.setPricePerUnit(products.get(i).getPrice());
            order.addItem(item);
            order.recalculateTotal();
            BigDecimal orderTotal = order.getTotal();
            BigDecimal amountPaid = switch (order.getPaymentStatus()) {
                case PENDING -> BigDecimal.ZERO;
                case PART_PAYMENT -> orderTotal.multiply(new BigDecimal("0.40"));
                case PAID -> orderTotal;
            };
            order.setAmountPaid(amountPaid);
            order.refreshPaymentStatus();
            order.setDeliveryAddress((i + 1) + " Warehouse Road, Ikeja, Lagos, Nigeria");
            order.setCustomer(customers.get(i));
            repository.save(order);
        }
    }

    private void seedStaff(StaffRepository repository, PasswordEncoder passwordEncoder) {
        if (repository.count() >= 10) {
            return;
        }

        List<String> names = List.of(
            "Olumide Adebayo", "Ifeoma Nnamdi", "Abdullahi Garba",
            "Emeka Okonkwo", "Funmilayo Ogunleye", "Halima Abubakar",
            "Efosa Osagie", "Blessing Etim", "Segun Afolabi",
            "Uchenna Madu"
        );
        List<StaffRole> roles = List.of(
            StaffRole.MD, StaffRole.OPERATIONS, StaffRole.SALES,
            StaffRole.PRODUCTION_MANAGER, StaffRole.ACCOUNTANT, StaffRole.PROCUREMENT,
            StaffRole.DELIVERY, StaffRole.SALES, StaffRole.OPERATIONS,
            StaffRole.FACTORY
        );
        String encodedPassword = passwordEncoder.encode("Password@123");

        for (int i = (int) repository.count(); i < 10; i++) {
            Staff staff = new Staff();
            staff.setFullName(names.get(i));
            staff.setEmail("staff" + (i + 1) + "@nexora.com");
            staff.setPassword(encodedPassword);
            staff.setRole(roles.get(i));
            staff.setActive(true);
            repository.save(staff);
        }
    }

    private void seedNotifications(
        NotificationRepository notificationRepository,
        StaffRepository staffRepository
    ) {
        if (notificationRepository.count() >= 10) {
            return;
        }

        List<Staff> staff = staffRepository.findAll();
        List<String> messages = List.of(
            "A new production order is waiting for operations review.",
            "A batch has been created and is ready for factory review.",
            "Production dates have been approved.",
            "A bill of materials is ready for accounting.",
            "Funds have been sent for procurement.",
            "Materials have been purchased and production can begin.",
            "A production batch has been completed.",
            "A customer payment status was updated.",
            "A new customer order requires attention.",
            "The delivery team has a completed batch to schedule."
        );

        for (int i = (int) notificationRepository.count(); i < 10; i++) {
            Notification notification = new Notification();
            notification.setRecipient(staff.get(i % staff.size()));
            notification.setTitle("Demo notification " + (i + 1));
            notification.setMessage(messages.get(i));
            notification.setReferenceType("PRODUCTION_ORDER");
            notification.setReferenceId((long) (i + 1));
            notification.setActionUrl("/production-orders/" + (i + 1));
            notification.setRead(i % 3 == 0);
            notificationRepository.save(notification);
        }
    }
}
