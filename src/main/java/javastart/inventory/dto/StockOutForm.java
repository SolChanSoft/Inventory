package javastart.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class StockOutForm {

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate stockOutDate;

    @NotNull
    private Long itemId;

    @NotNull
    private Integer quantity;

    private String destination;

    private String memo;
}
