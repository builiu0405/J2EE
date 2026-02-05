package fit.hutech.BichLieu_1711.controllers;

import fit.hutech.BichLieu_1711.entities.Invoice;
import fit.hutech.BichLieu_1711.entities.User;
import fit.hutech.BichLieu_1711.repositories.IInvoiceRepository;
import fit.hutech.BichLieu_1711.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final IInvoiceRepository invoiceRepository;
    private final UserService userService;

    public OrderController(IInvoiceRepository invoiceRepository, UserService userService) {
        this.invoiceRepository = invoiceRepository;
        this.userService = userService;
    }

    @GetMapping
    public String orderList(Model model, Authentication authentication) {

        // ===== CHƯA ĐĂNG NHẬP =====
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            return "redirect:/auth/login";
        }

        // ===== LẤY USER ĐANG LOGIN =====
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Long userId = user.getId();

        // ===== LẤY DANH SÁCH HÓA ĐƠN =====
        List<Invoice> invoices = invoiceRepository.findByUser_Id(userId);

        // ===== ĐƯA RA VIEW =====
        model.addAttribute("invoices", invoices);

        return "order/list";
    }
}
