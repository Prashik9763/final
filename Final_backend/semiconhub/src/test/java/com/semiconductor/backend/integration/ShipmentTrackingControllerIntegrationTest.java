package com.semiconductor.backend.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import com.semiconductor.backend.config.BaseIntegrationTest;
import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.Shipment;
import com.semiconductor.backend.entity.ShipmentTracking;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.ShipmentTrackingRepository;

import org.springframework.beans.factory.annotation.Autowired;

@Transactional
class ShipmentTrackingControllerIntegrationTest
        extends BaseIntegrationTest {

    @Autowired
    private ShipmentTrackingRepository
            shipmentTrackingRepository;

    private Shipment shipment;

    private UUID trackingId;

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

        ShipmentTracking tracking =
                new ShipmentTracking();

        tracking.setShipment(
                shipment);

        tracking.setLocation(
                "Ahmedabad");

        tracking.setTrackingStatus(
                "IN_TRANSIT");

        tracking =
                shipmentTrackingRepository.save(
                        tracking);

        trackingId =
                tracking.getTrackingId();
    }

    @Test
    void createShipmentTrackingShouldExecute()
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

        Shipment newShipment =
                testDataFactory.createShipment(
                        rfq);

        String requestBody = """
        {
          "shipmentId":"%s",
          "location":"Mumbai",
          "trackingStatus":"IN_TRANSIT"
        }
        """.formatted(
                newShipment.getShipmentId());

        mockMvc.perform(
                post("/api/v1/shipment-tracking")
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getShipmentTrackingByIdShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/shipment-tracking/"
                        + trackingId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getAllShipmentTrackingsShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/shipment-tracking"))
                .andExpect(
                        status().isOk());
    }

    @Test
    void updateShipmentTrackingShouldExecute()
            throws Exception {

        String requestBody = """
        {
          "location":"Delhi",
          "trackingStatus":"ARRIVED"
        }
        """;

        mockMvc.perform(
                put("/api/v1/shipment-tracking/"
                        + trackingId)
                        .contentType(
                                MediaType.APPLICATION_JSON)
                        .content(
                                requestBody))
                .andExpect(
                        status().isOk());
    }

    @Test
    void deleteShipmentTrackingShouldExecute()
            throws Exception {

        mockMvc.perform(
                delete("/api/v1/shipment-tracking/"
                        + trackingId))
                .andExpect(
                        status().isOk());
    }

    @Test
    void getTrackingByShipmentShouldExecute()
            throws Exception {

        mockMvc.perform(
                get("/api/v1/shipment-tracking/shipment/"
                        + shipment.getShipmentId()))
                .andExpect(
                        status().isOk());
    }

    @Test
    void markDeliveredShouldExecute()
            throws Exception {

        mockMvc.perform(
                put("/api/v1/shipment-tracking/"
                        + trackingId
                        + "/delivered"))
                .andExpect(
                        status().isOk());
    }
}