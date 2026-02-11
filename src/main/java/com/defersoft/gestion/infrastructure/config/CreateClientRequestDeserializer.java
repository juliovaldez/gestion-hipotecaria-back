package com.defersoft.gestion.infrastructure.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.defersoft.gestion.application.dto.client.ClientRequest;
import com.defersoft.gestion.application.dto.client.CreateClientRequest;
import com.defersoft.gestion.domain.model.EmploymentType;
import com.defersoft.gestion.domain.model.MaritalStatus;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Deserializador que garantiza el mapeo correcto de clientData desde JSON.
 * Soporta tanto estructura anidada (clientData) como plana.
 */
public class CreateClientRequestDeserializer extends JsonDeserializer<CreateClientRequest> {

    @Override
    public CreateClientRequest deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode root = p.getCodec().readTree(p);

        String email = textOrFirst(root, "email");
        String password = textOrFirst(root, "password");
        Long brokerId = null;
        if (root.has("brokerId") && !root.get("brokerId").isNull()) brokerId = root.get("brokerId").asLong();
        else if (root.has("broker_id") && !root.get("broker_id").isNull()) brokerId = root.get("broker_id").asLong();

        // Intentar obtener clientData: primero anidado (clientData o client_data), luego planos
        JsonNode clientDataNode = root.has("clientData") ? root.get("clientData") :
                (root.has("client_data") ? root.get("client_data") : null);
        ClientRequest clientData;

        if (clientDataNode != null && !clientDataNode.isNull() && hasAny(clientDataNode, "firstName", "first_name")) {
            clientData = parseClientRequest(clientDataNode);
        } else {
            clientData = parseClientRequest(root);
        }

        CreateClientRequest result = new CreateClientRequest();
        result.setEmail(email);
        result.setPassword(password);
        result.setBrokerId(brokerId);
        result.setClientData(clientData);
        return result;
    }

    private boolean hasAny(JsonNode node, String... fields) {
        for (String f : fields) {
            if (node.has(f) && !node.get(f).isNull()) return true;
        }
        return false;
    }

    private String textOrFirst(JsonNode node, String... fields) {
        for (String f : fields) {
            if (node.has(f) && !node.get(f).isNull()) return node.get(f).asText();
        }
        return null;
    }

    private ClientRequest parseClientRequest(JsonNode node) {
        String firstName = textOrFirst(node, "firstName", "first_name");
        String lastName = textOrFirst(node, "lastName", "last_name");
        String secondLastName = textOrFirst(node, "secondLastName", "second_last_name");
        LocalDate dateOfBirth = parseDate(node, "dateOfBirth", "date_of_birth");
        String curp = textOrFirst(node, "curp");
        String rfc = textOrFirst(node, "rfc");
        String phone = textOrFirst(node, "phone");
        String mobilePhone = textOrFirst(node, "mobilePhone", "mobile_phone");
        MaritalStatus maritalStatus = parseEnum(node, "maritalStatus", "marital_status", MaritalStatus.class);
        String currentAddress = textOrFirst(node, "currentAddress", "current_address");
        String currentCity = textOrFirst(node, "currentCity", "current_city");
        String currentState = textOrFirst(node, "currentState", "current_state");
        String currentPostalCode = textOrFirst(node, "currentPostalCode", "current_postal_code");
        Integer yearsAtCurrentAddress = intOrNull(node, "yearsAtCurrentAddress", "years_at_current_address");
        EmploymentType employmentType = parseEnum(node, "employmentType", "employment_type", EmploymentType.class);
        String employerName = textOrFirst(node, "employerName", "employer_name");
        String jobTitle = textOrFirst(node, "jobTitle", "job_title");
        Integer yearsEmployed = intOrNull(node, "yearsEmployed", "years_employed");
        BigDecimal monthlyIncome = decimalOrNull(node, "monthlyIncome", "monthly_income");
        BigDecimal additionalIncome = decimalOrNull(node, "additionalIncome", "additional_income");

        return ClientRequest.builder()
                .firstName(firstName)
                .lastName(lastName)
                .secondLastName(secondLastName)
                .dateOfBirth(dateOfBirth)
                .curp(curp)
                .rfc(rfc)
                .phone(phone)
                .mobilePhone(mobilePhone)
                .maritalStatus(maritalStatus)
                .currentAddress(currentAddress)
                .currentCity(currentCity)
                .currentState(currentState)
                .currentPostalCode(currentPostalCode)
                .yearsAtCurrentAddress(yearsAtCurrentAddress)
                .employmentType(employmentType)
                .employerName(employerName)
                .jobTitle(jobTitle)
                .yearsEmployed(yearsEmployed)
                .monthlyIncome(monthlyIncome)
                .additionalIncome(additionalIncome)
                .hasExistingMortgage(boolOrNull(node, "hasExistingMortgage", "has_existing_mortgage"))
                .existingMortgageBalance(decimalOrNull(node, "existingMortgageBalance", "existing_mortgage_balance"))
                .hasCarLoan(boolOrNull(node, "hasCarLoan", "has_car_loan"))
                .carLoanBalance(decimalOrNull(node, "carLoanBalance", "car_loan_balance"))
                .hasCreditCards(boolOrNull(node, "hasCreditCards", "has_credit_cards"))
                .creditCardDebt(decimalOrNull(node, "creditCardDebt", "credit_card_debt"))
                .otherDebts(decimalOrNull(node, "otherDebts", "other_debts"))
                .desiredPropertyValue(decimalOrNull(node, "desiredPropertyValue", "desired_property_value"))
                .desiredLoanAmount(decimalOrNull(node, "desiredLoanAmount", "desired_loan_amount"))
                .downPaymentAmount(decimalOrNull(node, "downPaymentAmount", "down_payment_amount"))
                .desiredLoanTermYears(intOrNull(node, "desiredLoanTermYears", "desired_loan_term_years"))
                .propertyType(textOrFirst(node, "propertyType", "property_type"))
                .propertyUse(textOrFirst(node, "propertyUse", "property_use"))
                .notes(textOrFirst(node, "notes"))
                .build();
    }

    private LocalDate parseDate(JsonNode node, String... fields) {
        String s = textOrFirst(node, fields);
        if (s == null) return null;
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    private Integer intOrNull(JsonNode node, String... fields) {
        for (String f : fields) {
            if (node.has(f) && !node.get(f).isNull()) return node.get(f).asInt();
        }
        return null;
    }

    private Boolean boolOrNull(JsonNode node, String... fields) {
        for (String f : fields) {
            if (node.has(f) && !node.get(f).isNull()) return node.get(f).asBoolean();
        }
        return null;
    }

    private BigDecimal decimalOrNull(JsonNode node, String... fields) {
        for (String f : fields) {
            if (!node.has(f) || node.get(f).isNull()) continue;
            JsonNode n = node.get(f);
            if (n.isNumber()) return n.decimalValue();
            try {
                return new BigDecimal(n.asText());
            } catch (Exception ignored) {}
        }
        return null;
    }

    private <E extends Enum<E>> E parseEnum(JsonNode node, String field1, String field2, Class<E> enumClass) {
        String s = textOrFirst(node, field1, field2);
        if (s == null) return null;
        try {
            return Enum.valueOf(enumClass, s);
        } catch (Exception e) {
            return null;
        }
    }
}
