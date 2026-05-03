package javastart.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class StockInForm { //입고 등록 폼 데이터 받을 객체

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate stockInDate;

    @NotNull
    private Long usageTypeId;

    @NotBlank
    private String itemName;

    private String specification;

    @NotNull
    private BigDecimal unitPrice;

    @NotNull
    private Integer quantity;

    private Long supplierId;

    private String memo;
}
