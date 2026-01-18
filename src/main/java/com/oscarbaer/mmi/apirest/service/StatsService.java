package com.oscarbaer.mmi.apirest.service;

import com.oscarbaer.mmi.apirest.domain.Author;
import com.oscarbaer.mmi.apirest.domain.Category;
import com.oscarbaer.mmi.apirest.repository.BookRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final BookRepository bookRepository;

    public StatsService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Map<Category, Long> booksPerCategory() {
        Map<Category, Long> result = new HashMap<>();
        List<Object[]> raw = bookRepository.countBooksByCategory();
        for (Object[] row : raw) {
            Category category = (Category) row[0];
            Long total = (Long) row[1];
            result.put(category, total);
        }
        return result;
    }

    public List<Map<String, Object>> topAuthors(int limit) {
        List<Object[]> raw = bookRepository.findTopAuthors(PageRequest.of(0, limit));
        return raw.stream()
                .map(row -> {
                    Author author = (Author) row[0];
                    Long total = (Long) row[1];
                    Map<String, Object> map = new HashMap<>();
                    map.put("authorId", author.getId());
                    map.put("name", author.getFirstName() + " " + author.getLastName());
                    map.put("bookCount", total);
                    return map;
                })
                .toList();
    }
}
