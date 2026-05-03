package javastart.inventory.service;

import javastart.inventory.domain.Inventory;
import javastart.inventory.domain.StockIn;
import javastart.inventory.domain.StockOut;
import javastart.inventory.repository.InventoryRepository;
import javastart.inventory.repository.ItemRepository;
import javastart.inventory.repository.StockInRepository;
import javastart.inventory.repository.StockOutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private static final int LOW_STOCK_QUANTITY = 5;

    private final StockInRepository stockInRepository;
    private final StockOutRepository stockOutRepository;
    private final InventoryRepository inventoryRepository;
    private final ItemRepository itemRepository;

    public long getTodayStockInCount() {
        return stockInRepository.countByStockInDate(LocalDate.now());
    }

    public long getTodayStockOutCount() {
        return stockOutRepository.countByStockOutDate(LocalDate.now());
    }

    public long getTotalItemCount() {
        return itemRepository.count();
    }

    public long getLowStockItemCount() {
        return inventoryRepository.countByQuantityLessThanEqual(LOW_STOCK_QUANTITY);
    }

    public long getTotalInventoryQuantity() {
        Long totalQuantity = inventoryRepository.sumQuantity();
        return totalQuantity == null ? 0 : totalQuantity;
    }

    public List<StockIn> getRecentStockIns() {
        return stockInRepository.findTop5ByOrderByStockInDateDescIdDesc();
    }

    public List<StockOut> getRecentStockOuts() {
        return stockOutRepository.findTop5ByOrderByStockOutDateDescIdDesc();
    }

    public List<Inventory> getLowStockInventories() {
        return inventoryRepository.findTop5ByQuantityLessThanEqualOrderByQuantityAscItemNameAsc(LOW_STOCK_QUANTITY);
    }
}