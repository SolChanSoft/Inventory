package javastart.inventory.service;

import javastart.inventory.domain.StockIn;
import javastart.inventory.domain.StockOut;
import javastart.inventory.dto.StockHistoryRow;
import javastart.inventory.repository.StockInRepository;
import javastart.inventory.repository.StockOutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockHistoryService { // 입고와 출고 데이터를 각각 조회한 뒤 하나의 리스트로 합칩니다.  in: 입고만 조회 , out: 출고만 조회

    private final StockInRepository stockInRepository;
    private final StockOutRepository stockOutRepository;

    public List<StockHistoryRow> search(
            LocalDate startDate,
            LocalDate endDate,
            String itemName,
            String historyType
    ) {
        List<StockHistoryRow> rows = new ArrayList<>();

        boolean includeStockIn = historyType == null
                || historyType.isBlank()
                || "ALL".equalsIgnoreCase(historyType)
                || "IN".equalsIgnoreCase(historyType);

        boolean includeStockOut = historyType == null
                || historyType.isBlank()
                || "ALL".equalsIgnoreCase(historyType)
                || "OUT".equalsIgnoreCase(historyType);

        if (includeStockIn) {
            List<StockIn> stockIns = stockInRepository.searchForHistory(startDate, endDate, itemName);

            for (StockIn stockIn : stockIns) {
                String supplierName = "";

                if (stockIn.getSupplier() != null) {
                    supplierName = stockIn.getSupplier().getCompanyName();
                }

                rows.add(new StockHistoryRow(
                        stockIn.getStockInDate(),
                        "입고",
                        stockIn.getItem().getName(),
                        stockIn.getItem().getSpecification(),
                        stockIn.getQuantity(),
                        supplierName,
                        stockIn.getMemo()
                ));
            }
        }

        if (includeStockOut) {
            List<StockOut> stockOuts = stockOutRepository.searchForHistory(startDate, endDate, itemName);

            for (StockOut stockOut : stockOuts) {
                rows.add(new StockHistoryRow(
                        stockOut.getStockOutDate(),
                        "출고",
                        stockOut.getItem().getName(),
                        stockOut.getItem().getSpecification(),
                        stockOut.getQuantity() == null ? 0 : stockOut.getQuantity() * -1,
                        stockOut.getDestination(),
                        stockOut.getMemo()
                ));
            }
        }

        rows.sort(
                Comparator.comparing(StockHistoryRow::getDate, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(StockHistoryRow::getType)
        );

        return rows;
    }
}