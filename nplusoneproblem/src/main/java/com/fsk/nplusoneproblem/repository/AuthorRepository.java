package com.fsk.nplusoneproblem.repository;

import com.fsk.nplusoneproblem.domain.Author;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    boolean existsById(Long id);

}
