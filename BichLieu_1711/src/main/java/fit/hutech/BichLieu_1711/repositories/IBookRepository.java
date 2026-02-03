package fit.hutech.BichLieu_1711.repositories;
import fit.hutech.BichLieu_1711.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
@Repository
public interface IBookRepository extends
PagingAndSortingRepository<Book, Long>, JpaRepository<Book, Long> {
default List<Book> findAllBooks(Integer pageNo,
Integer pageSize,
String sortBy) {
return findAll(PageRequest.of(pageNo,
pageSize,
Sort.by(sortBy)))
.getContent();
}
}