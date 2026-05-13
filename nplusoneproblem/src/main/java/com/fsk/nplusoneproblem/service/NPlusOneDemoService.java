package com.fsk.nplusoneproblem.service;

import com.fsk.nplusoneproblem.domain.Author;
import com.fsk.nplusoneproblem.repository.AuthorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class NPlusOneDemoService {

    private final AuthorRepository authorRepository;


    /**
     * N+1 problem cozumleri
     * 
     * 1. Join Fetch
     * 2. Entity Graph
     * 3. Batch Fetch
     * 4. DTO Projection
     * 5. Caching
     * 
     */

    @Transactional(readOnly = true)
    public void runNPlusOneScenario() {
        log.info("N+1 demo is starting...");
        List<Author> authors = authorRepository.findAll();

        for (Author author : authors) {
            log.info("{} -> book count: {}", author.getName(), author.getBooks().size());
        }
    }
}
