package javastart.inventory.repository;

import javastart.inventory.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

    Optional<Item> findByNameAndSpecification(String name, String specification);

    List<Item> findByActiveTrueOrderByNameAscSpecificationAsc();

    List<Item> findByNameContainingIgnoreCaseOrderByNameAscSpecificationAsc(String name);

    boolean existsByNameAndSpecification(String name, String specification);

    // 품목 관리 화면 검색용 쿼리
    @Query("""
            select i
            from Item i
            where (:name is null or :name = '' or i.name like concat('%', :name, '%'))
              and (:specification is null or :specification = '' or i.specification like concat('%', :specification, '%'))
              and (:active is null or i.active = :active)
            order by i.name asc, i.specification asc
            """)
    List<Item> search(
            String name,
            String specification,
            Boolean active
    );
}