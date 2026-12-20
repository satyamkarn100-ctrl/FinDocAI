package com.findoc.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.DataAmount;
import lombok.Data;

import java.util.Map;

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
