package com.semiconductor.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.Shipment;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.ShipmentRepository;

@Transactional
class ShipmentControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ShipmentRepository shipmentRepository;

    private Shipment shipment;

    private UUID shipmentId;

    @BeforeEach
    void setup() {

        Company buyer =
                testDataFactory.createCompany();

        Company supplier =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        buyer);

        User user =
                testDataFactory.createUser(
                        buyer,
                        role,
                        department);

        Requirement requirement =
                testDataFactory.createRequirement(
                        buyer,
                        user);

        Rfq rfq =
                testDataFactory.createRfq(
                        requirement,
                        buyer,
                        supplier);

        shipment =
                testDataFactory.createShipment(
                        rfq);

        shipmentId =
                shipment.getShipmentId();
    }

    @Test
    void createShipmentShouldExecute()
            throws Exception {

        Company buyer =
                testDataFactory.createCompany();

        Company supplier =
                testDataFactory.createCompany();

        Role role =
                testDataFactory.createRole();

        Department department =
                testDataFactory.createDepartment(
                        buyer);

        User user =
                testDataFactory.createUser(
                        buyer,
                        role,
                        department);

        Requirement requirement =
                testDataFactory.createRequirement(
                        buyer,
                        user);

        Rfq rfq =
                testDataFactory.createRfq(
                        requirement,
                        buyer,
                        supplier);

        String requestBody = """
        {
          "rfqId":"%s",
          "trackingNumber":"TRK123456",
          "logisticsPartner":"DHL",
          "shipmentStatus":"CREATED"
        }
        """.formatted(
                rfq.getRfqId());

        mockMvc.perform(
                post("/api/v1/shipments")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getShipmentByIdShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/shipments/"
                        + shipmentId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAllShipmentsShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/shipments"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateShipmentShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "logisticsPartner":"BlueDart",
          "shipmentStatus":"IN_TRANSIT"
        }
        """;

        mockMvc.perform(
                put("/api/v1/shipments/"
                        + shipmentId)
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteShipmentShouldExecute()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/shipments/"
                        + shipmentId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getShipmentsPagedShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/shipments/paged")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "shipmentId")
                        .param("direction", "asc"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getShipmentByTrackingNumberShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/shipments/tracking/"
                        + shipment.getTrackingNumber()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void dispatchShipmentShouldExecute()
            throws Exception {

        shipment.setShipmentStatus("PENDING");
        shipmentRepository.save(shipment);

        mockMvc.perform(
                put("/api/v1/shipments/"
                        + shipmentId
                        + "/dispatch"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deliverShipmentShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/shipments/"
                        + shipmentId
                        + "/deliver"))
                .andExpect(
                        status().isOk());
    }
}