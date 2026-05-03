package javastart.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class StockHistoryRow {

    private LocalDate date;

    /**
     * 입고 또는 출고
     */
    private String type;

    private String itemName;

    private String specification;

    /**
     * 입고는 양수, 출고는 음수
     */
    private Integer quantity;

    /**
     * 입고일 때는 구입처, 출고일 때는 사용처
     */
    private String partnerName;

    private String memo;
}