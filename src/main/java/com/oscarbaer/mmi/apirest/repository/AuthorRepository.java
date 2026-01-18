package com.oscarbaer.mmi.apirest.repository;

import com.oscarbaer.mmi.apirest.domain.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}
