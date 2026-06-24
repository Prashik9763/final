package com.semiconductor.backend.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Contract;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.enums.ContractStatus;
import com.semiconductor.backend.repository.ContractRepository;
import com.semiconductor.backend.repository.RfqRepository;

import org.springframework.security.test.context.support.WithMockUser;

@WithMockUser(roles = "BUYER")
class ContractControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private RfqRepository rfqRepository;

    private Contract createContract() {

        Company buyer =
                testDataFactory.createCompany();

        Company supplier =
                testDataFactory.createCompany();

        /*
         * Create RFQ here exactly the same way
         * you create RFQ in your RFQ integration test
         */
        Rfq rfq = new Rfq();

        rfq.setBuyerCompany(buyer);
        rfq.setSupplierCompany(supplier);

        rfq = rfqRepository.save(rfq);

        Contract contract =
                new Contract();

        contract.setRfq(rfq);
        contract.setBuyerCompany(buyer);
        contract.setSupplierCompany(supplier);
        contract.setContractStatus(
                ContractStatus.DRAFT);
        contract.setStartDate(
                LocalDate.now());
        contract.setEndDate(
                LocalDate.now().plusMonths(6));

        return contractRepository.save(
                contract);
    }

    @Test
    void createContractShouldPersist()
            throws Exception {

        Contract contract =
                createContract();

        String requestBody = """
        {
          "rfqId":"%s",
          "buyerCompanyId":"%s",
          "supplierCompanyId":"%s",
          "contractStatus":"DRAFT",
          "startDate":"2026-01-01",
          "endDate":"2026-12-31"
        }
        """.formatted(
                contract.getRfq().getRfqId(),
                contract.getBuyerCompany().getCompanyId(),
                contract.getSupplierCompany().getCompanyId());

        mockMvc.perform(
                post("/api/v1/contracts")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());

        assertTrue(
                contractRepository.count() > 0);
    }

    @Test
    void createContractShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "rfqId":"%s",
          "buyerCompanyId":"%s",
          "supplierCompanyId":"%s",
          "contractStatus":"DRAFT"
        }
        """.formatted(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID());

        mockMvc.perform(
                post("/api/v1/contracts")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void getAllContractsShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/contracts"))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void getContractByIdShouldReturnData()
            throws Exception {

        Contract contract =
                createContract();

        mockMvc.perform(
                get("/api/v1/contracts/"
                        + contract.getContractId()))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void getContractByIdShouldReturnNotFound()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/contracts/"
                        + UUID.randomUUID()))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void updateContractShouldReturnData()
            throws Exception {

        Contract contract =
                createContract();

        String requestBody = """
        {
          "contractStatus":"ACTIVE"
        }
        """;

        mockMvc.perform(
                put("/api/v1/contracts/"
                        + contract.getContractId())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateContractShouldReturnNotFound()
            throws Exception {

        String requestBody = """
        {
          "contractStatus":"ACTIVE"
        }
        """;

        mockMvc.perform(
                put("/api/v1/contracts/"
                        + UUID.randomUUID())
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andDo(print())
                .andExpect(
                        status().isNotFound());
    }

    @Test
    void deleteContractShouldExecute()
            throws Exception {

        Contract contract =
                createContract();

        mockMvc.perform(
                delete("/api/v1/contracts/"
                        + contract.getContractId()))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void getContractsPagedShouldReturnData()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/contracts/paged")
                        .param("page", "0")
                        .param("size", "10"))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void approveContractShouldReturnData()
            throws Exception {

        Contract contract =
                createContract();

        mockMvc.perform(
                put("/api/v1/contracts/"
                        + contract.getContractId()
                        + "/approve"))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void completeContractShouldReturnData()
            throws Exception {

        Contract contract =
                createContract();

        mockMvc.perform(
                put("/api/v1/contracts/"
                        + contract.getContractId()
                        + "/complete"))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void terminateContractShouldReturnData()
            throws Exception {

        Contract contract =
                createContract();

        mockMvc.perform(
                put("/api/v1/contracts/"
                        + contract.getContractId()
                        + "/terminate"))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }

    @Test
    void getContractsByRfqShouldReturnData()
            throws Exception {

        Contract contract =
                createContract();

        mockMvc.perform(
                get("/api/v1/contracts/rfq/"
                        + contract.getRfq().getRfqId()))
                .andDo(print())
                .andExpect(
                        status().isOk());
    }
}