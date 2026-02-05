package fit.hutech.BichLieu_1711.repositories;

import fit.hutech.BichLieu_1711.entities.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IBookRepository extends JpaRepository<Book, Long> {
    // Tìm kiếm phân trang
    Page<Book> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
}