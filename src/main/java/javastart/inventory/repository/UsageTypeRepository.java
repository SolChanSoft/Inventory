package javastart.inventory.repository;

import javastart.inventory.domain.UsageType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UsageTypeRepository extends JpaRepository<UsageType, Long> {

    List<UsageType> findByActiveTrueOrderByNameAsc();

    boolean existsByName(String name);

    //용도 검색과 중복 체크쿼리
    @Query("""
            select u
            from UsageType u
            where (:name is null or :name = '' or u.name like concat('%', :name, '%'))
              and (:active is null or u.active = :active)
            order by u.name asc
            """)
    List<UsageType> search(String name, Boolean active);
}
