package fit.hutech.BichLieu_1711.controllers;
import fit.hutech.BichLieu_1711.entities.Book;
import fit.hutech.BichLieu_1711.services.BookService;
import fit.hutech.BichLieu_1711.repositories.ICategoryRepository;
import fit.hutech.BichLieu_1711.services.CartService;
import fit.hutech.BichLieu_1711.daos.Item;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
private final BookService bookService;
private final ICategoryRepository categoryRepository;
private final CartService cartService;
@GetMapping
public String showAllBooks(
@NotNull Model model,
@RequestParam(defaultValue = "0") Integer pageNo,
@RequestParam(defaultValue = "20") Integer pageSize,
@RequestParam(defaultValue = "id") String sortBy) {
model.addAttribute("books", bookService.getAllBooks(pageNo,
pageSize, sortBy));
model.addAttribute("currentPage", pageNo);
model.addAttribute("categories",
				categoryRepository.findAll());
model.addAttribute("totalPages",
bookService.getAllBooks(pageNo, pageSize, sortBy).size() / pageSize);
return "book/list";
}

@PostMapping("/add-to-cart")
public String addToCart(HttpSession session,
@RequestParam Long id,
@RequestParam String name,
@RequestParam Double price,
@RequestParam(defaultValue = "1") int quantity) {
var cart = cartService.getCart(session);
cart.addItems(new Item(id, name, price, quantity));
cartService.updateCart(session, cart);
return "redirect:/books";
}
}