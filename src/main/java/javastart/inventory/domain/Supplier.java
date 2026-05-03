package javastart.inventory.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Supplier { //*구입처 테이블*

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String companyName;

    @Column(length = 50)
    private String phone;

    @Column(length = 255)
    private String address;

    @Lob
    private String memo;

    @Column(nullable = false) // 사용 / 미사용여부 결정
    private boolean active = true;
}
