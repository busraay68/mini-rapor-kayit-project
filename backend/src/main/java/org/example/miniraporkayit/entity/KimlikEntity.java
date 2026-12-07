package org.example.miniraporkayit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name ="kimlik")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class KimlikEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    String vergiKimlikNo;
    String tcKimlikNo;
    String unvan;

}
