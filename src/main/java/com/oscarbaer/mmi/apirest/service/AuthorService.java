package com.oscarbaer.mmi.apirest.service;

import com.oscarbaer.mmi.apirest.domain.Author;
import com.oscarbaer.mmi.apirest.dto.AuthorDTO;
import com.oscarbaer.mmi.apirest.repository.AuthorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository) {
        this.authorRepository = authorRepository;
    }

    public List<AuthorDTO> getAll() {
        return authorRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AuthorDTO getById(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable avec id " + id));
        return toResponse(author);
    }

    public AuthorDTO create(AuthorDTO request) {
        Author author = new Author(request.getFirstName(), request.getLastName(), request.getBirthYear());
        Author saved = authorRepository.save(author);
        return toResponse(saved);
    }

    public AuthorDTO update(Long id, AuthorDTO request) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable avec id " + id));

        author.setFirstName(request.getFirstName());
        author.setLastName(request.getLastName());
        author.setBirthYear(request.getBirthYear());
        return toResponse(author);
    }

    public void delete(Long id) {
        Author author = authorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auteur introuvable avec id " + id));
        authorRepository.delete(author);
    }

    private AuthorDTO toResponse(Author author) {
        AuthorDTO dto = new AuthorDTO();
        dto.setId(author.getId());
        dto.setFirstName(author.getFirstName());
        dto.setLastName(author.getLastName());
        dto.setBirthYear(author.getBirthYear());
        return dto;
    }
}
