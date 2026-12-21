package com.findoc.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Data
public class FastApiResponseDto {

    private String filename;

    @JsonProperty("page_count")
    private Integer pageCount;

    private ParsedInvoice parsed;

    private Map<String, Object> fields;

    @Data
    public static class ParsedInvoice {

        @JsonProperty("invoice_number")
        private String invoiceNumber;

        @JsonProperty("total")
        private Double total;

        @JsonProperty("invoice_date")
        private String invoiceDate;

        @JsonProperty("due_date")
        private String dueDate;

        @JsonProperty("seller_name")
        private String sellerName;

        @JsonProperty("seller_address")
        private String sellerAddress;

        @JsonProperty("customer_name")
        private String customerName;

        @JsonProperty("sub_total")
        private Double subTotal;

        @JsonProperty("tax")
        private Double tax;
    }


}
