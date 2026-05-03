package javastart.inventory.repository;

import javastart.inventory.domain.StockOut;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface StockOutRepository extends JpaRepository<StockOut, Long> {

    List<StockOut> findAllByOrderByStockOutDateDescIdDesc();

    long countByStockOutDate(LocalDate stockOutDate);

    List<StockOut> findTop5ByOrderByStockOutDateDescIdDesc();

    @Query("""
            select s
            from StockOut s
            where (:startDate is null or s.stockOutDate >= :startDate)
              and (:endDate is null or s.stockOutDate <= :endDate)
              and (:itemName is null or :itemName = '' or s.item.name like concat('%', :itemName, '%'))
              and (:destination is null or :destination = '' or s.destination like concat('%', :destination, '%'))
            order by s.stockOutDate desc, s.id desc
            """)
    List<StockOut> search(
            LocalDate startDate,
            LocalDate endDate,
            String itemName,
            String destination
    );
    // 출고 이력을 검색하기 위한 메서드
    @Query("""
            select s
            from StockOut s
            left join fetch s.item item
            where (:startDate is null or s.stockOutDate >= :startDate)
              and (:endDate is null or s.stockOutDate <= :endDate)
              and (:itemName is null or :itemName = '' or item.name like concat('%', :itemName, '%'))
            order by s.stockOutDate desc, s.id desc
            """)
    List<StockOut> searchForHistory(
            LocalDate startDate,
            LocalDate endDate,
            String itemName
    );
}