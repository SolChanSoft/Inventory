package javastart.inventory.service;

import javastart.inventory.domain.Item;
import javastart.inventory.domain.StockOut;
import javastart.inventory.dto.StockOutForm;
import javastart.inventory.repository.StockOutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StockOutService {

    private final StockOutRepository stockOutRepository;
    private final ItemService itemService;
    private final InventoryService inventoryService;

    public List<StockOut> saveAll(StockOutForm form) {
        if (form.getItems() == null || form.getItems().isEmpty()) {
            throw new IllegalArgumentException("출고 품목을 입력하세요.");
        }

        return form.getItems().stream()
                .filter(itemForm -> itemForm.getItemId() != null)
                .map(itemForm -> saveOne(form, itemForm))
                .toList();
    }

    public StockOut save(StockOutForm form) {
        if (form.getItems() == null || form.getItems().isEmpty()) {
            throw new IllegalArgumentException("출고 품목을 입력하세요.");
        }

        return saveOne(form, form.getItems().get(0));
    }

    private StockOut saveOne(StockOutForm form, StockOutForm.StockOutItemForm itemForm) {
        Item item = itemService.findById(itemForm.getItemId());

        inventoryService.decrease(item, itemForm.getQuantity());

        StockOut stockOut = new StockOut();
        stockOut.setStockOutDate(form.getStockOutDate());
        stockOut.setItem(item);
        stockOut.setQuantity(itemForm.getQuantity());
        stockOut.setUnitPrice(itemForm.getUnitPrice());
        stockOut.setDestination(form.getDestination());
        stockOut.setMemo(form.getMemo());

        return stockOutRepository.save(stockOut);
    }

    public StockOut update(Long id, StockOutForm form) {
        StockOut stockOut = findById(id);

        if (form.getItems() == null || form.getItems().isEmpty()) {
            throw new IllegalArgumentException("출고 품목을 입력하세요.");
        }

        StockOutForm.StockOutItemForm itemForm = form.getItems().get(0);

        Item oldItem = stockOut.getItem();
        int oldQuantity = stockOut.getQuantity();

        Item newItem = itemService.findById(itemForm.getItemId());
        int newQuantity = itemForm.getQuantity();

        inventoryService.adjustStockOut(oldItem, oldQuantity, newItem, newQuantity);

        stockOut.setStockOutDate(form.getStockOutDate());
        stockOut.setItem(newItem);
        stockOut.setQuantity(newQuantity);
        stockOut.setUnitPrice(itemForm.getUnitPrice());
        stockOut.setDestination(form.getDestination());
        stockOut.setMemo(form.getMemo());

        return stockOut;
    }

    public void delete(Long id) {
        StockOut stockOut = findById(id);

        inventoryService.increase(stockOut.getItem(), stockOut.getQuantity());

        stockOutRepository.delete(stockOut);
    }

    @Transactional(readOnly = true)
    public StockOut findById(Long id) {
        return stockOutRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("출고 자료를 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public List<StockOut> findAll() {
        return stockOutRepository.findAllByOrderByStockOutDateDescIdDesc();
    }

    @Transactional(readOnly = true)
    public List<StockOut> search(
            LocalDate startDate,
            LocalDate endDate,
            String itemName,
            String destination
    ) {
        return stockOutRepository.search(startDate, endDate, itemName, destination);
    }
}