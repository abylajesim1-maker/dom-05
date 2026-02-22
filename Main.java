public class Main {

    //singleton
    static class ConfigurationManager {

        private static volatile ConfigurationManager instance;
        private final java.util.Map<String, String> settings =
                new java.util.concurrent.ConcurrentHashMap<>();

        private ConfigurationManager() {
            loadFromFile("config.txt");
        }

        public static ConfigurationManager getInstance() {
            if (instance == null) {
                synchronized (ConfigurationManager.class) {
                    if (instance == null) {
                        instance = new ConfigurationManager();
                    }
                }
            }
            return instance;
        }

        public String get(String key) {
            if (!settings.containsKey(key)) {
                throw new RuntimeException("Настройка не найдена: " + key);
            }
            return settings.get(key);
        }

        public void set(String key, String value) {
            settings.put(key, value);
        }

        public void loadFromFile(String path) {
            java.io.File file = new java.io.File(path);
            if (!file.exists()) return;

            try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("=");
                    if (parts.length == 2) {
                        settings.put(parts[0], parts[1]);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public void saveToFile(String path) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(path))) {
                for (var entry : settings.entrySet()) {
                    writer.println(entry.getKey() + "=" + entry.getValue());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    //builder
    static class Report {
        private String header;
        private String content;
        private String footer;

        public void setHeader(String header) { this.header = header; }
        public void setContent(String content) { this.content = content; }
        public void setFooter(String footer) { this.footer = footer; }

        @Override
        public String toString() {
            return header + "\n" + content + "\n" + footer;
        }
    }

    interface IReportBuilder {
        void setHeader(String header);
        void setContent(String content);
        void setFooter(String footer);
        Report getReport();
    }

    static class TextReportBuilder implements IReportBuilder {
        private final Report report = new Report();

        public void setHeader(String header) { report.setHeader(header); }
        public void setContent(String content) { report.setContent(content); }
        public void setFooter(String footer) { report.setFooter(footer); }
        public Report getReport() { return report; }
    }

    static class HtmlReportBuilder implements IReportBuilder {
        private final Report report = new Report();

        public void setHeader(String header) { report.setHeader("<h1>" + header + "</h1>"); }
        public void setContent(String content) { report.setContent("<p>" + content + "</p>"); }
        public void setFooter(String footer) { report.setFooter("<footer>" + footer + "</footer>"); }
        public Report getReport() { return report; }
    }

    static class ReportDirector {
        public Report construct(IReportBuilder builder) {
            builder.setHeader("Отчет за день");
            builder.setContent("Продажи выросли на 20%");
            builder.setFooter("© 2026 Компания");
            return builder.getReport();
        }
    }

    //prototype
    static class Product implements Cloneable {
        String name;
        double price;
        int quantity;

        @Override
        protected Product clone() {
            try {
                return (Product) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    static class Discount implements Cloneable {
        String description;
        double amount;

        @Override
        protected Discount clone() {
            try {
                return (Discount) super.clone();
            } catch (CloneNotSupportedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    static class Order implements Cloneable {
        java.util.List<Product> products = new java.util.ArrayList<>();
        java.util.List<Discount> discounts = new java.util.ArrayList<>();
        double deliveryCost;
        String paymentMethod;

        @Override
        protected Order clone() {
            try {
                Order copy = (Order) super.clone();
                copy.products = new java.util.ArrayList<>();
                for (Product p : products) copy.products.add(p.clone());

                copy.discounts = new java.util.ArrayList<>();
                for (Discount d : discounts) copy.discounts.add(d.clone());

                return copy;
            } catch (CloneNotSupportedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    //main
    public static void main(String[] args) {

        //singleton test
        Runnable task = () -> {
            ConfigurationManager config = ConfigurationManager.getInstance();
            config.set("app.name", "MyJavaApp");
            System.out.println(Thread.currentThread().getName()
                    + " | hash=" + config.hashCode());
        };

        for (int i = 0; i < 5; i++) {
            new Thread(task).start();
        }

        ConfigurationManager.getInstance().saveToFile("config.txt");

        //builder test
        ReportDirector director = new ReportDirector();

        Report textReport = director.construct(new TextReportBuilder());
        System.out.println("\nTEXT REPORT:\n" + textReport);

        Report htmlReport = director.construct(new HtmlReportBuilder());
        System.out.println("\nHTML REPORT:\n" + htmlReport);

        //prototype test
        Order baseOrder = new Order();
        baseOrder.deliveryCost = 300;
        baseOrder.paymentMethod = "Карта";

        Product laptop = new Product();
        laptop.name = "Ноутбук";
        laptop.price = 100000;
        laptop.quantity = 1;

        baseOrder.products.add(laptop);

        Order clonedOrder = baseOrder.clone();
        clonedOrder.products.get(0).quantity = 2;

        System.out.println("\nPrototype test:");
        System.out.println("Base order qty: " + baseOrder.products.get(0).quantity);
        System.out.println("Cloned order qty: " + clonedOrder.products.get(0).quantity);
    }
}