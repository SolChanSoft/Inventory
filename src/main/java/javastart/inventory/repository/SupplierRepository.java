package javastart.inventory.repository;

import javastart.inventory.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    List<Supplier> findByCompanyNameContainingIgnoreCaseOrderByCompanyNameAsc(String companyName);

    List<Supplier> findByCompanyNameContainingIgnoreCaseAndActiveTrueOrderByCompanyNameAsc(String companyName);

    Optional<Supplier> findByCompanyName(String companyName);

    boolean existsByCompanyName(String companyName);

    // 검색조건 과 사용여부 검색
    @Query("""
            select s
            from Supplier s
            where (:companyName is null or :companyName = '' or s.companyName like concat('%', :companyName, '%'))
              and (:phone is null or :phone = '' or s.phone like concat('%', :phone, '%'))
              and (:active is null or s.active = :active)
            order by s.companyName asc
            """)
    List<Supplier> search(
            String companyName,
            String phone,
            Boolean active
    );
}
