package hr.algebra;

import hr.algebra.model.Author;
import hr.algebra.model.Book;
import hr.algebra.model.Publisher;
import hr.algebra.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = JpaUtil.getEmf();

        Long authorId = createAuthor("Jozo");
        Long publisherId = createPublisher("Janko");
        createBook("Lovci u sumi", authorId, publisherId);
    }

    public static Long createAuthor(String name) {
        EntityTransaction tx = null;

        try(EntityManager em = JpaUtil.getEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Author author = new Author(name);
            em.persist(author);

            tx.commit();

            return author.getId();
        } catch (Exception e) {
            if(tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
        }

        return null;
    }

    public static Long createPublisher(String name) {
        EntityTransaction tx = null;

        try(EntityManager em = JpaUtil.getEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Publisher publisher = new Publisher(name);
            em.persist(publisher);

            tx.commit();

            return publisher.getId();
        } catch (Exception e) {
            if(tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
        }

        return null;
    }

    public static void createBook(String title, Long authorId, Long publisherId) {
        EntityTransaction tx = null;

        try(EntityManager em = JpaUtil.getEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Author author = em.find(Author.class, authorId);

            Publisher publisher = em.find(Publisher.class, publisherId);

            if(author == null || publisher == null) {
                throw new Exception("Author or Publisher doesn't exist!");
            }

            Book book = new Book();
            book.setTitle(title);
            book.setAuthor(author);
            book.setPublisher(publisher);
            em.persist(book);

            author.getBooks().add(book);
            publisher.getBooks().add(book);

            tx.commit();

        } catch (Exception e) {
            if(tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
        }

    }

    public static void connectAuthorPublisher(Long authorId, Long publisherId) {
        EntityTransaction tx = null;

        try (EntityManager em = JpaUtil.getEntityManager()){
            tx = em.getTransaction();
            tx.begin();

            if(authorId == null || publisherId == null) {
                throw new Exception("Publisher or Author doesn't exist!");
            }

            Author author = em.find(Author.class, authorId);
            Publisher publisher = em.find(Publisher.class, publisherId);

            author.getPublishers().add(publisher);
            publisher.getAuthors().add(author);

            tx.commit();
        } catch (Exception e) {
            if(tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
        }
    }
}
