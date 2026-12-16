package com.findoc.backend.repository;

import com.findoc.backend.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface InvoiceRepository extends  JpaRepository<Invoice,UUID>{
}
