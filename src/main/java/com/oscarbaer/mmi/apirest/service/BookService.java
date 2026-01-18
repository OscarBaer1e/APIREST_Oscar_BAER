package com.oscarbaer.mmi.apirest.service;

import com.oscarbaer.mmi.apirest.domain.Author;
import com.oscarbaer.mmi.apirest.domain.Book;
import com.oscarbaer.mmi.apirest.domain.Category;
import com.oscarbaer.mmi.apirest.dto.BookDTO;
import com.oscarbaer.mmi.apirest.repository.AuthorRepository;
import com.oscarbaer.mmi.apirest.repository.BookRepository;
import com.oscarbaer.mmi.apirest.spec.BookSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.Year;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public BookService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public Page<BookDTO> search(String title, Long authorId, Category category, Integer yearFrom, Integer yearTo, Pageable pageable) {
        Specification<Book> spec = Specification.where(BookSpecifications.titleContains(title))
                .and(BookSpecifications.hasAuthor(authorId))
                .and(BookSpecifications.hasCategory(category))
                .and(BookSpecifications.yearFrom(yearFrom))
                .and(BookSpecifications.yearTo(yearTo));

        return bookRepository.findAll(spec, pageable)
                .map(this::toResponse);
    }

    public BookDTO getById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable avec id " + id));
        return toResponse(book);
    }

    public BookDTO create(BookDTO request) {
        validateYear(request.getYear());
        checkIsbnUnique(request.getIsbn(), null);
        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable avec id " + request.getAuthorId()));

        Book book = new Book(request.getTitle(), request.getIsbn(), request.getYear(), request.getCategory(), author);
        Book saved = bookRepository.save(book);
        return toResponse(saved);
    }

    public BookDTO update(Long id, BookDTO request) {
        validateYear(request.getYear());
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable avec id " + id));

        checkIsbnUnique(request.getIsbn(), id);
        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable avec id " + request.getAuthorId()));

        book.setTitle(request.getTitle());
        book.setIsbn(request.getIsbn());
        book.setYear(request.getYear());
        book.setCategory(request.getCategory());
        book.setAuthor(author);
        return toResponse(book);
    }

    public void delete(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livre introuvable avec id " + id));
        bookRepository.delete(book);
    }

    public Pageable buildPageable(Integer page, Integer size, String sort) {
        int pageNumber = page == null ? 0 : Math.max(page, 0);
        int pageSize = size == null ? 10 : Math.max(size, 1);

        if (sort == null || sort.isBlank()) {
            return PageRequest.of(pageNumber, pageSize);
        }

        String[] parts = sort.split(",");
        String field = parts[0];
        Sort.Direction direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1]) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(pageNumber, pageSize, Sort.by(direction, field));
    }

    private void validateYear(Integer year) {
        int currentYear = Year.now().getValue();
        if (year == null || year < 1450 || year > currentYear) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'année doit être comprise entre 1450 et " + currentYear);
        }
    }

    private void checkIsbnUnique(String isbn, Long excludeId) {
        boolean exists = excludeId == null
                ? bookRepository.existsByIsbn(isbn)
                : bookRepository.existsByIsbnAndIdNot(isbn, excludeId);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN déjà utilisé");
        }
    }

    private BookDTO toResponse(Book book) {
        String authorName = book.getAuthor().getFirstName() + " " + book.getAuthor().getLastName();
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setYear(book.getYear());
        dto.setCategory(book.getCategory());
        dto.setAuthorId(book.getAuthor().getId());
        dto.setAuthorName(authorName);
        return dto;
    }
}
