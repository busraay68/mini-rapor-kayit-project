package org.example.miniraporkayit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name ="kullanici")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class KullaniciEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(columnDefinition = "CHAR(11)")
    private String tcKimlikNo;

    @Column(length =15)
    private String kullaniciKodu;

    private String sifre;

}
