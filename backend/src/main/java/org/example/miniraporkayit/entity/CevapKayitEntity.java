package org.example.miniraporkayit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name ="cevap_kayit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class CevapKayitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name ="rapor_kayit_id", nullable = false)
    private RaporKayitEntity raporKayitId;

    private String cevapNumarasi;

    private LocalDate cevapTarihi;

    private String Sonuc;
}
