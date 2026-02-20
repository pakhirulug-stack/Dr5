package Dr5;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class Main {

    static class ConfigurationManager {

        private static volatile ConfigurationManager instance;
        private static final Object lock = new Object();
        private Map<String, String> settings = new HashMap<>();

        private ConfigurationManager() { }

        public static ConfigurationManager getInstance() {
            if (instance == null) {
                synchronized (ConfigurationManager.class) {
                    if (instance == null)
                        instance = new ConfigurationManager();
                }
            }
            return instance;
        }

        public void set(String key, String value) {
            settings.put(key, value);
        }

        public String get(String key) {
            if (!settings.containsKey(key))
                throw new RuntimeException("Setting not found: " + key);
            return settings.get(key);
        }

        public void loadFromFile(String path) throws IOException {
            List<String> lines = Files.readAllLines(Paths.get(path));
            for (String line : lines) {
                String[] parts = line.split("=");
                if (parts.length == 2)
                    settings.put(parts[0].trim(), parts[1].trim());
            }
        }

        public void saveToFile(String path) throws IOException {
            BufferedWriter writer = new BufferedWriter(new FileWriter(path));
            for (Map.Entry<String, String> entry : settings.entrySet()) {
                writer.write(entry.getKey() + "=" + entry.getValue());
                writer.newLine();
            }
            writer.close();
        }
    }

    static class Report {
        String header;
        String content;
        String footer;

        public void show() {
            System.out.println(header);
            System.out.println(content);
            System.out.println(footer);
        }
    }

    interface IReportBuilder {
        void setHeader(String header);
        void setContent(String content);
        void setFooter(String footer);
        Report getReport();
    }

    static class TextReportBuilder implements IReportBuilder {

        private Report report = new Report();

        public void setHeader(String header) { report.header = header; }
        public void setContent(String content) { report.content = content; }
        public void setFooter(String footer) { report.footer = footer; }
        public Report getReport() { return report; }
    }

    static class HtmlReportBuilder implements IReportBuilder {

        private Report report = new Report();

        public void setHeader(String header) { report.header = "<h1>" + header + "</h1>"; }
        public void setContent(String content) { report.content = "<p>" + content + "</p>"; }
        public void setFooter(String footer) { report.footer = "<footer>" + footer + "</footer>"; }
        public Report getReport() { return report; }
    }

    static class ReportDirector {
        public void construct(IReportBuilder builder) {
            builder.setHeader("Report Title");
            builder.setContent("Report Content");
            builder.setFooter("Report Footer");
        }
    }

    static class Product implements Cloneable {
        String name;
        double price;
        int quantity;

        public Product clone() {
            try { return (Product) super.clone(); }
            catch (Exception e) { return null; }
        }
    }

    static class Discount implements Cloneable {
        String description;
        double amount;

        public Discount clone() {
            try { return (Discount) super.clone(); }
            catch (Exception e) { return null; }
        }
    }

    static class Order implements Cloneable {

        List<Product> products = new ArrayList<>();
        List<Discount> discounts = new ArrayList<>();
        double deliveryCost;
        String paymentMethod;

        public Order clone() {
            try {
                Order copy = (Order) super.clone();

                copy.products = new ArrayList<>();
                for (Product p : products)
                    copy.products.add(p.clone());

                copy.discounts = new ArrayList<>();
                for (Discount d : discounts)
                    copy.discounts.add(d.clone());

                return copy;
            } catch (Exception e) {
                return null;
            }
        }

        public void show() {
            System.out.println("Payment: " + paymentMethod);
            System.out.println("Delivery: " + deliveryCost);
            for (Product p : products)
                System.out.println("Product: " + p.name + " x" + p.quantity);
            for (Discount d : discounts)
                System.out.println("Discount: " + d.description);
        }
    }

    public static void main(String[] args) throws Exception {

        ConfigurationManager config1 = ConfigurationManager.getInstance();
        ConfigurationManager config2 = ConfigurationManager.getInstance();

        config1.set("appName", "MyApp");
        config1.set("version", "1.0");

        System.out.println(config2.get("appName"));

        config1.saveToFile("config.txt");
        config1.loadFromFile("config.txt");

        ExecutorService executor = Executors.newFixedThreadPool(3);
        for (int i = 0; i < 5; i++) {
            executor.submit(() -> {
                ConfigurationManager cm = ConfigurationManager.getInstance();
                System.out.println(cm.hashCode());
            });
        }
        executor.shutdown();

        ReportDirector director = new ReportDirector();

        IReportBuilder textBuilder = new TextReportBuilder();
        director.construct(textBuilder);
        Report textReport = textBuilder.getReport();
        textReport.show();

        IReportBuilder htmlBuilder = new HtmlReportBuilder();
        director.construct(htmlBuilder);
        Report htmlReport = htmlBuilder.getReport();
        htmlReport.show();

        Order order1 = new Order();
        order1.deliveryCost = 10;
        order1.paymentMethod = "Credit Card";

        Product p1 = new Product();
        p1.name = "Laptop";
        p1.price = 1000;
        p1.quantity = 1;
        order1.products.add(p1);

        Discount d1 = new Discount();
        d1.description = "New Year Discount";
        d1.amount = 50;
        order1.discounts.add(d1);

        Order order2 = order1.clone();
        order2.paymentMethod = "Cash";

        order1.show();
        System.out.println("---- Cloned ----");
        order2.show();
    }
}
