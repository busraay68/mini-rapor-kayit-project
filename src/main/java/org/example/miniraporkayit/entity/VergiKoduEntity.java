package org.example.miniraporkayit.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name ="vergi_kodu")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class VergiKoduEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String kod;

    private String ad;

}
