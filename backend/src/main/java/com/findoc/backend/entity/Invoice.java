package com.findoc.backend.entity;

import jakarta.persistence.*; // for interact with database
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "invoices")
@Getter
@Setter
@NoArgsConstructor

public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String filename;

    private Integer pageCount;
    private String invoiceNumber;
    private String invoiceDate;
    private String dueDate;
    private String sellerName;

    @Column(columnDefinition = "TEXT")
    private  String sellerAddress;

    private String customerName;
    private Double subTotal;
    private Double tax;
    private Double total;

    @Column(columnDefinition = "TEXT")
    private String rawFieldsJson;

    @Column(nullable = false,updatable = false)
    private LocalDateTime CreatedAt;

    @PrePersist
    protected void onCreate(){
        this.CreatedAt = LocalDateTime.now();
    }





}
