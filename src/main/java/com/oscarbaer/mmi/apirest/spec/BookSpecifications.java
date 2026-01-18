package com.oscarbaer.mmi.apirest.spec;

import com.oscarbaer.mmi.apirest.domain.Book;
import com.oscarbaer.mmi.apirest.domain.Category;
import org.springframework.data.jpa.domain.Specification;

public class BookSpecifications {

    public static Specification<Book> titleContains(String title) {
        return (root, query, builder) ->
                title == null ? null : builder.like(builder.lower(root.get("title")), "%" + title.toLowerCase() + "%");
    }

    public static Specification<Book> hasAuthor(Long authorId) {
        return (root, query, builder) ->
                authorId == null ? null : builder.equal(root.get("author").get("id"), authorId);
    }

    public static Specification<Book> hasCategory(Category category) {
        return (root, query, builder) ->
                category == null ? null : builder.equal(root.get("category"), category);
    }

    public static Specification<Book> yearFrom(Integer yearFrom) {
        return (root, query, builder) ->
                yearFrom == null ? null : builder.greaterThanOrEqualTo(root.get("year"), yearFrom);
    }

    public static Specification<Book> yearTo(Integer yearTo) {
        return (root, query, builder) ->
                yearTo == null ? null : builder.lessThanOrEqualTo(root.get("year"), yearTo);
    }
}
