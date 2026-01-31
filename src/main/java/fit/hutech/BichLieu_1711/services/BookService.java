package fit.hutech.BichLieu_1711.services;
import fit.hutech.BichLieu_1711.entities.Book;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
@RequiredArgsConstructor
public class BookService {
private final List<Book> books;
public List<Book> getAllBooks() {
return books;
}
	public Book getBookById(Long id) {
		return books.stream().filter(b -> b.getId().equals(id)).findFirst().orElse(null);
	}

	public synchronized void save(Book book) {
		if (book.getId() == null) {
			Long nextId = books.stream().mapToLong(b -> b.getId() == null ? 0L : b.getId()).max().orElse(0L) + 1L;
			book.setId(nextId);
			books.add(book);
		} else {
			// update existing
			for (int i = 0; i < books.size(); i++) {
				if (books.get(i).getId().equals(book.getId())) {
					books.set(i, book);
					return;
				}
			}
			books.add(book);
		}
	}

	public synchronized void deleteById(Long id) {
		books.removeIf(b -> b.getId().equals(id));
	}
}