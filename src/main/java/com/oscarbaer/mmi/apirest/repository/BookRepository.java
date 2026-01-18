package com.oscarbaer.mmi.apirest.repository;

import com.oscarbaer.mmi.apirest.domain.Book;
import com.oscarbaer.mmi.apirest.domain.Category;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    long countByCategory(Category category);

    @Query("select b.category as category, count(b) as total from Book b group by b.category")
    List<Object[]> countBooksByCategory();

    @Query("select b.author as author, count(b) as total from Book b group by b.author order by total desc")
    List<Object[]> findTopAuthors(Pageable pageable);
}
