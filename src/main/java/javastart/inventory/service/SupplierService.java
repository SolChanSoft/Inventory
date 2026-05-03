package javastart.inventory.service;

import javastart.inventory.domain.Supplier;
import javastart.inventory.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;

    @Transactional(readOnly = true)
    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Supplier> searchByCompanyName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return supplierRepository
                .findByCompanyNameContainingIgnoreCaseAndActiveTrueOrderByCompanyNameAsc(keyword.trim());
    }

    @Transactional(readOnly = true)
    public List<Supplier> search(String companyName, String phone, Boolean active) {
        String normalizedCompanyName = companyName == null ? "" : companyName.trim();
        String normalizedPhone = phone == null ? "" : phone.trim();

        return supplierRepository.search(normalizedCompanyName, normalizedPhone, active);
    }

    public Supplier save(String companyName, String phone, String address, String memo) {
        String normalizedCompanyName = companyName == null ? "" : companyName.trim();

        if (normalizedCompanyName.isBlank()) {
            throw new IllegalArgumentException("상호는 필수입니다.");
        }

        if (supplierRepository.existsByCompanyName(normalizedCompanyName)) {
            throw new IllegalArgumentException("이미 등록된 구입처입니다.");
        }

        Supplier supplier = new Supplier();
        supplier.setCompanyName(normalizedCompanyName);
        supplier.setPhone(phone);
        supplier.setAddress(address);
        supplier.setMemo(memo);
        supplier.setActive(true);

        return supplierRepository.save(supplier);
    }

    public Supplier update(
            Long id,
            String companyName,
            String phone,
            String address,
            String memo,
            boolean active
    ) {
        Supplier supplier = findById(id);

        String normalizedCompanyName = companyName == null ? "" : companyName.trim();

        if (normalizedCompanyName.isBlank()) {
            throw new IllegalArgumentException("상호는 필수입니다.");
        }

        boolean changedCompanyName = !supplier.getCompanyName().equals(normalizedCompanyName);

        if (changedCompanyName && supplierRepository.existsByCompanyName(normalizedCompanyName)) {
            throw new IllegalArgumentException("이미 등록된 구입처입니다.");
        }

        supplier.setCompanyName(normalizedCompanyName);
        supplier.setPhone(phone);
        supplier.setAddress(address);
        supplier.setMemo(memo);
        supplier.setActive(active);

        return supplier;
    }

    public void changeActive(Long id, boolean active) {
        Supplier supplier = findById(id);
        supplier.setActive(active);
    }

    @Transactional(readOnly = true)
    public Supplier findById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("구입처를 찾을 수 없습니다."));
    }
}