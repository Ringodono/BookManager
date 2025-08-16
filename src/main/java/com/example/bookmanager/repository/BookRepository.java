package com.example.bookmanager.repository;

import com.example.bookmanager.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Book entity
 * 
 * @Repository: Indicates that this is a Data Access Object (DAO)
 * JpaRepository provides basic *CRUD* operations automatically
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    // Custom query method - Spring Data JPA will implement this automatically
    Optional<Book> findByIsbn(String isbn);
    
    // Find books by author (case-insensitive)
    List<Book> findByAuthorIgnoreCase(String author);
    
    // Find books by title containing a keyword (case-insensitive)
    List<Book> findByTitleContainingIgnoreCase(String keyword);
    
    // Custom JPQL query to find books by author and title
    @Query("SELECT b FROM Book b WHERE b.author = :author AND b.title LIKE %:title%")
    List<Book> findBooksByAuthorAndTitleContaining(@Param("author") String author, 
                                                  @Param("title") String title);
    
    // Check if a book exists by ISBN
    boolean existsByIsbn(String isbn);
}