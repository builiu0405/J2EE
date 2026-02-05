package fit.hutech.BichLieu_1711.controllers;

import fit.hutech.BichLieu_1711.daos.Cart;
import fit.hutech.BichLieu_1711.daos.Item;
import fit.hutech.BichLieu_1711.entities.Invoice;
import fit.hutech.BichLieu_1711.entities.ItemInvoice;
import fit.hutech.BichLieu_1711.entities.User;
import fit.hutech.BichLieu_1711.repositories.IInvoiceRepository;
import fit.hutech.BichLieu_1711.repositories.IItemInvoiceRepository;
import fit.hutech.BichLieu_1711.services.CartService;
import fit.hutech.BichLieu_1711.services.BookService;
import fit.hutech.BichLieu_1711.services.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final IInvoiceRepository invoiceRepository;
    private final IItemInvoiceRepository itemInvoiceRepository;
    private final BookService bookService;
    private final UserService userService;

    public CartController(
            CartService cartService,
            IInvoiceRepository invoiceRepository,
            IItemInvoiceRepository itemInvoiceRepository,
            BookService bookService,
            UserService userService) {
        this.cartService = cartService;
        this.invoiceRepository = invoiceRepository;
        this.itemInvoiceRepository = itemInvoiceRepository;
        this.bookService = bookService;
        this.userService = userService;
    }

    @GetMapping
    public String showCart(HttpSession session, @NotNull Model model) {
        model.addAttribute("cart", cartService.getCart(session));
        model.addAttribute("totalPrice", cartService.getSumPrice(session));
        model.addAttribute("totalQuantity", cartService.getSumQuantity(session));
        return "book/cart";
    }

    @GetMapping("/add/{id}")
    public String addToCart(HttpSession session, @PathVariable Long id) {
        var book = bookService.getBookByIdOrNull(id);
        if (book != null) {
            var cart = cartService.getCart(session);
            cart.addItems(new Item(book.getId(), book.getTitle(), book.getPrice(), 1));
            cartService.updateCart(session, cart);
        }
        return "redirect:/books";
    }

    @GetMapping("/removeFromCart/{id}")
    public String removeFromCart(HttpSession session, @PathVariable Long id) {
        var cart = cartService.getCart(session);
        cart.removeItems(id);
        cartService.updateCart(session, cart);
        return "redirect:/cart";
    }

    @GetMapping("/updateCart/{id}/{quantity}")
    public String updateCart(HttpSession session,
                             @PathVariable Long id,
                             @PathVariable int quantity) {
        var cart = cartService.getCart(session);
        cart.updateItems(id, quantity);
        cartService.updateCart(session, cart);
        return "redirect:/cart";
    }

    @GetMapping("/clearCart")
    public String clearCart(HttpSession session) {
        cartService.removeCart(session);
        return "redirect:/cart"; // ✅ FIX
    }

    @GetMapping("/checkout")
    public String checkout(HttpSession session, Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/auth/login";
        }

        // ✅ LẤY ĐÚNG USER ĐANG LOGIN
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartService.getCart(session);
        if (cart.getCartItems().isEmpty()) {
            return "redirect:/cart";
        }

        // ===== CREATE INVOICE =====
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber("INV-" + System.currentTimeMillis());
        invoice.setUser(user); // ⭐ QUAN TRỌNG
        invoice.setCreatedDate(LocalDateTime.now());

        double totalAmount = cart.getCartItems()
                .stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();

        invoice.setTotalAmount(totalAmount);

        Invoice savedInvoice = invoiceRepository.save(invoice);

        // ===== SAVE ITEM INVOICE =====
        for (Item item : cart.getCartItems()) {
            ItemInvoice itemInvoice = new ItemInvoice();
            itemInvoice.setInvoice(savedInvoice);
            itemInvoice.setQuantity(item.getQuantity());
            itemInvoice.setUnitPrice(item.getPrice());

            var book = bookService.getBookByIdOrNull(item.getBookId());
            if (book != null) {
                itemInvoice.setBook(book);
                itemInvoiceRepository.save(itemInvoice);
            }
        }

        // ===== CLEAR CART =====
        cartService.removeCart(session);

        return "redirect:/cart/success";
    }

    @GetMapping("/success")
    public String orderSuccess() {
        return "book/order-success";
    }
}
