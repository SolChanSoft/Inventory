package javastart.inventory.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class StockInForm { //입고 등록 폼 데이터 받을 객체

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate stockInDate;

    @NotNull
    private Long usageTypeId;

    private Long supplierId;

    private String memo;

    @Valid
    private List<StockInItemForm> items = new ArrayList<>();

    @Getter
    @Setter
    public static class StockInItemForm {

        @NotBlank
        private String itemName;

        private String specification;

        @NotNull
        private BigDecimal unitPrice;

        @NotNull
        private Integer quantity;
    }
}