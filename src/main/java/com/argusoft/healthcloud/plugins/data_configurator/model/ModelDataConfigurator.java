package com.argusoft.healthcloud.plugins.data_configurator.model;

import com.argusoft.healthcloud.plugins.helper.dto.Field;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.argusoft.healthcloud.plugins.helper.util.Utils.toSnakeCase;

public class ModelDataConfigurator {
    public static Map<String, Object> createDataModel(String packageName, String entityName) {
        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("packageName", packageName);
        dataModel.put("className", entityName);
        dataModel.put("tableName", "hc_" + toSnakeCase(entityName));

        List<String> imports = Arrays.asList(
                "com.argusoft.healthcloud.billing.adjustment.util.AdjustmentType",
                "com.argusoft.healthcloud.billing.invoice.model.Invoice",
                "com.argusoft.healthcloud.common.util.EntityAuditInfo",
                "jakarta.persistence.*",
                "lombok.Getter",
                "lombok.Setter",
                "java.math.BigDecimal",
                "java.time.LocalDate",
                "java.util.UUID"
        );
        dataModel.put("imports", imports);

        List<Field> fields = Arrays.asList(
                new Field("Invoice", "invoice", "@ManyToOne\n    @JoinColumn(name = \"invoice_id\", referencedColumnName = \"uuid\", insertable = false, updatable = false)"),
                new Field("UUID", "invoiceId", "@Column(name = \"invoice_id\", nullable = false)"),
                new Field("LocalDate", "date", "@Column(nullable = false)"),
                new Field("AdjustmentType", "type", "@Enumerated(EnumType.STRING)\n    @Column(length = 50)"),
                new Field("BigDecimal", "amount", "@Column(precision = 10, scale = 2, nullable = false)"),
                new Field("BigDecimal", "proposedAmount", "@Column(name = \"proposed_amt\", precision = 10, scale = 2)"),
                new Field("String", "reason", "@Column"),
                new Field("Boolean", "isActive", "@Column(name = \"is_active\")")
        );
        dataModel.put("fields", fields);

        return dataModel;
    }
}
