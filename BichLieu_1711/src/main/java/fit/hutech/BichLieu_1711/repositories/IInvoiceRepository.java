package fit.hutech.BichLieu_1711.repositories;

import fit.hutech.BichLieu_1711.entities.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IInvoiceRepository extends JpaRepository<Invoice, Long> {

    // Lấy danh sách hóa đơn theo user_id
    List<Invoice> findByUser_Id(Long userId);
}
