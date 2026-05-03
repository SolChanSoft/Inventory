package javastart.inventory.repository;

import javastart.inventory.domain.Inventory;
import javastart.inventory.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByItem(Item item);

    List<Inventory> findAllByOrderByItemNameAscItemSpecificationAsc();

    long countByQuantityLessThanEqual(Integer quantity);

    List<Inventory> findTop5ByQuantityLessThanEqualOrderByQuantityAscItemNameAsc(Integer quantity);

    @Query("""
            select coalesce(sum(i.quantity), 0)
            from Inventory i
            """)
    Long sumQuantity();

    @Query("""
            select i
            from Inventory i
            where (:itemName is null or :itemName = '' or i.item.name like concat('%', :itemName, '%'))
              and (:lowStockOnly = false or i.quantity <= :lowStockQuantity)
            order by i.item.name asc, i.item.specification asc
            """)
    List<Inventory> search(String itemName, boolean lowStockOnly, int lowStockQuantity);
}