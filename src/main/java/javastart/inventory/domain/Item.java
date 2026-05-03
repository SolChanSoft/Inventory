package javastart.inventory.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "item",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_item_name_specification",
                        columnNames = {"name", "specification"}
                )
        }
)
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 품명
     */
    @Column(nullable = false, length = 150)
    private String name;

    /**
     * 규격
     */
    @Column(length = 150)
    private String specification;

    @Column(nullable = false)
    private boolean active = true;
}
