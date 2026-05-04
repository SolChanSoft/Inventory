package javastart.inventory.dto;

import jakarta.validation.Valid;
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
public class StockOutForm {

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate stockOutDate;

    private String destination;

    private String memo;

    @Valid
    private List<StockOutItemForm> items = new ArrayList<>();

    @Getter
    @Setter
    public static class StockOutItemForm {

        @NotNull
        private Long itemId;

        @NotNull
        private Integer quantity;

        @NotNull
        private BigDecimal unitPrice;
    }
}
