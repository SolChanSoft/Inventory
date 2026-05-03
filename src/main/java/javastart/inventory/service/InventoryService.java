package javastart.inventory.service;

import javastart.inventory.domain.Inventory;
import javastart.inventory.domain.Item;
import javastart.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public Inventory getOrCreateInventory(Item item) {
        return inventoryRepository.findByItem(item)
                .orElseGet(() -> {
                    Inventory inventory = new Inventory();
                    inventory.setItem(item);
                    inventory.setQuantity(0);
                    return inventoryRepository.save(inventory);
                });
    }

    public void increase(Item item, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("증가 수량은 0보다 작을 수 없습니다.");
        }

        Inventory inventory = getOrCreateInventory(item);
        inventory.setQuantity(inventory.getQuantity() + quantity);
    }

    public void decrease(Item item, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("감소 수량은 0보다 작을 수 없습니다.");
        }

        Inventory inventory = getOrCreateInventory(item);

        if (inventory.getQuantity() < quantity) {
            throw new IllegalArgumentException("재고가 부족합니다. 현재 재고: " + inventory.getQuantity());
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);
    }

    public void adjust(Item oldItem, int oldQuantity, Item newItem, int newQuantity) {
        decrease(oldItem, oldQuantity);
        increase(newItem, newQuantity);
    }

    public void adjustStockOut(Item oldItem, int oldQuantity, Item newItem, int newQuantity) {
        increase(oldItem, oldQuantity);
        decrease(newItem, newQuantity);
    }

    @Transactional(readOnly = true)
    public List<Inventory> findAll() {
        return inventoryRepository.findAllByOrderByItemNameAscItemSpecificationAsc();
    }

    @Transactional(readOnly = true)
    public List<Inventory> search(String itemName, boolean lowStockOnly) {
        int lowStockQuantity = 5;
        return inventoryRepository.search(itemName, lowStockOnly, lowStockQuantity);
    }
}