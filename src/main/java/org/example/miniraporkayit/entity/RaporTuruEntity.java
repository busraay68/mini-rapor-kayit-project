package org.example.miniraporkayit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name ="rapor_turu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class RaporTuruEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ana_rapor_turu_id", nullable = false)
    private AnaRaporTuruEntity anaRaporTuruId;

    private String kod;

    private String ad;


}
