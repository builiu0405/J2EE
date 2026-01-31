package fit.hutech.BichLieu_1711.controllers;

import fit.hutech.BichLieu_1711.entities.Book;
import fit.hutech.BichLieu_1711.services.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/books")
@RequiredArgsConstructor
public class BookController {
	private final BookService bookService;

	@GetMapping
	public String showAllBooks(Model model) {
		model.addAttribute("books", bookService.getAllBooks());
		return "book/list";
	}

	@GetMapping("/add")
	public String addForm(Model model) {
		model.addAttribute("book", new Book());
		return "book/form";
	}

	@PostMapping("/save")
	public String saveBook(@Valid @ModelAttribute("book") Book book, BindingResult bindingResult) {
		if (bindingResult.hasErrors()) {
			return "book/form";
		}
		bookService.save(book);
		return "redirect:/books";
	}

	@GetMapping("/edit/{id}")
	public String editForm(@PathVariable("id") Long id, Model model) {
		Book book = bookService.getBookById(id);
		if (book == null) {
			return "redirect:/books";
		}
		model.addAttribute("book", book);
		return "book/form";
	}

	@GetMapping("/delete/{id}")
	public String delete(@PathVariable("id") Long id) {
		bookService.deleteById(id);
		return "redirect:/books";
	}
}