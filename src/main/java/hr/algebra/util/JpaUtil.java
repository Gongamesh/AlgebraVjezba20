package hr.algebra.util;


import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaUtil {
    private static final EntityManagerFactory emf;

    static {
        emf = Persistence.createEntityManagerFactory("literature");
    }

    public static EntityManagerFactory getEmf() {
        return emf;
    }

    public static void shutdown() {
        emf.close();
    }
}
