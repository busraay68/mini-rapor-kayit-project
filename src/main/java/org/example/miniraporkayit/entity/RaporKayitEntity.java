package org.example.miniraporkayit.entity;

import org.example.miniraporkayit.enumeration.DurumEnum;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name ="rapor_kayit")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RaporKayitEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ana_rapor_turu_id", nullable = false)
    private AnaRaporTuruEntity anaRaporTuruId;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name ="rapor_turu_id", nullable = false)
    private RaporTuruEntity raporTuruId;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name ="kullanici_id", nullable = false)
    private KullaniciEntity kullaniciId;

    @ManyToOne (fetch = FetchType.LAZY)
    @JoinColumn(name ="vergi_kodu_id", nullable = false)
    private VergiKoduEntity vergiKoduId;

    private String raporKayitNo;

    @Column(columnDefinition = "CHAR(10)")
    private String vergiKimlikNo;

    @Column(columnDefinition = "CHAR(11)")
    private String tcKimlikNo;

    private String unvan;

    private String raporNumarasi;

    private String tahakkukFisNo;

    private String aciklama;

    private LocalDate duzenlemeTarihi;

    private LocalDate raporTarihi;

    @Enumerated(EnumType.STRING)
    private DurumEnum durum;

    @OneToOne(mappedBy = "raporKayitId", cascade = CascadeType.ALL)
    private CevapKayitEntity cevapKayit;

}
