package com.skill3.main;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.query.Query;

import com.skill3.entity.Product;
import com.skill3.util.HibernateUtil;

public class HQLDemo {

    public static void main(String[] args) {

        Session session = HibernateUtil.getSessionFactory().openSession();

        // 1. Sort by price (Ascending)
        System.out.println("---- Price Ascending ----");
        Query<Product> q1 = session.createQuery(
                "from Product p order by p.price asc", Product.class);
        printProducts(q1.list());

        // 2. Sort by price (Descending)
        System.out.println("---- Price Descending ----");
        Query<Product> q2 = session.createQuery(
                "from Product p order by p.price desc", Product.class);
        printProducts(q2.list());

        // 3. Sort by quantity (Highest first)
        System.out.println("---- Quantity Highest First ----");
        Query<Product> q3 = session.createQuery(
                "from Product p order by p.quantity desc", Product.class);
        printProducts(q3.list());

        // 4. Pagination - First 3 products
        System.out.println("---- First 3 Products ----");
        Query<Product> q4 = session.createQuery("from Product", Product.class);
        q4.setFirstResult(0);
        q4.setMaxResults(3);
        printProducts(q4.list());

        // 5. Pagination - Next 3 products
        System.out.println("---- Next 3 Products ----");
        Query<Product> q5 = session.createQuery("from Product", Product.class);
        q5.setFirstResult(3);
        q5.setMaxResults(3);
        printProducts(q5.list());

        // 6a. Count total products
        Long total = session.createQuery(
                "select count(p) from Product p", Long.class)
                .uniqueResult();
        System.out.println("Total Products = " + total);

        // 6b. Count products where quantity > 0
        Long available = session.createQuery(
                "select count(p) from Product p where p.quantity > 0", Long.class)
                .uniqueResult();
        System.out.println("Available Products = " + available);

        // 6d. Min & Max price
        Object[] minMax = session.createQuery(
                "select min(p.price), max(p.price) from Product p", Object[].class)
                .uniqueResult();
        System.out.println("Min Price = " + minMax[0]);
        System.out.println("Max Price = " + minMax[1]);

        // 7. GROUP BY description
        System.out.println("---- Group By Description ----");
        List<Object[]> groups = session.createQuery(
                "select p.description, count(p) from Product p group by p.description",
                Object[].class).list();

        for (Object[] row : groups) {
            System.out.println(row[0] + " → " + row[1]);
        }

        // 8. Price range filter
        System.out.println("---- Price Between 1000 and 60000 ----");
        Query<Product> q8 = session.createQuery(
                "from Product p where p.price between 1000 and 60000", Product.class);
        printProducts(q8.list());

        // 9. LIKE queries
        System.out.println("---- Names Starting with 'L' ----");
        printProducts(session.createQuery(
                "from Product p where p.name like 'L%'", Product.class).list());

        System.out.println("---- Names Ending with 'r' ----");
        printProducts(session.createQuery(
                "from Product p where p.name like '%r'", Product.class).list());

        System.out.println("---- Names Containing 'top' ----");
        printProducts(session.createQuery(
                "from Product p where p.name like '%top%'", Product.class).list());

        System.out.println("---- Names with length 5 ----");
        printProducts(session.createQuery(
                "from Product p where length(p.name)=5", Product.class).list());

        session.close();
    }

    private static void printProducts(List<Product> list) {
        for (Product p : list) {
            System.out.println(
                    p.getId() + " | " +
                    p.getName() + " | " +
                    p.getDescription() + " | " +
                    p.getPrice() + " | " +
                    p.getQuantity()
            );
        }
    }
}
