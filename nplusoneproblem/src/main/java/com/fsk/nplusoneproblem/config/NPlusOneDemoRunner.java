package com.fsk.nplusoneproblem.config;

import com.fsk.nplusoneproblem.domain.Author;
import com.fsk.nplusoneproblem.domain.Book;
import com.fsk.nplusoneproblem.repository.AuthorRepository;
import com.fsk.nplusoneproblem.service.NPlusOneDemoService;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NPlusOneDemoRunner {

    @Bean
    CommandLineRunner seedAndRunNPlusOneDemo(AuthorRepository authorRepository, NPlusOneDemoService nPlusOneDemoService) {
        return args -> {
            if (authorRepository.findAll().isEmpty()) {
                seed(authorRepository);
            }
            nPlusOneDemoService.runNPlusOneScenario();
        };
    }

    private void seed(AuthorRepository authorRepository) {
        seedAuthor(authorRepository, "Orhan Pamuk", "Kar", "Benim Adım Kırmızı", "Masumiyet Müzesi");
        seedAuthor(authorRepository, "Yaşar Kemal", "İnce Memed", "Yer Demir Gök Bakır", "Ortadirek");
        seedAuthor(authorRepository, "Gabriel García Márquez", "Yüzyıllık Yalnızlık", "Kolera Günlerinde Aşk", "General'in Yaz Bahçesinde");
        seedAuthor(authorRepository, "Franz Kafka", "Dönüşüm", "Dava", "Şato");
        seedAuthor(authorRepository, "Jane Austen", "Gurur ve Önyargı", "Akıl ve Duygu", "Emma");
    }

    private void seedAuthor(AuthorRepository authorRepository, String authorName, String... bookTitles) {
        Author author = new Author(authorName);
        for (String title : bookTitles) {
            author.addBook(new Book(title));
        }
        authorRepository.save(author);
    }
}
