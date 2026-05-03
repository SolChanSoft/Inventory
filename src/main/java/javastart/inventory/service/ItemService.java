package javastart.inventory.service;

import javastart.inventory.domain.Item;
import javastart.inventory.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ItemService {

    private final ItemRepository itemRepository;

    public Item findOrCreate(String name, String specification) {
        String normalizedName = name == null ? "" : name.trim();
        String normalizedSpecification = specification == null ? "" : specification.trim();

        return itemRepository.findByNameAndSpecification(normalizedName, normalizedSpecification)
                .orElseGet(() -> {
                    Item item = new Item();
                    item.setName(normalizedName);
                    item.setSpecification(normalizedSpecification);
                    item.setActive(true);
                    return itemRepository.save(item);
                });
    }

    @Transactional(readOnly = true)
    public Item findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("품목을 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public List<Item> findActiveItems() {
        return itemRepository.findByActiveTrueOrderByNameAscSpecificationAsc();
    }

    @Transactional(readOnly = true)
    public List<Item> searchByName(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        return itemRepository.findByNameContainingIgnoreCaseOrderByNameAscSpecificationAsc(keyword.trim());
    }

    @Transactional(readOnly = true)
    public List<Item> search(String name, String specification, Boolean active) {
        String normalizedName = name == null ? "" : name.trim();
        String normalizedSpecification = specification == null ? "" : specification.trim();

        return itemRepository.search(normalizedName, normalizedSpecification, active);
    }

    public Item update(Long id, String name, String specification, boolean active) {
        Item item = findById(id);

        String normalizedName = name == null ? "" : name.trim();
        String normalizedSpecification = specification == null ? "" : specification.trim();

        if (normalizedName.isBlank()) {
            throw new IllegalArgumentException("품명은 필수입니다.");
        }

        boolean changedNameOrSpecification =
                !item.getName().equals(normalizedName)
                        || !safeString(item.getSpecification()).equals(normalizedSpecification);

        if (changedNameOrSpecification
                && itemRepository.existsByNameAndSpecification(normalizedName, normalizedSpecification)) {
            throw new IllegalArgumentException("이미 같은 품명과 규격의 품목이 존재합니다.");
        }

        item.setName(normalizedName);
        item.setSpecification(normalizedSpecification);
        item.setActive(active);

        return item;
    }

    public void changeActive(Long id, boolean active) {
        Item item = findById(id);
        item.setActive(active);
    }

    private String safeString(String value) {
        return value == null ? "" : value;
    }
}