package fit.hutech.BichLieu_1711.controllers;
import fit.hutech.BichLieu_1711.entities.Book;
import fit.hutech.BichLieu_1711.entities.User;
import fit.hutech.BichLieu_1711.services.BookService;
import fit.hutech.BichLieu_1711.repositories.ICategoryRepository;
import fit.hutech.BichLieu_1711.services.CartService;
import fit.hutech.BichLieu_1711.daos.Item;
import fit.hutech.BichLieu_1711.services.CategoryService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
@Controller
@RequestMapping("/books")
public class BookController {
private final BookService bookService;
private final CategoryService categoryService;
private final CartService cartService;

public BookController(BookService bookService, CategoryService categoryService, CartService cartService) {
    this.bookService = bookService;
    this.categoryService = categoryService;
    this.cartService = cartService;
}
@GetMapping
public String showAllBooks(@NotNull Model model,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "0") Integer pageNo,
                           @RequestParam(defaultValue = "20") Integer pageSize,
                           @RequestParam(defaultValue = "id") String sortBy) {
    
    // Nếu có keyword thì search, không thì show all
    Page<Book> bookPage;
    if (keyword != null && !keyword.trim().isEmpty()) {
        bookPage = bookService.searchBooks(keyword, pageNo, pageSize, sortBy);
    } else {
        bookPage = bookService.getAllBooks(pageNo, pageSize, sortBy);
    }
    
    model.addAttribute("books", bookPage.getContent());
    model.addAttribute("currentPage", pageNo);
    model.addAttribute("totalPages", bookPage.getTotalPages());
    model.addAttribute("categories", categoryService.getAllCategories());
    model.addAttribute("keyword", keyword);
    
    return "book/list";
}
@PreAuthorize("hasRole('ADMIN')")
@GetMapping({"/add", "/create"})
public String addBookForm(@NotNull Model model) {
model.addAttribute("book", new Book());
model.addAttribute("categories",
categoryService.getAllCategories());
return "book/add";
}
@PreAuthorize("hasRole('ADMIN')")
@PostMapping("/add")
public String addBook(
@Valid @ModelAttribute("book") Book book,
@NotNull BindingResult bindingResult,
Model model) {
if (bindingResult.hasErrors()) {
var errors = bindingResult.getAllErrors()
.stream()
.map(DefaultMessageSourceResolvable::getDefaultMessage)
.toArray(String[]::new);
model.addAttribute("errors", errors);
model.addAttribute("categories",
categoryService.getAllCategories());
return "book/add";
}
bookService.addBook(book);
return "redirect:/books";
}
@PostMapping("/add-to-cart")
public String addToCart(HttpSession session,
        @RequestParam long id,
        @RequestParam String name,
        @RequestParam double price,
        @RequestParam(defaultValue = "1") int quantity,
        @RequestHeader(value = "Referer", required = false) String referer,
        org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

    var cart = cartService.getCart(session);
    cart.addItems(new Item(id, name, price, quantity));
    cartService.updateCart(session, cart);

    redirectAttributes.addFlashAttribute("successMessage", "Sản phẩm đã được thêm vào giỏ hàng!");

    // quay lại trang đang đứng (list hoặc detail)
    return "redirect:" + (referer != null ? referer : "/books");
}

@GetMapping("/{id}")
public String viewBookDetail(@PathVariable long id, Model model) {
var book = bookService.getBookByIdOrNull(id);
if (book == null) {
return "redirect:/books";
}
model.addAttribute("book", book);
return "book/detail";
}

@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/edit/{id}")
public String editBookForm(@PathVariable long id, Model model) {
var book = bookService.getBookByIdOrNull(id);
if (book == null) {
return "redirect:/books";
}
model.addAttribute("book", book);
model.addAttribute("categories", categoryService.getAllCategories());
return "book/form";
}

@PreAuthorize("hasRole('ADMIN')")
@PostMapping("/edit/{id}")
public String editBook(
@PathVariable long id,
@Valid @ModelAttribute("book") Book book,
BindingResult bindingResult,
Model model) {
if (bindingResult.hasErrors()) {
var errors = bindingResult.getAllErrors()
.stream()
.map(DefaultMessageSourceResolvable::getDefaultMessage)
.toArray(String[]::new);
model.addAttribute("errors", errors);
model.addAttribute("categories", categoryService.getAllCategories());
return "book/form";
}
book.setId(id);
bookService.updateBook(book);
return "redirect:/books";
}

@PreAuthorize("hasRole('ADMIN')")
@GetMapping("/delete/{id}")
public String deleteBook(@PathVariable long id) {
bookService.deleteBook(id);
return "redirect:/books";
}

@GetMapping("/search")
public String searchBooks(@RequestParam(required = false) String keyword,
@NotNull Model model,
@RequestParam(defaultValue = "0") Integer pageNo,
@RequestParam(defaultValue = "20") Integer pageSize,
@RequestParam(defaultValue = "id") String sortBy) {
if (keyword == null || keyword.trim().isEmpty()) {
return "redirect:/books";
}
var searchResults = bookService.searchBooks(keyword, pageNo, pageSize, sortBy);
model.addAttribute("books", searchResults.getContent());
model.addAttribute("currentPage", pageNo);
model.addAttribute("totalPages", searchResults.getTotalPages());
model.addAttribute("categories", categoryService.getAllCategories());
model.addAttribute("keyword", keyword);
return "book/list";
}
}
