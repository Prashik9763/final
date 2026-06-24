package com.semiconductor.backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.semiconductor.backend.entity.Company;
import com.semiconductor.backend.entity.Department;
import com.semiconductor.backend.entity.Permission;
import com.semiconductor.backend.entity.Role;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.enums.CompanyStatus;
import com.semiconductor.backend.enums.CompanyType;
import com.semiconductor.backend.enums.Status;
import com.semiconductor.backend.enums.UserStatus;
import com.semiconductor.backend.repository.ChipRepository;
import com.semiconductor.backend.repository.CompanyRepository;
import com.semiconductor.backend.repository.DepartmentRepository;
import com.semiconductor.backend.repository.PermissionRepository;
import com.semiconductor.backend.repository.RoleRepository;
import com.semiconductor.backend.repository.UserRepository;


import com.semiconductor.backend.entity.ProductionBatch;
import com.semiconductor.backend.repository.ProductionBatchRepository;


import com.semiconductor.backend.entity.Requirement;
import com.semiconductor.backend.entity.Rfq;
import com.semiconductor.backend.entity.Shipment;

import com.semiconductor.backend.repository.RequirementRepository;
import com.semiconductor.backend.repository.RfqRepository;
import com.semiconductor.backend.repository.ShipmentRepository;

import com.semiconductor.backend.enums.RequirementStatus;
import com.semiconductor.backend.enums.RfqStatus;

import java.math.BigDecimal;

import com.semiconductor.backend.entity.Chip;
import com.semiconductor.backend.enums.ChipType;






@Component
public class TestDataFactory {

	  @Autowired
	   private PermissionRepository permissionRepository;
	  
	  @Autowired
	    private ChipRepository chipRepository;
	  
	  @Autowired
	  private ProductionBatchRepository
	          productionBatchRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private RequirementRepository requirementRepository;

    @Autowired
    private RfqRepository rfqRepository;

    @Autowired
    private ShipmentRepository shipmentRepository;

    public Company createCompany() {

        Company company = new Company();

        company.setCompanyName(
                "Test Company " + System.nanoTime());

        company.setCompanyType(
                CompanyType.MANUFACTURER);

        company.setIndustry(
                "Semiconductor");

        company.setGstNumber(
                "GST" + System.nanoTime());

        company.setEmail(
                "company" + System.nanoTime()
                        + "@test.com");

        company.setContactNumber(
                "9876543210");

        company.setAddress(
                "Ahmedabad");

        company.setCountry(
                "India");

        company.setStatus(
                CompanyStatus.ACTIVE);

        return companyRepository.save(company);
    }

    public Role createRole() {

        Role role = new Role();

        role.setRoleName(
                "TEST_ROLE_" + System.nanoTime());

        role.setRoleDescription(
                "Integration Test Role");

        role.setStatus(
                Status.ACTIVE);

        return roleRepository.save(role);
    }

    public Department createDepartment(
            Company company) {

        Department department =
                new Department();

        department.setDepartmentName(
                "Engineering_" + System.nanoTime());

        department.setDescription(
                "Integration Test Department");

        department.setCompany(company);

        department.setStatus(
                Status.ACTIVE);

        return departmentRepository.save(
                department);
    }

    public User createUser(
            Company company,
            Role role,
            Department department) {

        User user = new User();

        user.setCompany(company);

        user.setRole(role);

        user.setDepartment(
                department);

        user.setFullName(
                "Integration User");

        user.setEmail(
                "user" + System.nanoTime()
                        + "@test.com");

        user.setPasswordHash(
                passwordEncoder.encode(
                        "Password@123"));

        user.setPhoneNumber(
                "9999999999");

        user.setStatus(
                UserStatus.ACTIVE);

        return userRepository.save(user);
    }
    
    public Permission createPermission() {

        Permission permission =
                new Permission();

        permission.setPermissionName(
                "PERMISSION_" + System.nanoTime());

        permission.setModuleName(
                "USER");

        permission.setStatus(
                Status.ACTIVE);

        return permissionRepository.save(
                permission);
    }
    
    
    public Requirement createRequirement(
            Company company,
            User user) {

        Requirement requirement =
                new Requirement();

        requirement.setBuyerCompany(company);
        requirement.setCreatedBy(user);
        requirement.setTitle("Test Requirement");
        requirement.setRequirementType("PROCUREMENT");
        requirement.setChipCategory("MCU");
        requirement.setQuantity(100);
        requirement.setBudget(
                new java.math.BigDecimal("10000"));
        requirement.setExpectedTimeline("30 Days");
        requirement.setTechnicalSpecifications("STM32");
        requirement.setStatus(
                RequirementStatus.SUBMITTED);

        return requirementRepository.save(
                requirement);
    }

    public Rfq createRfq(
            Requirement requirement,
            Company buyer,
            Company supplier) {

        Rfq rfq =
                new Rfq();

        rfq.setRequirement(requirement);
        rfq.setBuyerCompany(buyer);
        rfq.setSupplierCompany(supplier);
        rfq.setRfqType("STANDARD");
        rfq.setPriority("HIGH");
        rfq.setStatus(
                RfqStatus.PENDING);

        return rfqRepository.save(rfq);
    }

    public Shipment createShipment(
            Rfq rfq) {

        Shipment shipment =
                new Shipment();

        shipment.setRfq(rfq);
        shipment.setTrackingNumber(
                "TRK-" + System.nanoTime());
        shipment.setLogisticsPartner("DHL");
        shipment.setShipmentStatus(
                "IN_TRANSIT");

        shipment.setShippedAt(
                java.time.LocalDateTime.now());

        return shipmentRepository.save(
                shipment);
    }

    public Chip createChip(
            Company manufacturerCompany) {

        Chip chip = new Chip();

        chip.setManufacturerCompany(
                manufacturerCompany);

        chip.setChipName(
                "Chip_" + System.nanoTime());

        chip.setChipType(
                ChipType.MICROCONTROLLER);

        chip.setTechnologyNode(
                "7nm");

        chip.setVoltage(
                "5V");

        chip.setPackageType(
                "BGA");

        chip.setStockQuantity(
                1000);

        chip.setMoq(
                10);

        chip.setLeadTime(
                "2 Weeks");

        chip.setPrice(
                new BigDecimal("100"));

        chip.setStatus(
                Status.ACTIVE);

        return chipRepository.save(chip);
    }
    
    public ProductionBatch createProductionBatch(
            Chip chip,
            Company company,
            User user) {

        ProductionBatch batch =
                new ProductionBatch();

        batch.setChip(chip);

        batch.setManufacturerCompany(
                company);

        batch.setCreatedBy(
                user);

        batch.setBatchCode(
                "BATCH-" + System.nanoTime());

        batch.setQuantity(
                1000);

        batch.setProgressPercentage(
                50);

        batch.setStatus(
                Status.ACTIVE);

        return productionBatchRepository.save(
                batch);
    }





    
    
}






