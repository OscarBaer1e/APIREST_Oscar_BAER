package com.oscarbaer.mmi.apirest.controller;

import com.oscarbaer.mmi.apirest.domain.Category;
import com.oscarbaer.mmi.apirest.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/books-per-category")
    public Map<Category, Long> booksPerCategory() {
        return statsService.booksPerCategory();
    }

    @GetMapping("/top-authors")
    public List<Map<String, Object>> topAuthors(@RequestParam(defaultValue = "3") int limit) {
        return statsService.topAuthors(limit);
    }
}
