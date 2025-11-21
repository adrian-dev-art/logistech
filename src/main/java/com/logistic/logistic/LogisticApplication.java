package com.logistic.logistic;

import com.logistic.logistic.model.*;
import com.logistic.logistic.repository.*;
import com.logistic.logistic.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LogisticApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogisticApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(
            ShipmentRepository shipmentRepo,
            CustomerRepository customerRepo,
            FleetRepository fleetRepo,
            UserRepository userRepo,
            LocationRepository locationRepo,
            UserService userService) {
        return args -> {
            // 0. Buat User Admin Default (Password di-hash)
            if (userRepo.findByUsername("admin") == null) {
                String hashedPassword = userService.hashPassword("admin123");
                userRepo.save(new User(null, "admin", hashedPassword, "System Administrator", "ADMIN"));
                System.out.println("--> User 'admin' created (Pass: admin123)");
            }

            // 1. Buat Data Lokasi (Kota & Koordinat)
            Location jkt = locationRepo.save(new Location(null, "Jakarta", -6.2088, 106.8456));
            Location bdg = locationRepo.save(new Location(null, "Bandung", -6.9175, 107.6191));
            Location sby = locationRepo.save(new Location(null, "Surabaya", -7.2575, 112.7521));
            Location smg = locationRepo.save(new Location(null, "Semarang", -6.9667, 110.4167));
            Location ygy = locationRepo.save(new Location(null, "Yogyakarta", -7.7956, 110.3695));
            Location solo = locationRepo.save(new Location(null, "Solo", -7.5666, 110.8292));
            Location mdn = locationRepo.save(new Location(null, "Medan", 3.5952, 98.6722));
            Location bali = locationRepo.save(new Location(null, "Bali", -8.4095, 115.1889));
            Location lmb = locationRepo.save(new Location(null, "Lombok", -8.6500, 116.3200));
            Location mks = locationRepo.save(new Location(null, "Makassar", -5.1477, 119.4327));

            System.out.println("--> Locations seeded");

            // 2. Buat Data Pelanggan
            Customer c1 = customerRepo.save(new Customer(null, "PT. Tech Ind", "contact@techind.com", "+62-21-555-0199", "Kawasan Industri Jakarta"));
            Customer c2 = customerRepo.save(new Customer(null, "Bali Resort", "info@baliresort.com", "+62-361-555-0288", "Nusa Dua, Bali"));
            Customer c3 = customerRepo.save(new Customer(null, "Medan Spices", "sales@medanspices.com", "+62-61-555-0377", "Medan Kota"));
            Customer c4 = customerRepo.save(new Customer(null, "Java Coffee Co", "procurement@javacoffee.id", "+62-24-555-0999", "Semarang, Jawa Tengah"));

            // 3. Buat Data Armada (Simpan ke variabel agar bisa dipanggil di Shipment)
            Fleet f1 = fleetRepo.save(new Fleet("V-101", "B 1234 XYZ", "John Doe", "Truck", "On Route", 78, "Tol Jakarta-Cikampek"));
            Fleet f2 = fleetRepo.save(new Fleet("V-102", "B 5678 ABC", "Jane Smith", "Van", "Available", 100, "Pool Jakarta"));
            Fleet f3 = fleetRepo.save(new Fleet("V-103", "D 9999 ZZ", "Budi Santoso", "Truck", "Maintenance", 15, "Bengkel Bandung"));
            Fleet f4 = fleetRepo.save(new Fleet("V-104", "L 8888 AA", "Siti Aminah", "Drone", "Available", 95, "Hub Surabaya"));
            Fleet f5 = fleetRepo.save(new Fleet("V-105", "AB 1212 XY", "Rahmat Hidayat", "Van", "On Route", 45, "Ring Road Jogja"));

            // 4. Buat Data Pengiriman (Sekarang menyertakan Armada/Fleet)
            // Constructor: ID, Customer, FLEET, Origin, Destination, Status, Type, ETA

            // Shipment dengan Armada
            shipmentRepo.save(new Shipment("TRK-1001", c1, f1, jkt.getCityName(), bdg.getCityName(), "In Transit", "Electronics", "2023-11-25"));
            shipmentRepo.save(new Shipment("TRK-1004", c4, f5, smg.getCityName(), sby.getCityName(), "In Transit", "Food", "2023-11-26"));
            shipmentRepo.save(new Shipment("TRK-1002", c2, f2, sby.getCityName(), bali.getCityName(), "Delivered", "Furniture", "2023-11-20"));
            shipmentRepo.save(new Shipment("TRK-1005", c1, f1, bdg.getCityName(), jkt.getCityName(), "Delivered", "Electronics", "2023-11-18"));

            // Shipment tanpa Armada (Pending) -> Fleet diisi null
            shipmentRepo.save(new Shipment("TRK-1003", c3, null, mdn.getCityName(), jkt.getCityName(), "Pending", "Food", "2023-11-28"));
            shipmentRepo.save(new Shipment("TRK-1006", c4, null, ygy.getCityName(), solo.getCityName(), "Pending", "Fragile", "2023-11-30"));
            shipmentRepo.save(new Shipment("TRK-1007", c2, null, bali.getCityName(), lmb.getCityName(), "Cancelled", "General", "2023-11-22"));

            System.out.println("--------------------------------------");
            System.out.println("DATABASE READY: Locations, Users, Customers, Fleet & Shipments (with Fleet Assigned)");
            System.out.println("--------------------------------------");
        };
    }
}