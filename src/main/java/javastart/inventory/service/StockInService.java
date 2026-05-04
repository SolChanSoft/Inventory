package javastart.inventory.service;

import javastart.inventory.domain.StockIn;
import javastart.inventory.domain.Supplier;
import javastart.inventory.domain.UsageType;
import javastart.inventory.domain.Item;
import javastart.inventory.dto.StockInForm;
import javastart.inventory.repository.StockInRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StockInService {

    private final StockInRepository stockInRepository;
    private final UsageTypeService usageTypeService;
    private final SupplierService supplierService;
    private final ItemService itemService;
    private final InventoryService inventoryService;

    public List<StockIn> saveAll(StockInForm form) {
        if (form.getItems() == null || form.getItems().isEmpty()) {
            throw new IllegalArgumentException("입고 품목을 입력하세요.");
        }

        return form.getItems().stream()
                .filter(itemForm -> itemForm.getItemName() != null && !itemForm.getItemName().isBlank())
                .map(itemForm -> saveOne(form, itemForm))
                .toList();
    }

    private StockIn saveOne(StockInForm form, StockInForm.StockInItemForm itemForm) {
        UsageType usageType = usageTypeService.findById(form.getUsageTypeId());
        Item item = itemService.findOrCreate(itemForm.getItemName(), itemForm.getSpecification());

        Supplier supplier = null;
        if (form.getSupplierId() != null) {
            supplier = supplierService.findById(form.getSupplierId());
        }

        StockIn stockIn = new StockIn();
        stockIn.setStockInDate(form.getStockInDate());
        stockIn.setUsageType(usageType);
        stockIn.setItem(item);
        stockIn.setItemName(item.getName());
        stockIn.setSpecification(item.getSpecification());
        stockIn.setUnitPrice(itemForm.getUnitPrice());
        stockIn.setQuantity(itemForm.getQuantity());
        stockIn.setSupplier(supplier);
        stockIn.setMemo(form.getMemo());

        StockIn savedStockIn = stockInRepository.save(stockIn);

        inventoryService.increase(item, itemForm.getQuantity());

        return savedStockIn;
    }

    public StockIn update(Long id, StockInForm form) {
        StockIn stockIn = findById(id);

        if (form.getItems() == null || form.getItems().isEmpty()) {
            throw new IllegalArgumentException("입고 품목을 입력하세요.");
        }

        StockInForm.StockInItemForm itemForm = form.getItems().get(0);

        Item oldItem = stockIn.getItem();
        int oldQuantity = stockIn.getQuantity();

        UsageType usageType = usageTypeService.findById(form.getUsageTypeId());
        Item newItem = itemService.findOrCreate(itemForm.getItemName(), itemForm.getSpecification());

        Supplier supplier = null;
        if (form.getSupplierId() != null) {
            supplier = supplierService.findById(form.getSupplierId());
        }

        inventoryService.adjust(oldItem, oldQuantity, newItem, itemForm.getQuantity());

        if (form.getStockInDate() != null) {
            stockIn.setStockInDate(form.getStockInDate());
        }

        stockIn.setUsageType(usageType);
        stockIn.setItem(newItem);
        stockIn.setItemName(newItem.getName());
        stockIn.setSpecification(newItem.getSpecification());
        stockIn.setUnitPrice(itemForm.getUnitPrice());
        stockIn.setQuantity(itemForm.getQuantity());
        stockIn.setSupplier(supplier);
        stockIn.setMemo(form.getMemo());

        return stockIn;
    }

    public void delete(Long id) {
        StockIn stockIn = findById(id);

        inventoryService.decrease(stockIn.getItem(), stockIn.getQuantity());

        stockInRepository.delete(stockIn);
    }

    @Transactional(readOnly = true)
    public StockIn findById(Long id) {
        return stockInRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("입고 자료를 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public List<StockIn> findAll() {
        return stockInRepository.findAllByOrderByStockInDateDescIdDesc();
    }

    @Transactional(readOnly = true)
    public List<StockIn> search(
            LocalDate startDate,
            LocalDate endDate,
            Long usageTypeId,
            String itemName,
            String supplierName
    ) {
        return stockInRepository.search(
                startDate,
                endDate,
                usageTypeId,
                itemName,
                supplierName
        );
    }
}