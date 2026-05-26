package hr.algebra;

import hr.algebra.model.Author;
import hr.algebra.model.Book;
import hr.algebra.model.Publisher;
import hr.algebra.util.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;



import java.util.List;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = JpaUtil.getEmf();

        Long authorId = createAuthor("Jozo");
        Long publisherId = createPublisher("Janko");
        Long bookId = createBook("Lovci u sumi", authorId, publisherId);
        selectAuthorsWithBooks();
        updateBookTitle(bookId, "Crvenkapica");
        Long bid2 = createBook("Test", authorId, publisherId);
        selectAuthorsWithBooks();
        deleteBook(bid2);
        selectAuthorsWithBooks();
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

    public static Long createBook(String title, Long authorId, Long publisherId) {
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

            return book.getId();
        } catch (Exception e) {
            if(tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
        }
        return  null;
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

    public static void selectAuthorsWithBooks() {
        try(EntityManager em = JpaUtil.getEntityManager()) {

            Query query = em.createQuery("SELECT a FROM Author a");
            List<Author> authors = query.getResultList();
            System.out.println("Authors and their books:");
            for (Author author : authors) {
                System.out.println(author.getName());
                for (Book book : author.getBooks()) {
                    System.out.println(book.getTitle());
                }
            }

        }
    }

    public static void updateBookTitle(Long bookId, String newTitle) {
        EntityTransaction tx = null;

        try(EntityManager em = JpaUtil.getEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Book book = em.find(Book.class, bookId);
            if(book != null) {
                book.setTitle(newTitle);
                em.merge(book);
            }

            tx.commit();
        } catch (Exception e) {
            if(tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
        }
    }

    public static void deleteBook(Long bookId) {
        EntityTransaction tx = null;

        try(EntityManager em = JpaUtil.getEntityManager()) {
            tx = em.getTransaction();
            tx.begin();

            Book book = em.find(Book.class, bookId);
            if(book != null) {
                em.remove(book);
            }

            tx.commit();
        } catch (Exception e) {
            if(tx != null) {
                tx.rollback();
            }
            e.printStackTrace();
        }
    }
}
