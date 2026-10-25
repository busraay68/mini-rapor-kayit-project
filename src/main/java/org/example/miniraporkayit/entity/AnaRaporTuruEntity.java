package org.example.miniraporkayit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name ="ana_rapor_turu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class AnaRaporTuruEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String kod;

    private String ad;

}
