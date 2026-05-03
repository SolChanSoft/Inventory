package javastart.inventory.repository;

import javastart.inventory.domain.StockIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface StockInRepository extends JpaRepository<StockIn, Long> {

    List<StockIn> findAllByOrderByStockInDateDescIdDesc();

    long countByStockInDate(LocalDate stockInDate);

    List<StockIn> findTop5ByOrderByStockInDateDescIdDesc();

    @Query("""
            select s
            from StockIn s
            left join s.supplier supplier
            where (:startDate is null or s.stockInDate >= :startDate)
              and (:endDate is null or s.stockInDate <= :endDate)
              and (:usageTypeId is null or s.usageType.id = :usageTypeId)
              and (:itemName is null or :itemName = '' or s.itemName like concat('%', :itemName, '%'))
              and (:supplierName is null or :supplierName = '' or supplier.companyName like concat('%', :supplierName, '%'))
            order by s.stockInDate desc, s.id desc
            """)
    List<StockIn> search(
            LocalDate startDate,
            LocalDate endDate,
            Long usageTypeId,
            String itemName,
            String supplierName
    );

    // 입고 이력을 검색하기 위한 메서드
    @Query("""
            select s
            from StockIn s
            left join fetch s.item item
            left join fetch s.supplier supplier
            where (:startDate is null or s.stockInDate >= :startDate)
              and (:endDate is null or s.stockInDate <= :endDate)
              and (:itemName is null or :itemName = '' or item.name like concat('%', :itemName, '%'))
            order by s.stockInDate desc, s.id desc
            """)
    List<StockIn> searchForHistory(
            LocalDate startDate,
            LocalDate endDate,
            String itemName
    );
}
