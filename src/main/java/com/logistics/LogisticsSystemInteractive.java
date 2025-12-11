package com.logistics;

import com.logistics.application.service.*;
import com.logistics.domain.model.*;
import com.logistics.domain.repository.*;
import com.logistics.domain.service.*;
import com.logistics.domain.service.BranchDataService.BranchInfo;
import com.logistics.infrastructure.repository.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 交互式快递物流管理系统
 * 支持客户和系统管理员两种角色
 */
public class LogisticsSystemInteractive {
    
    private static ParcelRepository parcelRepository;
    private static TransportTaskRepository transportTaskRepository;
    private static DeliveryTaskRepository deliveryTaskRepository;
    private static BranchRepository branchRepository;
    private static CustomerOrderRepository customerOrderRepository;
    private static UserRepository userRepository;
    
    private static ParcelManagementService parcelManagementService;
    private static ParcelTrackingApplicationService parcelTrackingService;
    private static TransportDispatchingService transportDispatchingService;
    private static DeliveryManagementService deliveryManagementService;
    
    private static RoutePlanningService routePlanningService;
    private static SortingService sortingService;
    private static DispatchingService dispatchingService;
    private static DeliveryTaskAssignmentService deliveryTaskAssignmentService;
    private static RandomRouteGenerator randomRouteGenerator;
    private static RandomExceptionGenerator randomExceptionGenerator;
    private static ExceptionHandlingService exceptionHandlingService;
    private static VehiclePoolService vehiclePoolService;
    private static UnavailableRouteService unavailableRouteService;
    
    private static Scanner scanner;
    
    // 模拟控制系统
    private static enum SimulationState {
        STOPPED,    // 未开始
        RUNNING,    // 运行中
        PAUSED      // 暂停
    }
    
    private static volatile SimulationState simulationState = SimulationState.STOPPED;
    private static Thread simulationThread;
    private static final Object simulationLock = new Object();
    
    // 异常概率（0.0-1.0）
    private static double exceptionProbability = 1.0;
    
    
    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("Logistics Management System");
        System.out.println("========================================\n");
        
        // Initialize system
        initializeSystem();
        
        mainMenu();
    }
    
    private static String formatMenuTitle(String title) {
        // Format menu title to exactly 40 characters to match separator line
        return String.format("%-40s", "=== " + title + " ===");
    }
    
    private static void mainMenu() {
        // Main menu
        while (true) {
            System.out.println("\n" + formatMenuTitle("Main Menu"));
            System.out.println("1. Customer");
            System.out.println("2. Driver");
            System.out.println("3. Delivery Person");
            System.out.println("4. System Administrator");
            System.out.println("5. Simulation");
            System.out.println("0. Exit");
            System.out.print("Please select your role (0-5): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println("========================================");
            
            switch (choice) {
                case "1":
                    customerMenu();
                    break;
                case "2":
                    driverMenu();
                    break;
                case "3":
                    deliveryPersonMenu();
                    break;
                case "4":
                    systemAdminMenu();
                    break;
                case "5":
                    simulationMenu();
                    break;
                case "0":
                    System.out.println("Thank you for using Logistics Management System!");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void initializeSystem() {
        // Initialize repositories
        parcelRepository = new InMemoryParcelRepository();
        transportTaskRepository = new InMemoryTransportTaskRepository();
        deliveryTaskRepository = new InMemoryDeliveryTaskRepository();
        branchRepository = new InMemoryBranchRepository();
        customerOrderRepository = new InMemoryCustomerOrderRepository();
        userRepository = new InMemoryUserRepository();
        
        // Initialize test branches
        initializeBranches();
        
        // Initialize default users
        initializeDefaultUsers();
        
        // Initialize domain services
        unavailableRouteService = new UnavailableRouteService();
        vehiclePoolService = new VehiclePoolService();
        routePlanningService = new RoutePlanningService(branchRepository);
        routePlanningService.setUnavailableRouteService(unavailableRouteService);
        sortingService = new SortingService();
        dispatchingService = new DispatchingService();
        deliveryTaskAssignmentService = new DeliveryTaskAssignmentService();
        ParcelTrackingService parcelTrackingDomainService = new ParcelTrackingService();
        exceptionHandlingService = new ExceptionHandlingService();
        exceptionHandlingService.setCustomerOrderRepository(customerOrderRepository);
        exceptionHandlingService.setUnavailableRouteService(unavailableRouteService);
        exceptionHandlingService.setVehiclePoolService(vehiclePoolService);
        exceptionHandlingService.setRoutePlanningService(routePlanningService);
        
        randomRouteGenerator = new RandomRouteGenerator(branchRepository);
        randomExceptionGenerator = new RandomExceptionGenerator(exceptionHandlingService);
        
        // 初始化车辆池（为每个站点添加一些车辆）
        initializeVehiclePools();
        
        // Initialize application services
        parcelManagementService = new ParcelManagementService(parcelRepository);
        parcelTrackingService = new ParcelTrackingApplicationService(
            parcelManagementService, parcelTrackingDomainService, 
            transportTaskRepository, routePlanningService);
        transportDispatchingService = new TransportDispatchingService(
            dispatchingService, routePlanningService, sortingService,
            parcelRepository, transportTaskRepository);
        deliveryManagementService = new DeliveryManagementService(
            deliveryTaskAssignmentService, deliveryTaskRepository);
    }
    
    // Track default ID ranges for formatting display
    private static String defaultDriverIdStart = null;
    private static String defaultDriverIdEnd = null;
    private static String defaultDeliveryPersonIdStart = null;
    private static String defaultDeliveryPersonIdEnd = null;
    
    private static void initializeDefaultUsers() {
        // Initialize 5 customers (ID: 1001-1005)
        for (int i = 1; i <= 5; i++) {
            String customerId = "100" + i;
            Customer customer = new Customer(customerId, "Customer " + customerId, 
                "138" + String.format("%08d", i), "");
            userRepository.saveCustomer(customer);
        }
        
        // Initialize drivers: one driver for each pair of branches
        // This ensures every two stations have a driver responsible
        List<Branch> branches = branchRepository.findAll();
        int driverCounter = 1;
        int phoneCounter = 1;
        
        // Create drivers for all branch pairs (origin -> destination)
        for (int i = 0; i < branches.size(); i++) {
            for (int j = 0; j < branches.size(); j++) {
                if (i != j) { // Skip same branch pairs
                    String driverId = String.format("2%04d", driverCounter++);
                    Driver driver = new Driver(driverId, "Driver " + driverId, 
                        "139" + String.format("%08d", phoneCounter++), "DL" + driverId);
                    userRepository.saveDriver(driver);
                    
                    // Track first and last default driver IDs
                    if (defaultDriverIdStart == null) {
                        defaultDriverIdStart = driverId;
                    }
                    defaultDriverIdEnd = driverId;
                }
            }
        }
        
        // Initialize delivery persons: two delivery persons for each branch
        int deliveryPersonCounter = 1;
        int deliveryPhoneCounter = 1;
        
        for (Branch branch : branches) {
            // Create 2 delivery persons for each branch
            for (int i = 0; i < 2; i++) {
                String deliveryPersonId = String.format("3%04d", deliveryPersonCounter++);
                DeliveryPerson deliveryPerson = new DeliveryPerson(deliveryPersonId, 
                    "Delivery Person " + deliveryPersonId, 
                    "137" + String.format("%08d", deliveryPhoneCounter++), branch);
                userRepository.saveDeliveryPerson(deliveryPerson);
                
                // Track first and last default delivery person IDs
                if (defaultDeliveryPersonIdStart == null) {
                    defaultDeliveryPersonIdStart = deliveryPersonId;
                }
                defaultDeliveryPersonIdEnd = deliveryPersonId;
            }
        }
        
        // Initialize 1 system administrator (ID: 4001)
        SystemAdministrator admin = new SystemAdministrator("4001", "System Administrator", 
            "40000000000", "admin@logistics.com");
        userRepository.saveSystemAdministrator(admin);
    }
    
    private static void initializeBranches() {
        // Initialize branches from BranchDataService for all provinces
        int branchCounter = 1;
        
        for (String province : BranchDataService.getSupportedProvinces()) {
            List<BranchDataService.BranchInfo> branchInfos = BranchDataService.getBranchesByProvince(province);
            
            for (BranchDataService.BranchInfo branchInfo : branchInfos) {
                // Generate branch ID
                String branchId = generateBranchId(branchInfo.getProvince(), branchCounter++);
                
                // Create address for the branch
                Address branchAddress = new Address(
                    branchInfo.getProvince(),
                    branchInfo.getCity(),
                    branchInfo.getCity(), // Use city as district
                    "Main Street",
                    "No.1",
                    "000000" // Default postal code
                );
                
                // Determine capacity based on branch type
                int capacity = branchInfo.getBranchType() == BranchType.ORIGIN_BRANCH ? 1000 :
                              branchInfo.getBranchType() == BranchType.TRANSFER_STATION ? 800 : 500;
                
                // Create and save branch
                Branch branch = branchInfo.createBranch(branchId, branchAddress, capacity);
                branchRepository.save(branch);
            }
        }
    }
    
    private static String generateBranchId(String province, int counter) {
        // Generate branch ID based on province abbreviation
        String prefix = getProvinceAbbreviation(province);
        return prefix + String.format("%03d", counter);
    }
    
    private static String getProvinceAbbreviation(String province) {
        // Complete abbreviation mapping for all provinces
        Map<String, String> abbreviations = new HashMap<>();
        // Municipalities
        abbreviations.put("Beijing", "BJ");
        abbreviations.put("Shanghai", "SH");
        abbreviations.put("Tianjin", "TJ");
        abbreviations.put("Chongqing", "CQ");
        // Provinces
        abbreviations.put("Guangdong", "GD");
        abbreviations.put("Zhejiang", "ZJ");
        abbreviations.put("Jiangsu", "JS");
        abbreviations.put("Sichuan", "SC");
        abbreviations.put("Hubei", "HB");
        abbreviations.put("Henan", "HA");
        abbreviations.put("Shandong", "SD");
        abbreviations.put("Hunan", "HN");
        abbreviations.put("Fujian", "FJ");
        abbreviations.put("Anhui", "AH");
        abbreviations.put("Hebei", "HE");
        abbreviations.put("Liaoning", "LN");
        abbreviations.put("Shaanxi", "SN");
        abbreviations.put("Jiangxi", "JX");
        abbreviations.put("Shanxi", "SX");
        abbreviations.put("Jilin", "JL");
        abbreviations.put("Heilongjiang", "HL");
        abbreviations.put("Hainan", "HI");
        abbreviations.put("Yunnan", "YN");
        abbreviations.put("Guizhou", "GZ");
        abbreviations.put("Gansu", "GS");
        abbreviations.put("Qinghai", "QH");
        abbreviations.put("Taiwan", "TW");
        // Autonomous Regions
        abbreviations.put("Inner Mongolia", "NM");
        abbreviations.put("Xinjiang", "XJ");
        abbreviations.put("Tibet", "XZ");
        abbreviations.put("Guangxi", "GX");
        abbreviations.put("Ningxia", "NX");
        // Special Administrative Regions
        abbreviations.put("Hong Kong", "HK");
        abbreviations.put("Macau", "MO");
        
        return abbreviations.getOrDefault(province, "XX");
    }
    
    /**
     * 初始化车辆池 - 为每个站点添加一些车辆
     */
    private static void initializeVehiclePools() {
        List<Branch> allBranches = branchRepository.findAll();
        Random random = new Random();
        
        for (Branch branch : allBranches) {
            // 为每个站点添加2-5辆车
            int vehicleCount = 2 + random.nextInt(4); // 2-5辆车
            
            for (int i = 1; i <= vehicleCount; i++) {
                String vehicleId = branch.getBranchId() + "-V" + String.format("%02d", i);
                String licensePlate = generateLicensePlate(branch.getAddress().getProvince());
                String vehicleType = getRandomVehicleType(random);
                double capacity = getRandomCapacity(random, vehicleType);
                double volumeCapacity = capacity * 1000; // 假设密度为1吨/立方米
                
                Vehicle vehicle = new Vehicle(vehicleId, licensePlate, vehicleType, 
                                            capacity, volumeCapacity, branch);
                vehiclePoolService.addVehicleToPool(branch, vehicle);
            }
        }
        
        System.out.println("Vehicle pools initialized for all branches");
    }
    
    private static String generateLicensePlate(String province) {
        String prefix = getProvinceAbbreviation(province);
        Random random = new Random();
        return prefix + String.format("%05d", random.nextInt(100000));
    }
    
    private static String getRandomVehicleType(Random random) {
        String[] types = {"Truck", "Van", "Container Truck"};
        return types[random.nextInt(types.length)];
    }
    
    private static double getRandomCapacity(Random random, String vehicleType) {
        switch (vehicleType) {
            case "Truck":
                return 5.0 + random.nextDouble() * 15.0; // 5-20吨
            case "Van":
                return 1.0 + random.nextDouble() * 4.0; // 1-5吨
            case "Container Truck":
                return 10.0 + random.nextDouble() * 20.0; // 10-30吨
            default:
                return 5.0 + random.nextDouble() * 10.0; // 5-15吨
        }
    }
    
    private static void customerMenu() {
        // Display registered customer IDs
        List<String> customerIds = userRepository.getAllCustomerIds();
        System.out.println("\n=== Customer Login ===");
        System.out.println("Registered Customer IDs: " + String.join(", ", customerIds));
        System.out.print("Please enter your Customer ID (or 'register' to create new account): ");
        String customerId = scanner.nextLine().trim();
        System.out.println("========================================");
        
        // Check if user wants to register
        if (customerId.equalsIgnoreCase("register")) {
            Customer newCustomer = registerCustomer();
            if (newCustomer == null) {
                return; // Registration cancelled or failed
            }
            customerId = newCustomer.getCustomerId();
        }
        
        // Validate customer ID
        Optional<Customer> customerOpt = userRepository.findCustomerById(customerId);
        if (!customerOpt.isPresent()) {
            System.out.println("\n!!! ERROR: Customer ID '" + customerId + "' not found.");
            System.out.print("Would you like to register? (yes/no): ");
            String registerChoice = scanner.nextLine().trim();
            if (registerChoice.equalsIgnoreCase("yes") || registerChoice.equalsIgnoreCase("y")) {
                Customer newCustomer = registerCustomer();
                if (newCustomer == null) {
                    return; // Registration cancelled or failed
                }
                customerId = newCustomer.getCustomerId();
                customerOpt = userRepository.findCustomerById(customerId);
            } else {
                System.out.println("Please enter a valid Customer ID or register a new account.");
                return;
            }
        }
        
        Customer customer = customerOpt.get();
        System.out.println("\nWelcome, " + customer.getName() + " (ID: " + customer.getCustomerId() + ")");
        
        while (true) {
            System.out.println("\n" + formatMenuTitle("Customer Menu"));
            System.out.println("1. Create Parcel Shipment");
            System.out.println("2. Track Parcel");
            System.out.println("0. Back to Main Menu");
            System.out.print("Please select (0-2): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println("========================================");
            
            switch (choice) {
                case "1":
                    createParcelShipment(customerId);
                    break;
                case "2":
                    trackParcelMenu(customerId);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void createParcelShipment(String customerId) {
        System.out.println("\n=== Create Parcel Shipment ===");
        
        // Input sender information with validation
        Address senderAddress;
        SenderInfo sender;
        Branch originBranch;
        
        String senderName;
        String senderPhone;
        String senderProvince;
        
        // Input sender name and phone first
        System.out.print("Sender Name: ");
        senderName = scanner.nextLine().trim();
        System.out.print("Sender Phone: ");
        senderPhone = scanner.nextLine().trim();
        
        // Validate sender province with retry
        while (true) {
            System.out.print("Sender Province: ");
            senderProvince = scanner.nextLine().trim();
            
            // Normalize province name (case-insensitive)
            String normalizedProvince = BranchDataService.getNormalizedProvinceName(senderProvince);
            
            // Validate sender province
            if (!BranchDataService.isProvinceSupported(normalizedProvince)) {
                System.out.println("\n!!! ERROR: Province '" + senderProvince + "' is not supported.");
                System.out.println("Supported provinces: " + String.join(", ", BranchDataService.getSupportedProvinces()));
                System.out.println("Please enter a valid province name.\n");
                continue; // Retry province input
            }
            
            // Use normalized province name
            senderProvince = normalizedProvince;
            break;
        }
            
        System.out.print("Sender City: ");
        String senderCity = scanner.nextLine().trim();
        System.out.print("Sender District: ");
        String senderDistrict = scanner.nextLine().trim();
        System.out.print("Sender Street: ");
        String senderStreet = scanner.nextLine().trim();
        System.out.print("Sender Detail Address: ");
        String senderDetail = scanner.nextLine().trim();
        
        senderAddress = new Address(senderProvince, senderCity, senderDistrict, senderStreet, senderDetail, "");
        sender = new SenderInfo(senderName, senderPhone, senderAddress);
        
        // Get recommended origin branches based on sender province
        List<BranchInfo> recommendedOriginBranches = BranchDataService.getBranchesByProvince(senderProvince)
                .stream()
            .filter(bi -> bi.getBranchType() == BranchType.ORIGIN_BRANCH || 
                         bi.getBranchType() == BranchType.DESTINATION_BRANCH ||
                         bi.getBranchType() == BranchType.TRANSFER_STATION)
            .collect(Collectors.toList());
        
        if (recommendedOriginBranches.isEmpty()) {
            // If no origin branch in province, find all available origin branches
            List<Branch> allOriginBranches = branchRepository.findAll().stream()
                .filter(b -> b.getBranchType() == BranchType.ORIGIN_BRANCH)
                .collect(Collectors.toList());
            
            if (allOriginBranches.isEmpty()) {
                System.out.println("\n!!! ERROR: No origin branches available. Please contact customer service.");
                return;
            }
            
            System.out.println("\nAvailable Origin Branches (no branch in your province):");
            for (int i = 0; i < allOriginBranches.size(); i++) {
                System.out.println((i + 1) + ". " + allOriginBranches.get(i));
            }
            System.out.print("Select origin branch (1-" + allOriginBranches.size() + "): ");
            int originIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
            originBranch = allOriginBranches.get(originIndex);
        } else {
            // Find matching branches in repository
            List<Branch> matchingBranches = new ArrayList<>();
            for (BranchInfo bi : recommendedOriginBranches) {
                branchRepository.findAll().stream()
                    .filter(b -> b.getBranchName().equals(bi.getBranchName()))
                    .findFirst()
                    .ifPresent(matchingBranches::add);
            }
            
            if (matchingBranches.isEmpty()) {
                // Create branches on the fly if not found
                for (BranchInfo bi : recommendedOriginBranches) {
                    String branchId = generateBranchId(bi.getProvince(), 
                        branchRepository.findAll().size() + 1);
                    Address branchAddress = new Address(bi.getProvince(), bi.getCity(), 
                        bi.getCity(), "Main Street", "No.1", "000000");
                    Branch branch = bi.createBranch(branchId, branchAddress, 
                        bi.getBranchType() == BranchType.ORIGIN_BRANCH ? 1000 : 500);
                    branchRepository.save(branch);
                    matchingBranches.add(branch);
                }
            }
            
            System.out.println("\nRecommended Origin Branches (based on your province: " + senderProvince + "):");
            for (int i = 0; i < matchingBranches.size(); i++) {
                System.out.println((i + 1) + ". " + matchingBranches.get(i));
            }
            System.out.print("Select origin branch (1-" + matchingBranches.size() + "): ");
            int originIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
            originBranch = matchingBranches.get(originIndex);
        }
        
        // Input receiver information with validation
        Address receiverAddress;
        ReceiverInfo receiver;
        Branch destinationBranch;
        
        String receiverName;
        String receiverPhone;
        String receiverProvince;
        
        // Input receiver name and phone first
        System.out.print("\nReceiver Name: ");
        receiverName = scanner.nextLine().trim();
        System.out.print("Receiver Phone: ");
        receiverPhone = scanner.nextLine().trim();
        
        // Validate receiver province with retry
        while (true) {
            System.out.print("Receiver Province: ");
            receiverProvince = scanner.nextLine().trim();
            
            // Normalize province name (case-insensitive)
            String normalizedProvince = BranchDataService.getNormalizedProvinceName(receiverProvince);
            
            // Validate receiver province
            if (!BranchDataService.isProvinceSupported(normalizedProvince)) {
                System.out.println("\n!!! ERROR: Province '" + receiverProvince + "' is not supported.");
                System.out.println("Supported provinces: " + String.join(", ", BranchDataService.getSupportedProvinces()));
                System.out.println("Please enter a valid province name.\n");
                continue; // Retry province input
            }
            
            // Use normalized province name
            receiverProvince = normalizedProvince;
            break;
        }
            
        System.out.print("Receiver City: ");
        String receiverCity = scanner.nextLine().trim();
        System.out.print("Receiver District: ");
        String receiverDistrict = scanner.nextLine().trim();
        System.out.print("Receiver Street: ");
        String receiverStreet = scanner.nextLine().trim();
        System.out.print("Receiver Detail Address: ");
        String receiverDetail = scanner.nextLine().trim();
        
        receiverAddress = new Address(receiverProvince, receiverCity, receiverDistrict, receiverStreet, receiverDetail, "");
        receiver = new ReceiverInfo(receiverName, receiverPhone, receiverAddress);
        
        // Get recommended destination branches based on receiver province
        List<BranchInfo> recommendedDestBranches = BranchDataService.getBranchesByProvince(receiverProvince)
                .stream()
            .filter(bi -> bi.getBranchType() == BranchType.DESTINATION_BRANCH || 
                         bi.getBranchType() == BranchType.TRANSFER_STATION)
            .collect(Collectors.toList());
        
        if (recommendedDestBranches.isEmpty()) {
            System.out.println("\n!!! ERROR: No destination branches available for province: " + receiverProvince);
            System.out.println("Please contact customer service.");
            return;
        }
        
        // Find matching branches in repository
        List<Branch> matchingBranches = new ArrayList<>();
        for (BranchInfo bi : recommendedDestBranches) {
            branchRepository.findAll().stream()
                .filter(b -> b.getBranchName().equals(bi.getBranchName()))
                .findFirst()
                .ifPresent(matchingBranches::add);
        }
        
        if (matchingBranches.isEmpty()) {
            // Create branches on the fly if not found
            for (BranchInfo bi : recommendedDestBranches) {
                String branchId = generateBranchId(bi.getProvince(), 
                    branchRepository.findAll().size() + 1);
                Address branchAddress = new Address(bi.getProvince(), bi.getCity(), 
                    bi.getCity(), "Main Street", "No.1", "000000");
                Branch branch = bi.createBranch(branchId, branchAddress, 500);
                branchRepository.save(branch);
                matchingBranches.add(branch);
            }
        }
        
        System.out.println("\nRecommended Destination Branches (based on receiver province: " + receiverProvince + "):");
        for (int i = 0; i < matchingBranches.size(); i++) {
            System.out.println((i + 1) + ". " + matchingBranches.get(i));
        }
        System.out.print("Select destination branch (1-" + matchingBranches.size() + "): ");
        int destIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        destinationBranch = matchingBranches.get(destIndex);
        
        // Input parcel information
        System.out.print("\nParcel Weight (kg): ");
        double weight = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Parcel Length (cm): ");
        double length = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Parcel Width (cm): ");
        double width = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Parcel Height (cm): ");
        double height = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Parcel Description: ");
        String description = scanner.nextLine().trim();
        
        ParcelInfo parcelInfo = new ParcelInfo(weight, length, width, height, description);
        
        // Generate route
        TransportRoute route = randomRouteGenerator.generateRandomRoute(originBranch, destinationBranch);
        
        // Create parcel
        Parcel parcel = null;
        try {
            parcel = parcelManagementService.createParcel(
                sender, receiver, parcelInfo, originBranch, destinationBranch);
        } catch (Exception e) {
            System.out.println("\nError creating parcel: " + e.getMessage());
            return;
        }
        
        // Save customer order
        customerOrderRepository.saveCustomerOrder(customerId, parcel);
        
        System.out.println("\nParcel created successfully!");
        System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
        System.out.println("Parcel ID: " + parcel.getParcelId());
        System.out.println("Planned Route: " + route);
        
        // Randomly generate exception (使用用户设置的异常概率)
        randomExceptionGenerator.generateRandomException(parcel, exceptionProbability);
        
        if (parcel.getCurrentStatus() == ParcelStatus.EXCEPTION) {
            ExceptionInfo exception = parcel.getExceptionInfo();
            System.out.println("\nWARNING: Exception detected!");
            System.out.println("Exception Type: " + exception.getExceptionType().getDescription());
            System.out.println("Reason: " + exception.getReason());
            
            // Check if it's a contact information error
            if (exception.getReason() != null && 
                exception.getReason().toLowerCase().contains("contact information")) {
                System.out.println("\n!!! IMPORTANT NOTICE !!!");
                System.out.println("The contact information you provided appears to be incorrect.");
                System.out.println("Please verify and update the following information:");
                System.out.println("  - Receiver Name: " + receiver.getName());
                System.out.println("  - Receiver Phone: " + receiver.getPhone());
                System.out.println("  - Receiver Address: " + receiver.getAddress().getFullAddress());
                System.out.println("\nYou may need to contact customer service to correct this information.");
                System.out.println("Your waybill number for reference: " + parcel.getWaybill().getWaybillNumber());
            }
        }
    }
    
    private static void trackParcelMenu(String customerId) {
        while (true) {
            System.out.println("\n" + formatMenuTitle("Track Parcel"));
            System.out.println("1. View All My Parcels");
            System.out.println("2. Track by Waybill Number");
            System.out.println("0. Back to Customer Menu");
            System.out.print("Please select (0-2): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println("========================================");
            
            switch (choice) {
                case "1":
                    viewAllCustomerParcels(customerId);
                    break;
                case "2":
                    trackParcelByWaybill();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void viewAllCustomerParcels(String customerId) {
        System.out.println("\n=== All My Parcels ===");
        
        // Get parcels where user is sender (initiated shipments)
        List<Parcel> sentParcels = customerOrderRepository.findOrdersByCustomerId(customerId);
        
        // Get parcels where user is receiver (need to match by customerId)
        // Since customerId might match receiver phone or name, we'll search all parcels
        List<Parcel> receivedParcels = new ArrayList<>();
        List<Parcel> allParcels = parcelRepository.findAll();
        
        for (Parcel parcel : allParcels) {
            // Check if receiver phone or name matches customerId
            String receiverPhone = parcel.getWaybill().getReceiver().getPhone();
            String receiverName = parcel.getWaybill().getReceiver().getName();
            
            // Match if customerId equals receiver phone or name (case-insensitive)
            if (customerId.equalsIgnoreCase(receiverPhone) || 
                customerId.equalsIgnoreCase(receiverName)) {
                // Make sure it's not already in sentParcels
                boolean isDuplicate = sentParcels.stream()
                    .anyMatch(p -> p.getWaybill().getWaybillNumber()
                        .equals(parcel.getWaybill().getWaybillNumber()));
                if (!isDuplicate) {
                    receivedParcels.add(parcel);
                }
            }
        }
        
        // Combine both lists
        List<Parcel> allMyParcels = new ArrayList<>(sentParcels);
        allMyParcels.addAll(receivedParcels);
        
        if (allMyParcels.isEmpty()) {
            System.out.println("No parcels found.");
            return;
        }
        
        System.out.println("Total Parcels: " + allMyParcels.size());
        if (!sentParcels.isEmpty()) {
            System.out.println("  - Sent by me: " + sentParcels.size());
        }
        if (!receivedParcels.isEmpty()) {
            System.out.println("  - Received by me: " + receivedParcels.size());
        }
        System.out.println();
        
        for (Parcel parcel : allMyParcels) {
            // Determine if user is sender or receiver
            boolean isSender = sentParcels.contains(parcel);
            String role = isSender ? "Sent by me" : "Received by me";
            
            System.out.println("--- Parcel (" + role + ") ---");
            System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
            System.out.println("Parcel ID: " + parcel.getParcelId());
            System.out.println("Status: " + parcel.getCurrentStatus().getDescription());
            System.out.println("Current Location: " + parcel.getCurrentLocation().getBranchName());
            
            // Show sender and receiver info
            System.out.println("Sender: " + parcel.getWaybill().getSender().getName() + 
                             " (" + parcel.getWaybill().getSender().getPhone() + ")");
            System.out.println("Receiver: " + parcel.getWaybill().getReceiver().getName() + 
                             " (" + parcel.getWaybill().getReceiver().getPhone() + ")");
            
            // Show tracking info
            parcelTrackingService.trackParcelByWaybillNumber(parcel.getWaybill().getWaybillNumber()).ifPresent(info -> {
                if (info.getNextStation() != null) {
                    System.out.println("Next Station: " + info.getNextStation().getBranchName());
                }
                if (info.getEstimatedArrivalTime() != null) {
                    System.out.println("Estimated Arrival: " + info.getEstimatedArrivalTime());
                }
            });
            
            System.out.println();
        }
    }
    
    private static void trackParcelByWaybill() {
        System.out.print("\nEnter Waybill Number: ");
        String waybillNumber = scanner.nextLine().trim();
        
        parcelTrackingService.trackParcelByWaybillNumber(waybillNumber).ifPresentOrElse(
            info -> {
                System.out.println("\n=== Parcel Tracking ===");
                System.out.println("Waybill Number: " + waybillNumber);
                System.out.println("Current Status: " + info.getCurrentStatus().getDescription());
                System.out.println("Current Location: " + info.getCurrentLocation().getBranchName());
                if (info.getNextStation() != null) {
                    System.out.println("Next Station: " + info.getNextStation().getBranchName());
                }
                if (info.getEstimatedArrivalTime() != null) {
                    System.out.println("Estimated Arrival: " + info.getEstimatedArrivalTime());
                }
                System.out.println("\nTracking History:");
                info.getTrackingHistory().forEach(record -> 
                    System.out.println("  " + record));
            },
            () -> System.out.println("Parcel not found with waybill number: " + waybillNumber)
        );
    }
    
    private static void systemAdminMenu() {
        // Display registered system administrator IDs
        List<String> adminIds = userRepository.getAllSystemAdministratorIds();
        System.out.println("\n=== System Administrator Login ===");
        System.out.println("Registered System Administrator IDs: " + String.join(", ", adminIds));
        System.out.print("Please enter your System Administrator ID: ");
        String adminId = scanner.nextLine().trim();
        System.out.println("========================================");
        
        // Validate system administrator ID
        Optional<SystemAdministrator> adminOpt = userRepository.findSystemAdministratorById(adminId);
        if (!adminOpt.isPresent()) {
            System.out.println("\n!!! ERROR: System Administrator ID '" + adminId + "' not found.");
            System.out.println("Please enter a valid System Administrator ID.");
            return;
        }
        
        SystemAdministrator admin = adminOpt.get();
        System.out.println("\nWelcome, " + admin.getName() + " (ID: " + admin.getAdministratorId() + ")");
        
        while (true) {
            System.out.println("\n" + formatMenuTitle("System Administrator Menu"));
            System.out.println("1. View All Orders");
            System.out.println("2. View Orders with Exceptions");
            System.out.println("3. View Order Details by Waybill Number");
            System.out.println("0. Back to Main Menu");
            System.out.print("Please select (0-3): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println("========================================");
            
            switch (choice) {
                case "1":
                    viewAllOrders();
                    break;
                case "2":
                    viewOrdersWithExceptions();
                    break;
                case "3":
                    viewOrderDetailsByWaybill();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void viewAllOrders() {
        System.out.println("\n=== All Orders ===");
        List<Parcel> allOrders = customerOrderRepository.findAllOrders();
        
        if (allOrders.isEmpty()) {
            System.out.println("No orders found.");
        } else {
        System.out.println("Total Orders: " + allOrders.size() + "\n");
        
        for (Parcel parcel : allOrders) {
            printOrderDetails(parcel);
                System.out.println("==================================================================================");
                System.out.println("==================================================================================");
            }
        }
    }
    
    private static void viewInProgressOrders() {
        System.out.println("\n=== In-Progress Orders ===");
        List<Parcel> allOrders = customerOrderRepository.findAllOrders();
        List<Parcel> inProgressOrders = allOrders.stream()
            .filter(p -> p.getCurrentStatus() != ParcelStatus.SIGNED)
            .collect(Collectors.toList());
        
        if (inProgressOrders.isEmpty()) {
            System.out.println("No in-progress orders found.");
        } else {
            System.out.println("Total In-Progress Orders: " + inProgressOrders.size() + "\n");
            
            for (Parcel parcel : inProgressOrders) {
                printOrderDetails(parcel);
                System.out.println("==================================================================================");
                System.out.println("==================================================================================");
            }
        }
    }
    
    private static void viewCompletedOrders() {
        System.out.println("\n=== Completed Orders ===");
        List<Parcel> allOrders = customerOrderRepository.findAllOrders();
        List<Parcel> completedOrders = allOrders.stream()
            .filter(p -> p.getCurrentStatus() == ParcelStatus.SIGNED)
            .collect(Collectors.toList());
        
        if (completedOrders.isEmpty()) {
            System.out.println("No completed orders found.");
        } else {
            System.out.println("Total Completed Orders: " + completedOrders.size() + "\n");
            
            for (Parcel parcel : completedOrders) {
                printOrderDetails(parcel);
                System.out.println("==================================================================================");
                System.out.println("==================================================================================");
            }
        }
    }
    
    private static void simulationMenu() {
        while (true) {
            System.out.println("\n" + formatMenuTitle("Simulation Menu"));
            System.out.println("Current Status: " + simulationState);
            System.out.println("1. Start Simulation");
            System.out.println("2. Pause Simulation");
            System.out.println("3. Resume Simulation");
            System.out.println("4. Reset Simulation");
            System.out.println("5. View In-Progress Orders");
            System.out.println("6. View Completed Orders");
            System.out.println("0. Back to Main Menu");
            System.out.print("Please select (0-6): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println("========================================");
            
            switch (choice) {
                case "1":
                    startSimulation();
                    break;
                case "2":
                    pauseSimulation();
                    break;
                case "3":
                    resumeSimulation();
                    break;
                case "4":
                    resetSimulation();
                    break;
                case "5":
                    viewInProgressOrders();
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    break;
                case "6":
                    viewCompletedOrders();
                    System.out.println("\nPress Enter to continue...");
                    scanner.nextLine();
                    break;
                case "0":
                    // 退出模拟菜单时不停止模拟，保持当前状态
                    // 如果用户想停止模拟，可以使用选项4（Reset Simulation）
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    private static void startSimulation() {
        synchronized (simulationLock) {
            if (simulationState == SimulationState.RUNNING) {
                System.out.println("Simulation is already running.");
                return;
            }
        }
        
        // 在同步块外获取用户输入，避免阻塞
        // 如果还没有创建初始任务，先让用户输入数量
        List<Parcel> existingOrders = customerOrderRepository.findAllOrders();
        if (existingOrders.isEmpty()) {
            System.out.print("Please enter the number of parcel orders to create: ");
            String input = scanner.nextLine().trim();
            
            int orderCount;
            try {
                orderCount = Integer.parseInt(input);
                if (orderCount <= 0) {
                    System.out.println("Invalid input. Number must be greater than 0.");
                    return;
                }
                if (orderCount > 100) {
                    System.out.println("Warning: Creating more than 100 orders may affect performance.");
                    System.out.print("Continue? (y/n): ");
                    String confirm = scanner.nextLine().trim().toLowerCase();
                    if (!confirm.equals("y") && !confirm.equals("yes")) {
                        System.out.println("Cancelled.");
                        return;
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
                return;
            }
            
            // 输入异常概率
            System.out.print("Please enter exception probability (0.0-1.0, e.g., 0.3 for 30%): ");
            String probInput = scanner.nextLine().trim();
            
            double prob;
            try {
                prob = Double.parseDouble(probInput);
                if (prob < 0.0 || prob > 1.0) {
                    System.out.println("Invalid input. Probability must be between 0.0 and 1.0.");
                    return;
                }
                exceptionProbability = prob;
                System.out.println("Exception probability set to: " + (prob * 100) + "%");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number between 0.0 and 1.0.");
                return;
            }
            
            System.out.println("Creating " + orderCount + " parcel orders with " + (exceptionProbability * 100) + "% exception probability...");
            createInitialParcelOrders(orderCount);
        }
        
        synchronized (simulationLock) {
            simulationState = SimulationState.RUNNING;
            simulationLock.notifyAll();
            
            // 启动模拟线程
            if (simulationThread == null || !simulationThread.isAlive()) {
                simulationThread = new Thread(() -> runSimulation());
                simulationThread.setDaemon(true);
                simulationThread.start();
            }
            
            System.out.println("Simulation started.");
        }
    }
    
    private static void pauseSimulation() {
        synchronized (simulationLock) {
            if (simulationState != SimulationState.RUNNING) {
                System.out.println("Simulation is not running.");
                return;
            }
            simulationState = SimulationState.PAUSED;
            System.out.println("Simulation paused.");
        }
    }
    
    private static void resumeSimulation() {
        synchronized (simulationLock) {
            if (simulationState == SimulationState.PAUSED) {
                // 从暂停状态恢复
                simulationState = SimulationState.RUNNING;
                simulationLock.notifyAll();
                System.out.println("Simulation resumed.");
            } else if (simulationState == SimulationState.STOPPED) {
                // 如果状态是停止，启动模拟（等同于Start）
                // 需要重新启动线程
                simulationState = SimulationState.RUNNING;
                simulationLock.notifyAll();
                
                // 如果线程不存在或已结束，重新创建并启动
                if (simulationThread == null || !simulationThread.isAlive()) {
                    simulationThread = new Thread(() -> runSimulation());
                    simulationThread.setDaemon(true);
                    simulationThread.start();
                    System.out.println("Simulation restarted.");
                } else {
                    System.out.println("Simulation resumed.");
                }
            } else {
                // 已经在运行中
                System.out.println("Simulation is already running.");
            }
        }
    }
    
    private static void stopSimulation() {
        synchronized (simulationLock) {
            simulationState = SimulationState.STOPPED;
            simulationLock.notifyAll();
            System.out.println("Simulation stopped.");
        }
    }
    
    private static void resetSimulation() {
        synchronized (simulationLock) {
            stopSimulation();
            
            // 重新初始化所有数据仓库（清除所有包裹、任务和订单）
            parcelRepository = new InMemoryParcelRepository();
            transportTaskRepository = new InMemoryTransportTaskRepository();
            deliveryTaskRepository = new InMemoryDeliveryTaskRepository();
            customerOrderRepository = new InMemoryCustomerOrderRepository();
            
            // 重新初始化服务
            unavailableRouteService = new UnavailableRouteService();
            vehiclePoolService = new VehiclePoolService();
            routePlanningService.setUnavailableRouteService(unavailableRouteService);
            exceptionHandlingService.setCustomerOrderRepository(customerOrderRepository);
            exceptionHandlingService.setUnavailableRouteService(unavailableRouteService);
            exceptionHandlingService.setVehiclePoolService(vehiclePoolService);
            exceptionHandlingService.setRoutePlanningService(routePlanningService);
            
            // 重新初始化车辆池
            initializeVehiclePools();
            
            // 重新创建依赖这些仓库的应用服务
            parcelManagementService = new ParcelManagementService(parcelRepository);
            ParcelTrackingService parcelTrackingDomainService = new ParcelTrackingService();
            parcelTrackingService = new ParcelTrackingApplicationService(
                parcelManagementService, parcelTrackingDomainService, 
                transportTaskRepository, routePlanningService);
            transportDispatchingService = new TransportDispatchingService(
                dispatchingService, routePlanningService, sortingService,
                parcelRepository, transportTaskRepository);
            deliveryManagementService = new DeliveryManagementService(
                deliveryTaskAssignmentService, deliveryTaskRepository);
            
            // 确保模拟线程已停止
            if (simulationThread != null && simulationThread.isAlive()) {
                try {
                    simulationThread.join(1000); // 等待线程结束，最多等待1秒
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            simulationThread = null;
            
            System.out.println("Simulation reset. All tasks, parcels, and orders have been cleared.");
            System.out.println("You can now start a new simulation with a new number of orders.");
        }
    }
    
    private static void createInitialParcelOrders(int orderCount) {
        // 获取所有默认customer
        List<Customer> customers = userRepository.findAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers available for creating orders.");
            return;
        }
        
        // 获取所有可用的起始和目的网点
        List<Branch> allBranches = branchRepository.findAll();
        List<Branch> originBranches = allBranches.stream()
            .filter(b -> b.getBranchType() == BranchType.ORIGIN_BRANCH)
            .collect(Collectors.toList());
        List<Branch> destinationBranches = allBranches.stream()
            .filter(b -> b.getBranchType() == BranchType.DESTINATION_BRANCH || 
                        b.getBranchType() == BranchType.TRANSFER_STATION)
            .collect(Collectors.toList());
        
        if (originBranches.isEmpty() || destinationBranches.isEmpty()) {
            System.out.println("Not enough branches available for creating orders.");
            return;
        }
        
        // 使用当前时间作为种子，确保每次运行都有不同的随机性
        Random random = new Random(System.currentTimeMillis());
        
        // 创建指定数量的包裹任务
        for (int i = 0; i < orderCount; i++) {
            // 每次循环都稍微延迟，确保随机种子不同
            try {
                Thread.sleep(1); // 1毫秒延迟，确保时间戳不同
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            // 随机选择一个customer
            Customer customer = customers.get(random.nextInt(customers.size()));
            
            // 随机选择起始和目的网点（完全随机，不限制）
            Branch originBranch = originBranches.get(random.nextInt(originBranches.size()));
            Branch destinationBranch;
            int attempts = 0;
            do {
                destinationBranch = destinationBranches.get(random.nextInt(destinationBranches.size()));
                attempts++;
                // 避免无限循环，如果尝试10次还没找到不同的，就允许相同（虽然不应该发生）
                if (attempts > 10) {
                    // 从所有分支中选择一个不同的
                    List<Branch> alternativeBranches = allBranches.stream()
                        .filter(b -> !b.equals(originBranch))
                        .filter(b -> b.getBranchType() == BranchType.DESTINATION_BRANCH || 
                                    b.getBranchType() == BranchType.TRANSFER_STATION)
                        .collect(Collectors.toList());
                    if (!alternativeBranches.isEmpty()) {
                        destinationBranch = alternativeBranches.get(random.nextInt(alternativeBranches.size()));
                    }
                    break;
                }
            } while (destinationBranch.equals(originBranch));
            
            // 生成随机地址信息
            String senderProvince = originBranch.getAddress().getProvince();
            String receiverProvince = destinationBranch.getAddress().getProvince();
            
            Address senderAddress = new Address(
                senderProvince, 
                originBranch.getAddress().getCity(), 
                "District " + (i + 1), 
                "Street " + (i + 1), 
                "Detail " + (i + 1), 
                "000000"
            );
            Address receiverAddress = new Address(
                receiverProvince,
                destinationBranch.getAddress().getCity(),
                "District " + (i + 1),
                "Street " + (i + 1),
                "Detail " + (i + 1),
                "000000"
            );
            
            SenderInfo sender = new SenderInfo(
                customer.getName(),
                customer.getPhone(),
                senderAddress
            );
            ReceiverInfo receiver = new ReceiverInfo(
                "Receiver " + (i + 1),
                "139" + String.format("%08d", 1000 + i),
                receiverAddress
            );
            
            // 生成随机包裹信息
            double weight = 1.0 + random.nextDouble() * 9.0; // 1-10 kg
            double length = 20 + random.nextDouble() * 30; // 20-50 cm
            double width = 15 + random.nextDouble() * 25; // 15-40 cm
            double height = 10 + random.nextDouble() * 20; // 10-30 cm
            ParcelInfo parcelInfo = new ParcelInfo(weight, length, width, height, "Item " + (i + 1));
            
            // 创建包裹
            Parcel parcel = parcelManagementService.createParcel(
                sender, receiver, parcelInfo, originBranch, destinationBranch);
            
            // 保存客户订单
            customerOrderRepository.saveCustomerOrder(customer.getCustomerId(), parcel);
            
            System.out.println("Created parcel " + (i + 1) + ": " + parcel.getParcelId() + 
                             " (Waybill: " + parcel.getWaybill().getWaybillNumber() + ")");
        }
        
        System.out.println("\nInitial " + orderCount + " parcel orders created successfully.");
    }
    
    private static void runSimulation() {
        while (simulationState != SimulationState.STOPPED) {
            synchronized (simulationLock) {
                // 等待运行状态
                while (simulationState == SimulationState.PAUSED) {
                    try {
                        simulationLock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                
                if (simulationState == SimulationState.STOPPED) {
                    break;
                }
            }
            
            try {
                // 1. 处理待分拣的包裹（创建运输任务）
                processPendingParcels();
                
                // 2. 处理待执行的运输任务
                processPendingTransportTasks();
                
                // 3. 处理待执行的派送任务
                processPendingDeliveryTasks();
                
                // 检查是否所有包裹都已完成
                checkSimulationStatus();
                
                // 等待一段时间再检查（事件驱动：没有任务就不需要频繁检查）
                Thread.sleep(1000); // 1秒检查一次
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("Error in simulation: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private static void processPendingParcels() {
        // 首先处理有分拣异常的包裹，自动解决异常
        List<Parcel> allParcels = parcelRepository.findAll();
        List<Parcel> parcelsWithSortingException = allParcels.stream()
            .filter(p -> p.getCurrentStatus() == ParcelStatus.EXCEPTION && 
                        p.getExceptionInfo() != null &&
                        p.getExceptionInfo().getExceptionType() == ExceptionType.SORTING_EXCEPTION &&
                        !p.getExceptionInfo().isResolved())
            .collect(Collectors.toList());
        
        // 自动解决分拣异常（默认有足够资源）
        for (Parcel parcel : parcelsWithSortingException) {
            exceptionHandlingService.autoResolveException(parcel, null, null);
            parcelRepository.save(parcel);
        }
        
        // 查找需要创建运输任务的包裹：
        // 1. 状态为RECEIVED或SORTED的包裹（初始状态）
        // 2. 状态为ARRIVED但未到达最终目的地的包裹（在中转站需要继续运输）
        List<Parcel> pendingParcels = allParcels.stream()
            .filter(p -> {
                ParcelStatus status = p.getCurrentStatus();
                // 初始状态：RECEIVED - 需要分拣
                if (status == ParcelStatus.RECEIVED) {
                    // 检查是否已经有待执行的运输任务（避免重复分拣）
                    Optional<TransportTask> existingTask = transportTaskRepository.findByParcel(p);
                    if (existingTask.isPresent()) {
                        TaskStatus taskStatus = existingTask.get().getStatus();
                        // 如果任务状态是PENDING或IN_PROGRESS，说明已经有任务了，不需要再处理
                        if (taskStatus == TaskStatus.PENDING || taskStatus == TaskStatus.IN_PROGRESS) {
                            return false;
                        }
                    }
                    return true;
                }
                // 已分拣状态：SORTED - 检查是否有运输任务
                // 如果状态是SORTED但没有运输任务，可能是因为资源不足导致任务创建失败
                // 这种情况下应该允许重新创建运输任务
                if (status == ParcelStatus.SORTED) {
                    // 检查是否已经有待执行的运输任务
                    Optional<TransportTask> existingTask = transportTaskRepository.findByParcel(p);
                    if (existingTask.isPresent()) {
                        TaskStatus taskStatus = existingTask.get().getStatus();
                        // 如果任务状态是PENDING或IN_PROGRESS，说明已经有任务了，不需要再处理
                        if (taskStatus == TaskStatus.PENDING || taskStatus == TaskStatus.IN_PROGRESS) {
                            return false;
                        }
                    }
                    // 如果没有运输任务或任务已完成/取消，允许重新创建运输任务
                    // 注意：这里不重新分拣，只是创建运输任务
                    return true;
                }
                // 到达中转站或最终目的地：ARRIVED状态
                if (status == ParcelStatus.ARRIVED) {
                    Branch currentLocation = p.getCurrentLocation();
                    Branch finalDestination = p.getWaybill().getDestinationBranch();
                    
                    // 如果已到达最终目的地，检查是否有派送任务
                    if (currentLocation.equals(finalDestination) && 
                        currentLocation.getBranchType() == BranchType.DESTINATION_BRANCH) {
                        // 检查是否已经有待执行的派送任务
                        Optional<DeliveryTask> existingDeliveryTask = deliveryTaskRepository.findByParcel(p);
                        if (existingDeliveryTask.isPresent()) {
                            TaskStatus taskStatus = existingDeliveryTask.get().getStatus();
                            // 如果任务状态是PENDING或IN_PROGRESS，说明已经有任务了，不需要再处理
                            if (taskStatus == TaskStatus.PENDING || taskStatus == TaskStatus.IN_PROGRESS) {
                                return false;
                            }
                        }
                        // 如果没有派送任务或任务已完成/取消，允许重新创建派送任务
                        // 可能是之前因为资源不足导致创建失败
                        return true;
                    }
                    
                    // 如果当前位置不是最终目的地，需要继续运输
                    // 检查是否已经有待执行的运输任务
                    Optional<TransportTask> existingTask = transportTaskRepository.findByParcel(p);
                    if (existingTask.isPresent()) {
                        TaskStatus taskStatus = existingTask.get().getStatus();
                        if (taskStatus == TaskStatus.PENDING || taskStatus == TaskStatus.IN_PROGRESS) {
                            return false;
                        }
                    }
                    return !currentLocation.equals(finalDestination);
                }
                return false;
            })
            .filter(p -> p.getExceptionInfo() == null || p.getExceptionInfo().isResolved())
            .collect(Collectors.toList());
        
        if (pendingParcels.isEmpty()) {
            return;
        }
        
        // 按当前位置分组包裹
        Map<Branch, List<Parcel>> parcelsByBranch = pendingParcels.stream()
            .collect(Collectors.groupingBy(Parcel::getCurrentLocation));
        
        Random random = new Random();
        
        for (Map.Entry<Branch, List<Parcel>> entry : parcelsByBranch.entrySet()) {
            Branch currentBranch = entry.getKey();
            List<Parcel> parcels = entry.getValue();
            
            // 检查是否有已到达最终目的地的包裹（需要创建派送任务）
            List<Parcel> parcelsAtFinalDestination = parcels.stream()
                .filter(p -> p.getCurrentStatus() == ParcelStatus.ARRIVED &&
                            p.getCurrentLocation().equals(p.getWaybill().getDestinationBranch()) &&
                            p.getCurrentLocation().getBranchType() == BranchType.DESTINATION_BRANCH)
                .collect(Collectors.toList());
            
            if (!parcelsAtFinalDestination.isEmpty()) {
                // 为已到达最终目的地的包裹创建派送任务
                createDeliveryTasksForParcels(parcelsAtFinalDestination, currentBranch);
                // 从待处理列表中移除这些包裹
                parcels = parcels.stream()
                    .filter(p -> !parcelsAtFinalDestination.contains(p))
                    .collect(Collectors.toList());
                if (parcels.isEmpty()) {
                    continue;
                }
            }
            
            // 获取该分支的可用司机
            List<Driver> availableDrivers = getAvailableDrivers(currentBranch, parcels);
            
            if (availableDrivers.isEmpty()) {
                continue;
            }
            
            try {
                // 检查包裹状态：如果是SORTED状态，只需要创建运输任务，不需要重新分拣
                List<Parcel> sortedParcels = parcels.stream()
                    .filter(p -> p.getCurrentStatus() == ParcelStatus.SORTED)
                    .collect(Collectors.toList());
                List<Parcel> receivedParcels = parcels.stream()
                    .filter(p -> p.getCurrentStatus() == ParcelStatus.RECEIVED)
                    .collect(Collectors.toList());
                
                TransportTask task;
                if (!sortedParcels.isEmpty() && receivedParcels.isEmpty()) {
                    // 如果都是SORTED状态的包裹，只需要创建运输任务，不需要重新分拣
                    task = createTransportTaskForSortedParcels(sortedParcels, currentBranch, availableDrivers);
                } else {
                    // 如果有RECEIVED状态的包裹，需要分拣并创建运输任务
                    task = transportDispatchingService.sortAndCreateTransportTask(
                        parcels, currentBranch, availableDrivers);
                }
                
                // 预设异常（使用用户设置的异常概率）
                if (random.nextDouble() < exceptionProbability) {
                    ExceptionType exceptionType = ExceptionType.values()[random.nextInt(3)];
                    long triggerDelay = random.nextInt(6); // 0-5秒随机触发
                    String reason = getRandomExceptionReason(exceptionType, random);
                    task.setExceptionPreset(exceptionType, triggerDelay, reason);
                }
                
                transportTaskRepository.save(task);
                System.out.println("Created transport task: " + task.getTaskId() + 
                                 " for " + parcels.size() + " parcels");
                
            } catch (Exception e) {
                System.err.println("Error creating transport task: " + e.getMessage());
            }
        }
    }
    
    private static void processPendingTransportTasks() {
        // 查找状态为PENDING的运输任务，开始执行
        List<TransportTask> allTasks = transportTaskRepository.findAll();
        List<TransportTask> pendingTasks = allTasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.PENDING)
            .collect(Collectors.toList());
        
        for (TransportTask task : pendingTasks) {
            try {
                // 开始运输
                task.startTransport();
                transportTaskRepository.save(task);
                
                // 在后台线程中执行运输任务（10秒）
                final TransportTask finalTask = task;
                new Thread(() -> {
                    try {
                        executeTransportTask(finalTask);
                    } catch (Exception e) {
                        System.err.println("Error executing transport task: " + e.getMessage());
                    }
                }).start();
                
            } catch (Exception e) {
                System.err.println("Error starting transport task: " + e.getMessage());
            }
        }
    }
    
    private static void processPendingDeliveryTasks() {
        // 查找状态为PENDING的派送任务，开始执行
        List<DeliveryTask> allTasks = deliveryTaskRepository.findAll();
        List<DeliveryTask> pendingTasks = allTasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.PENDING)
            .collect(Collectors.toList());
        
        for (DeliveryTask task : pendingTasks) {
            try {
                // 开始派送
                task.startDelivery();
                deliveryTaskRepository.save(task);
                
                // 在后台线程中执行派送任务（10秒）
                final DeliveryTask finalTask = task;
                new Thread(() -> {
                    try {
                        executeDeliveryTask(finalTask);
                    } catch (Exception e) {
                        System.err.println("Error executing delivery task: " + e.getMessage());
                    }
                }).start();
                
            } catch (Exception e) {
                System.err.println("Error starting delivery task: " + e.getMessage());
            }
        }
    }
    
    private static void executeTransportTask(TransportTask task) {
        try {
            Random random = new Random();
            // 任务总执行时间：5-10秒随机
            int totalExecutionTime = 5 + random.nextInt(6); // 5-10秒
            
            // 检查是否有异常预设
            if (task.hasExceptionPreset()) {
                // 异常触发时间：0-5秒随机（在创建任务时已设置）
                long exceptionTriggerDelay = task.getExceptionTriggerDelaySeconds();
                
                // 确保异常触发时间不超过总执行时间
                if (exceptionTriggerDelay > totalExecutionTime) {
                    exceptionTriggerDelay = totalExecutionTime;
                }
                
                // 等待异常触发时间
                Thread.sleep(exceptionTriggerDelay * 1000);
                
                // 检查模拟状态
                synchronized (simulationLock) {
                    while (simulationState == SimulationState.PAUSED) {
                        simulationLock.wait();
                    }
                    if (simulationState == SimulationState.STOPPED) {
                        return;
                    }
                }
                
                // 触发异常 - 使用完整的异常处理逻辑
                String reason = task.getExceptionReason();
                
                Branch from = task.getOriginStation();
                Branch to = task.getDestinationStation();
                
                // 使用异常处理服务处理运输异常
                for (Parcel parcel : task.getParcels()) {
                    exceptionHandlingService.handleTransportException(parcel, task, reason, from, to);
                    parcelRepository.save(parcel);
                }
                
                System.out.println("Transport exception triggered for task: " + task.getTaskId() + 
                                 " - " + reason);
                
                // 等待5秒后自动解决异常（除了包裹破损）
                Thread.sleep(5000);
                
                // 自动解决异常（默认有足够资源）
                for (Parcel parcel : task.getParcels()) {
                    exceptionHandlingService.autoResolveException(parcel, task, null);
                    parcelRepository.save(parcel);
                }
                
                // 异常解决后，继续执行剩余时间
                long remainingTime = (totalExecutionTime - exceptionTriggerDelay - 5) * 1000;
                if (remainingTime > 0) {
                    Thread.sleep(remainingTime);
                }
            } else {
                // 没有异常，正常执行5-10秒随机
                Thread.sleep(totalExecutionTime * 1000);
            }
            
            // 检查模拟状态
            synchronized (simulationLock) {
                while (simulationState == SimulationState.PAUSED) {
                    simulationLock.wait();
                }
                if (simulationState == SimulationState.STOPPED) {
                    return;
                }
            }
            
            // 完成运输
            task.completeTransport();
            transportTaskRepository.save(task);
            
            Branch destinationStation = task.getDestinationStation();
            
            // 检查每个包裹是否到达最终目的地
            // 为到达最终目的地的包裹创建派送任务
            // 如果到达中转站，包裹会等待，由processPendingParcels自动创建新的运输任务
            List<Parcel> parcelsAtFinalDestination = task.getParcels().stream()
                .filter(p -> p.getWaybill().getDestinationBranch().equals(destinationStation) &&
                            destinationStation.getBranchType() == BranchType.DESTINATION_BRANCH)
                .collect(Collectors.toList());
            
            List<Parcel> parcelsAtTransferStation = task.getParcels().stream()
                .filter(p -> !p.getWaybill().getDestinationBranch().equals(destinationStation) ||
                            destinationStation.getBranchType() != BranchType.DESTINATION_BRANCH)
                .collect(Collectors.toList());
            
            // 为到达最终目的地的包裹创建派送任务
            if (!parcelsAtFinalDestination.isEmpty()) {
                createDeliveryTasksForParcels(parcelsAtFinalDestination, destinationStation);
            }
            
            // 如果还有包裹到达中转站，输出信息
            if (!parcelsAtTransferStation.isEmpty()) {
                System.out.println("Parcels arrived at: " + destinationStation.getBranchName() + 
                                 (destinationStation.getBranchType() == BranchType.TRANSFER_STATION ? 
                                  " (transfer station, will continue to final destination)" : 
                                  " (will continue to final destination)"));
            }
            
            System.out.println("Transport task completed: " + task.getTaskId());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    private static void executeDeliveryTask(DeliveryTask task) {
        try {
            Random random = new Random();
            // 任务总执行时间：5-10秒随机
            int totalExecutionTime = 5 + random.nextInt(6); // 5-10秒
            
            // 检查是否有异常预设
            if (task.hasExceptionPreset()) {
                // 异常触发时间：0-5秒随机（在创建任务时已设置）
                long exceptionTriggerDelay = task.getExceptionTriggerDelaySeconds();
                
                // 确保异常触发时间不超过总执行时间
                if (exceptionTriggerDelay > totalExecutionTime) {
                    exceptionTriggerDelay = totalExecutionTime;
                }
                
                // 等待异常触发时间
                Thread.sleep(exceptionTriggerDelay * 1000);
                
                // 检查模拟状态
                synchronized (simulationLock) {
                    while (simulationState == SimulationState.PAUSED) {
                        simulationLock.wait();
                    }
                    if (simulationState == SimulationState.STOPPED) {
                        return;
                    }
                }
                
                // 触发异常 - 使用完整的异常处理逻辑
                String reason = task.getExceptionReason();
                
                // 确定异常类型
                ExceptionHandlingService.DeliveryExceptionType deliveryExceptionType;
                String lowerReason = reason.toLowerCase();
                if (lowerReason.contains("recipient") || lowerReason.contains("not home") || lowerReason.contains("不在家")) {
                    deliveryExceptionType = ExceptionHandlingService.DeliveryExceptionType.RECIPIENT_NOT_HOME;
                } else if (lowerReason.contains("address") || lowerReason.contains("地址")) {
                    deliveryExceptionType = ExceptionHandlingService.DeliveryExceptionType.ADDRESS_ERROR;
                } else if (lowerReason.contains("contact") || lowerReason.contains("联系")) {
                    deliveryExceptionType = ExceptionHandlingService.DeliveryExceptionType.CONTACT_INFO_ERROR;
                } else if (lowerReason.contains("damaged") || lowerReason.contains("破损")) {
                    deliveryExceptionType = ExceptionHandlingService.DeliveryExceptionType.PACKAGE_DAMAGED;
                } else {
                    // 默认使用地址错误
                    deliveryExceptionType = ExceptionHandlingService.DeliveryExceptionType.ADDRESS_ERROR;
                }
                
                // 获取包裹的起始网点
                Branch originBranch = null;
                if (!task.getParcels().isEmpty()) {
                    originBranch = task.getParcels().get(0).getWaybill().getOriginBranch();
                }
                
                // 使用异常处理服务处理派送异常
                for (Parcel parcel : task.getParcels()) {
                    exceptionHandlingService.handleDeliveryException(parcel, deliveryExceptionType, reason, originBranch);
                    parcelRepository.save(parcel);
                }
                
                System.out.println("Delivery exception triggered for task: " + task.getTaskId() + 
                                 " - " + reason);
                
                // 等待5秒后自动解决异常（除了包裹破损）
                Thread.sleep(5000);
                
                // 自动解决异常（默认有足够资源，除了包裹破损）
                for (Parcel parcel : task.getParcels()) {
                    // 检查是否是包裹破损异常，如果是则不自动解决
                    if (parcel.getExceptionInfo() != null && 
                        parcel.getExceptionInfo().getReason().toLowerCase().contains("damaged")) {
                        System.out.println("Package damaged exception cannot be auto-resolved for parcel: " + 
                                         parcel.getWaybill().getWaybillNumber());
                        continue;
                    }
                    exceptionHandlingService.autoResolveException(parcel, null, task);
                    parcelRepository.save(parcel);
                }
                
                // 异常解决后，继续执行剩余时间
                long remainingTime = (totalExecutionTime - exceptionTriggerDelay - 5) * 1000;
                if (remainingTime > 0) {
                    Thread.sleep(remainingTime);
                }
            } else {
                // 没有异常，正常执行5-10秒随机
                Thread.sleep(totalExecutionTime * 1000);
            }
            
            // 检查模拟状态
            synchronized (simulationLock) {
                while (simulationState == SimulationState.PAUSED) {
                    simulationLock.wait();
                }
                if (simulationState == SimulationState.STOPPED) {
                    return;
                }
            }
            
            // 完成派送（签收）
            for (Parcel parcel : task.getParcels()) {
                try {
                    String receiverName = parcel.getWaybill().getReceiver().getName();
                    task.completeDelivery(parcel, receiverName);
                    parcelRepository.save(parcel);
                } catch (IllegalStateException e) {
                    // 如果包裹已经完成，跳过
                    System.err.println("Warning: Parcel " + parcel.getParcelId() + 
                                     " already completed or task status changed: " + e.getMessage());
                }
            }
            deliveryTaskRepository.save(task);
            
            System.out.println("Delivery task completed: " + task.getTaskId());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error in executeDeliveryTask: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void checkSimulationStatus() {
        // 检查所有包裹的状态
        List<Parcel> allParcels = parcelRepository.findAll();
        if (allParcels.isEmpty()) {
            return;
        }
        
        // 统计各种状态的包裹数量
        long receivedCount = allParcels.stream()
            .filter(p -> p.getCurrentStatus() == ParcelStatus.RECEIVED || 
                        p.getCurrentStatus() == ParcelStatus.SORTED)
            .count();
        long inTransitCount = allParcels.stream()
            .filter(p -> p.getCurrentStatus() == ParcelStatus.IN_TRANSIT || 
                        p.getCurrentStatus() == ParcelStatus.ARRIVED)
            .count();
        long outForDeliveryCount = allParcels.stream()
            .filter(p -> p.getCurrentStatus() == ParcelStatus.OUT_FOR_DELIVERY)
            .count();
        long completedCount = allParcels.stream()
            .filter(p -> p.getCurrentStatus() == ParcelStatus.SIGNED)
            .count();
        
        // 检查待处理的任务
        List<TransportTask> pendingTransportTasks = transportTaskRepository.findAll().stream()
            .filter(t -> t.getStatus() == TaskStatus.PENDING || t.getStatus() == TaskStatus.IN_PROGRESS)
            .collect(Collectors.toList());
        List<DeliveryTask> pendingDeliveryTasks = deliveryTaskRepository.findAll().stream()
            .filter(t -> t.getStatus() == TaskStatus.PENDING || t.getStatus() == TaskStatus.IN_PROGRESS)
            .collect(Collectors.toList());
        
        // 如果没有待处理的包裹和任务，且所有包裹都已完成，输出状态
        if (receivedCount == 0 && inTransitCount == 0 && outForDeliveryCount == 0 && 
            pendingTransportTasks.isEmpty() && pendingDeliveryTasks.isEmpty() && 
            completedCount == allParcels.size()) {
            // 所有包裹都已完成，但系统继续运行等待新任务
            // 不输出信息，避免刷屏
        }
    }
    
    /**
     * 为已分拣的包裹创建运输任务（不需要重新分拣）
     */
    private static TransportTask createTransportTaskForSortedParcels(List<Parcel> sortedParcels, 
                                                                      Branch currentBranch, 
                                                                      List<Driver> availableDrivers) {
        if (sortedParcels.isEmpty()) {
            throw new IllegalArgumentException("Sorted parcel list cannot be empty");
        }
        
        // 从追踪记录中获取下一站信息，或者根据包裹的目的地规划路线
        // 简化处理：使用第一个包裹的目的地作为运输目的地
        Branch finalDestination = sortedParcels.get(0).getWaybill().getDestinationBranch();
        
        // 规划路线
        TransportRoute route = routePlanningService.planRoute(currentBranch, finalDestination);
        
        // 创建运输任务
        TransportTask task = dispatchingService.scheduleTransportTask(
            sortedParcels, currentBranch, finalDestination, route);
        
        // 分配司机
        List<TransportTask> allTasks = transportTaskRepository.findAll();
        dispatchingService.assignDriverWithDispatching(task, availableDrivers, allTasks);
        
        return task;
    }
    
    private static void createDeliveryTasksForParcels(List<Parcel> parcels, Branch branch) {
        // 确保只在最终目的地创建派送任务
        if (branch.getBranchType() != BranchType.DESTINATION_BRANCH) {
            System.out.println("Warning: Cannot create delivery tasks at non-destination branch: " + branch.getBranchName());
            return;
        }
        
        // 获取该分支的所有派送员（根据负载分配）
        List<DeliveryPerson> allDeliveryPersons = userRepository.findAllDeliveryPersons().stream()
            .filter(dp -> dp.getAssignedBranch().equals(branch))
            .collect(Collectors.toList());
        
        // 如果该分支没有派送员，自动创建2个派送员（确保任何时候都有派送员）
        if (allDeliveryPersons.isEmpty()) {
            System.out.println("No delivery persons found at branch: " + branch.getBranchName() + ". Creating delivery persons automatically...");
            
            // 获取下一个可用的派送员ID
            List<String> existingIds = userRepository.getAllDeliveryPersonIds();
            int maxCounter = 0;
            for (String id : existingIds) {
                // 派送员ID格式为"3XXXX"，提取数字部分
                if (id.startsWith("3") && id.length() == 5) {
                    try {
                        int counter = Integer.parseInt(id.substring(1));
                        if (counter > maxCounter) {
                            maxCounter = counter;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore invalid IDs
                    }
                }
            }
            
            // 创建2个派送员
            int deliveryPersonCounter = maxCounter + 1;
            int deliveryPhoneCounter = 1;
            
            // 找到最大的电话号码计数器
            for (DeliveryPerson dp : userRepository.findAllDeliveryPersons()) {
                String phone = dp.getPhone();
                if (phone.startsWith("137") && phone.length() == 11) {
                    try {
                        long phoneNum = Long.parseLong(phone);
                        int phoneCounter = (int)(phoneNum % 100000000);
                        if (phoneCounter > deliveryPhoneCounter) {
                            deliveryPhoneCounter = phoneCounter;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore invalid phones
                    }
                }
            }
            deliveryPhoneCounter++; // Start from next number
            
            for (int i = 0; i < 2; i++) {
                String deliveryPersonId = String.format("3%04d", deliveryPersonCounter++);
                DeliveryPerson deliveryPerson = new DeliveryPerson(deliveryPersonId, 
                    "Delivery Person " + deliveryPersonId, 
                    "137" + String.format("%08d", deliveryPhoneCounter++), branch);
                userRepository.saveDeliveryPerson(deliveryPerson);
                allDeliveryPersons.add(deliveryPerson);
            }
            
            System.out.println("Created 2 delivery persons for branch: " + branch.getBranchName());
        }
        
        try {
            // 创建并分配派送任务（根据负载分配）
            List<DeliveryTask> tasks = deliveryManagementService.createAndAssignDeliveryTasksWithLoadBalancing(
                parcels, branch, allDeliveryPersons);
            
            if (tasks.isEmpty()) {
                System.out.println("Warning: No delivery tasks created for " + parcels.size() + " parcel(s) at branch: " + branch.getBranchName() + " (no available delivery persons)");
                return;
            }
            
            // 为每个任务预设异常（使用用户设置的异常概率）
            Random random = new Random();
            for (DeliveryTask task : tasks) {
                if (random.nextDouble() < exceptionProbability) {
                    ExceptionType exceptionType = ExceptionType.DELIVERY_EXCEPTION;
                    long triggerDelay = random.nextInt(6); // 0-5秒随机触发
                    String reason = getRandomExceptionReason(exceptionType, random);
                    task.setExceptionPreset(exceptionType, triggerDelay, reason);
                }
            }
            
            System.out.println("Created " + tasks.size() + " delivery task(s) for " + parcels.size() + " parcel(s) at branch: " + branch.getBranchName());
            
        } catch (Exception e) {
            System.err.println("Error creating delivery tasks: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    
    private static List<Driver> getAvailableDrivers(Branch originBranch, List<Parcel> parcels) {
        // 根据包裹的目的地找到对应的driver
        // 每个branch对都有一个固定的driver
        List<Driver> allDrivers = userRepository.findAllDrivers();
        List<Branch> allBranches = branchRepository.findAll();
        
        // 获取第一个包裹的目的地（假设同一批包裹目的地相同）
        Branch destinationBranch = parcels.get(0).getWaybill().getDestinationBranch();
        
        // 找到负责 originBranch -> destinationBranch 的driver
        // 根据初始化逻辑：driver是按照branch对创建的
        int driverIndex = 0;
        for (int i = 0; i < allBranches.size(); i++) {
            for (int j = 0; j < allBranches.size(); j++) {
                if (i != j) {
                    if (allBranches.get(i).equals(originBranch) && 
                        allBranches.get(j).equals(destinationBranch)) {
                        // 找到对应的driver索引
                        String expectedDriverId = String.format("2%04d", driverIndex + 1);
                        Driver driver = allDrivers.stream()
                            .filter(d -> d.getDriverId().equals(expectedDriverId))
                            .filter(d -> d.getStatus() == Driver.DriverStatus.AVAILABLE)
                            .findFirst()
                            .orElse(null);
                        
                        if (driver != null) {
                            return Arrays.asList(driver);
                        }
                    }
                    driverIndex++;
                }
            }
        }
        
        // 如果找不到对应的driver，返回所有可用的driver
        return allDrivers.stream()
            .filter(d -> d.getStatus() == Driver.DriverStatus.AVAILABLE)
            .limit(1)
            .collect(Collectors.toList());
    }
    
    private static String getRandomExceptionReason(ExceptionType exceptionType, Random random) {
        switch (exceptionType) {
            case SORTING_EXCEPTION:
                String[] sortingReasons = {
                    "Address unclear",
                    "Label damaged",
                    "Destination unclear",
                    "Package information incomplete"
                };
                return sortingReasons[random.nextInt(sortingReasons.length)];
            case TRANSPORT_EXCEPTION:
                String[] transportReasons = {
                    "Weather conditions",
                    "Traffic control",
                    "Road conditions abnormal",
                    "Vehicle breakdown"
                };
                return transportReasons[random.nextInt(transportReasons.length)];
            case DELIVERY_EXCEPTION:
                String[] deliveryReasons = {
                    "Recipient not available",
                    "Address error",
                    "Package damaged",
                    "Contact information incorrect"
                };
                return deliveryReasons[random.nextInt(deliveryReasons.length)];
            default:
                return "Unknown exception";
        }
    }
    
    private static void viewOrdersWithExceptions() {
        System.out.println("\n=== Orders with Exceptions ===");
        List<Parcel> allOrders = customerOrderRepository.findAllOrders();
        List<Parcel> exceptionOrders = allOrders.stream()
            .filter(p -> p.getCurrentStatus() == ParcelStatus.EXCEPTION)
            .collect(Collectors.toList());
        
        if (exceptionOrders.isEmpty()) {
            System.out.println("No orders with exceptions found.");
            return;
        }
        
        System.out.println("Total Exception Orders: " + exceptionOrders.size() + "\n");
        
        for (Parcel parcel : exceptionOrders) {
            printOrderDetails(parcel);
            System.out.println("==================================================================================");
            System.out.println("==================================================================================");
        }
    }
    
    private static void viewOrderDetailsByWaybill() {
        System.out.print("\nEnter Waybill Number: ");
        String waybillNumber = scanner.nextLine().trim();
        
        parcelManagementService.findParcelByWaybillNumber(waybillNumber).ifPresentOrElse(
            parcel -> {
                System.out.println("\n=== Order Details ===");
                printOrderDetails(parcel);
            },
            () -> System.out.println("Order not found with waybill number: " + waybillNumber)
        );
    }
    
    private static void printOrderDetails(Parcel parcel) {
        System.out.println("Waybill Number: " + parcel.getWaybill().getWaybillNumber());
        System.out.println("Parcel ID: " + parcel.getParcelId());
        System.out.println("Status: " + parcel.getCurrentStatus().getDescription());
        System.out.println("Current Location: " + parcel.getCurrentLocation().getBranchName());
        
        Waybill waybill = parcel.getWaybill();
        System.out.println("\nSender Information:");
        System.out.println("  Name: " + waybill.getSender().getName());
        System.out.println("  Phone: " + waybill.getSender().getPhone());
        System.out.println("  Address: " + waybill.getSender().getAddress().getFullAddress());
        
        System.out.println("\nReceiver Information:");
        System.out.println("  Name: " + waybill.getReceiver().getName());
        System.out.println("  Phone: " + waybill.getReceiver().getPhone());
        System.out.println("  Address: " + waybill.getReceiver().getAddress().getFullAddress());
        
        System.out.println("\nParcel Information:");
        ParcelInfo info = waybill.getParcelInfo();
        System.out.println("  Weight: " + info.getWeight() + " kg");
        System.out.println("  Dimensions: " + info.getLength() + " x " + info.getWidth() + " x " + info.getHeight() + " cm");
        System.out.println("  Description: " + info.getDescription());
        
        System.out.println("\nRoute Information:");
        System.out.println("  Origin: " + waybill.getOriginBranch().getBranchName());
        System.out.println("  Destination: " + waybill.getDestinationBranch().getBranchName());
        
        // Find all transport tasks for this parcel (a parcel may go through multiple tasks due to transfers)
        List<TransportTask> allTransportTasks = transportTaskRepository.findAll().stream()
            .filter(task -> task.getParcels().contains(parcel))
            .sorted((t1, t2) -> {
                // Sort by scheduled departure time if available, otherwise by task ID
                if (t1.getScheduledDepartureTime() != null && t2.getScheduledDepartureTime() != null) {
                    return t1.getScheduledDepartureTime().compareTo(t2.getScheduledDepartureTime());
                }
                return t1.getTaskId().compareTo(t2.getTaskId());
            })
            .collect(Collectors.toList());
        
        if (!allTransportTasks.isEmpty()) {
            System.out.println("\nTransport Task:");
            System.out.println("  Overall Route: " + parcel.getWaybill().getOriginBranch().getBranchName() + 
                             " -> " + parcel.getWaybill().getDestinationBranch().getBranchName());
            
            // Display each segment (each transport task represents a segment)
            for (int i = 0; i < allTransportTasks.size(); i++) {
                TransportTask task = allTransportTasks.get(i);
                System.out.println("\n  Segment " + (i + 1) + ":");
                System.out.println("    Task ID: " + task.getTaskId());
                System.out.println("    Route: " + task.getOriginStation().getBranchName() + 
                                 " -> " + task.getDestinationStation().getBranchName());
                System.out.println("    Status: " + task.getStatus().getDescription());
                if (task.getDriver() != null) {
                    System.out.println("    Driver: " + task.getDriver().getName() + 
                                     " (" + task.getDriver().getPhone() + ")");
                } else {
                    System.out.println("    Driver: Not assigned");
                }
                if (task.getActualDepartureTime() != null) {
                    System.out.println("    Departure Time: " + task.getActualDepartureTime());
                }
                if (task.getActualArrivalTime() != null) {
                    System.out.println("    Arrival Time: " + task.getActualArrivalTime());
                }
            }
        }
        
        // Find delivery task
        deliveryTaskRepository.findByParcel(parcel).ifPresent(task -> {
            System.out.println("\nDelivery Task:");
            System.out.println("  Task ID: " + task.getTaskId());
            System.out.println("  Delivery Area: " + task.getDeliveryArea());
            System.out.println("  Status: " + task.getStatus().getDescription());
            if (task.getDeliveryPerson() != null) {
                System.out.println("  Delivery Person: " + task.getDeliveryPerson());
            }
        });
        
        // Extract all exception information from tracking history
        // Each time markAsException is called, a tracking record with status EXCEPTION is added
        List<TrackingRecord> exceptionRecords = parcel.getTrackingHistory().stream()
            .filter(record -> record.getStatus() == ParcelStatus.EXCEPTION)
            .sorted((r1, r2) -> r1.getTimestamp().compareTo(r2.getTimestamp())) // Sort by time
            .collect(Collectors.toList());
        
        if (!exceptionRecords.isEmpty() || parcel.getExceptionInfo() != null) {
            System.out.println("\nException Information:");
            
            // Display current exception if exists (most recent)
            if (parcel.getExceptionInfo() != null) {
                ExceptionInfo exception = parcel.getExceptionInfo();
                System.out.println("  Current Exception:");
                System.out.println("    Type: " + exception.getExceptionType().getDescription());
                System.out.println("    Reason: " + exception.getReason());
                System.out.println("    Occurred At: " + exception.getOccurredAt());
                if (exception.isResolved()) {
                    System.out.println("    Status: RESOLVED");
                    System.out.println("    Resolution: " + exception.getResolution());
                    System.out.println("    Resolved At: " + exception.getResolvedAt());
                } else {
                    System.out.println("    Status: UNRESOLVED");
                    System.out.println("    Suggested Solution: " + getSuggestedSolution(exception.getExceptionType()));
                }
            }
            
            // Display all exception history from tracking records
            if (exceptionRecords.size() > 0) {
                System.out.println("\n  All Exception History (" + exceptionRecords.size() + " exception(s)):");
                for (int i = 0; i < exceptionRecords.size(); i++) {
                    TrackingRecord record = exceptionRecords.get(i);
                    System.out.println("    " + (i + 1) + ". [" + record.getTimestamp() + "] " + 
                                     record.getLocation() + ": " + record.getDescription());
                }
            }
        }
        
        System.out.println("\nTracking History:");
        parcel.getTrackingHistory().forEach(record -> 
            System.out.println("  " + record));
    }
    
    private static String getSuggestedSolution(ExceptionType exceptionType) {
        switch (exceptionType) {
            case SORTING_EXCEPTION:
                return "Contact sender to confirm address information";
            case TRANSPORT_EXCEPTION:
                return "Re-route or delay transport, notify customer";
            case DELIVERY_EXCEPTION:
                return "Schedule second delivery or contact recipient";
            default:
                return "Review and handle according to specific situation";
        }
    }
    
    // ========== Driver Menu ==========
    private static void driverMenu() {
        // Display registered driver IDs with formatting
        List<String> driverIds = userRepository.getAllDriverIds();
        System.out.println("\n=== Driver Login ===");
        System.out.println("Registered Driver IDs: " + formatIdList(driverIds, defaultDriverIdStart, defaultDriverIdEnd));
        System.out.print("Please enter your Driver ID (or 'register' to create new account): ");
        String driverId = scanner.nextLine().trim();
        System.out.println("========================================");
        
        // Check if user wants to register
        if (driverId.equalsIgnoreCase("register")) {
            Driver newDriver = registerDriver();
            if (newDriver == null) {
                return; // Registration cancelled or failed
            }
            driverId = newDriver.getDriverId();
        }
        
        // Validate driver ID
        Optional<Driver> driverOpt = userRepository.findDriverById(driverId);
        if (!driverOpt.isPresent()) {
            System.out.println("\n!!! ERROR: Driver ID '" + driverId + "' not found.");
            System.out.print("Would you like to register? (yes/no): ");
            String registerChoice = scanner.nextLine().trim();
            if (registerChoice.equalsIgnoreCase("yes") || registerChoice.equalsIgnoreCase("y")) {
                Driver newDriver = registerDriver();
                if (newDriver == null) {
                    return; // Registration cancelled or failed
                }
                driverId = newDriver.getDriverId();
                driverOpt = userRepository.findDriverById(driverId);
            } else {
                System.out.println("Please enter a valid Driver ID or register a new account.");
                return;
            }
        }
        
        Driver driver = driverOpt.get();
        System.out.println("\nWelcome, " + driver.getName() + " (ID: " + driver.getDriverId() + ")");
        
        while (true) {
            System.out.println("\n" + formatMenuTitle("Driver Menu"));
            System.out.println("1. View Today's Transport Tasks");
            System.out.println("2. View Task Details");
            System.out.println("3. Start Transport");
            System.out.println("4. Complete Transport");
            System.out.println("0. Back to Main Menu");
            System.out.print("Please select (0-4): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println("========================================");
            
            switch (choice) {
                case "1":
                    viewDriverTasks(driver);
                    break;
                case "2":
                    viewTransportTaskDetails(driver);
                    break;
                case "3":
                    startTransport(driver);
                    break;
                case "4":
                    completeTransport(driver);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    
    private static void viewDriverTasks(Driver driver) {
        System.out.println("\n=== Today's Transport Tasks ===");
        List<TransportTask> tasks = transportTaskRepository.findByDriverId(driver.getDriverId());
        
        // Filter today's tasks (simplified: show all non-completed tasks)
        List<TransportTask> todayTasks = tasks.stream()
            .filter(t -> t.getStatus() != TaskStatus.COMPLETED)
            .collect(Collectors.toList());
        
        if (todayTasks.isEmpty()) {
            System.out.println("No transport tasks found for today.");
            return;
        }
        
        System.out.println("Total Tasks: " + todayTasks.size() + "\n");
        
        for (int i = 0; i < todayTasks.size(); i++) {
            TransportTask task = todayTasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            
            // Format route like "Shanghai -> Beijing"
            String originCity = task.getOriginStation().getBranchName();
            String destCity = task.getDestinationStation().getBranchName();
            String routeDisplay = originCity + " -> " + destCity;
            
            System.out.println("   Route: " + routeDisplay);
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getVehicle() != null) {
                System.out.println("   Vehicle: " + task.getVehicle().getVehicleId());
            }
            System.out.println();
        }
    }
    
    private static void viewTransportTaskDetails(Driver driver) {
        // Get all tasks for this driver
        List<TransportTask> tasks = transportTaskRepository.findByDriverId(driver.getDriverId());
        
        if (tasks.isEmpty()) {
            System.out.println("\nNo transport tasks found for you.");
            return;
        }
        
        // Display tasks for selection
        System.out.println("\n=== Select Task to View Details ===");
        for (int i = 0; i < tasks.size(); i++) {
            TransportTask task = tasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            
            // Format route like "Shanghai -> Beijing"
            String originCity = task.getOriginStation().getBranchName();
            String destCity = task.getDestinationStation().getBranchName();
            String routeDisplay = originCity + " -> " + destCity;
            
            System.out.println("   Route: " + routeDisplay);
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getVehicle() != null) {
                System.out.println("   Vehicle: " + task.getVehicle().getVehicleId());
            }
            System.out.println();
        }
        
        System.out.print("Please select task (1-" + tasks.size() + "): ");
        String taskChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int taskIndex;
        try {
            taskIndex = Integer.parseInt(taskChoice) - 1;
            if (taskIndex < 0 || taskIndex >= tasks.size()) {
                System.out.println("Invalid task selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        TransportTask selectedTask = tasks.get(taskIndex);
        
        // Display detailed information
        System.out.println("\n=== Transport Task Details ===");
        System.out.println("Task ID: " + selectedTask.getTaskId());
        
        // Format route like "Shanghai -> Beijing"
        String originCity = selectedTask.getOriginStation().getBranchName();
        String destCity = selectedTask.getDestinationStation().getBranchName();
        String routeDisplay = originCity + " -> " + destCity;
        
        System.out.println("Route: " + routeDisplay);
        System.out.println("Route Details: " + selectedTask.getRoute());
        System.out.println("Parcels Loaded: " + selectedTask.getParcels().size() + " items");
        
        // Calculate total weight
        double totalWeight = selectedTask.getParcels().stream()
            .mapToDouble(p -> p.getWaybill().getParcelInfo().getWeight())
            .sum();
        System.out.println("Total Weight: " + String.format("%.2f", totalWeight) + " kg");
        
        System.out.println("Status: " + selectedTask.getStatus().getDescription());
        if (selectedTask.getVehicle() != null) {
            System.out.println("Vehicle: " + selectedTask.getVehicle());
        }
        if (selectedTask.getScheduledDepartureTime() != null) {
            System.out.println("Scheduled Departure: " + selectedTask.getScheduledDepartureTime());
        }
        if (selectedTask.getScheduledArrivalTime() != null) {
            System.out.println("Scheduled Arrival: " + selectedTask.getScheduledArrivalTime());
        }
    }
    
    private static void startTransport(Driver driver) {
        // Get all tasks for this driver
        List<TransportTask> tasks = transportTaskRepository.findByDriverId(driver.getDriverId());
        
        // Filter tasks that are PENDING (not started yet)
        List<TransportTask> pendingTasks = tasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.PENDING)
            .collect(Collectors.toList());
        
        if (pendingTasks.isEmpty()) {
            System.out.println("\nNo pending transport tasks found. All tasks are either in progress or completed.");
            return;
        }
        
        // Display pending tasks for selection
        System.out.println("\n=== Select Task to Start Transport ===");
        for (int i = 0; i < pendingTasks.size(); i++) {
            TransportTask task = pendingTasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            
            // Format route like "Shanghai -> Beijing"
            String originCity = task.getOriginStation().getBranchName();
            String destCity = task.getDestinationStation().getBranchName();
            String routeDisplay = originCity + " -> " + destCity;
            
            System.out.println("   Route: " + routeDisplay);
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getVehicle() != null) {
                System.out.println("   Vehicle: " + task.getVehicle().getVehicleId());
            }
            System.out.println();
        }
        
        System.out.print("Please select task (1-" + pendingTasks.size() + "): ");
        String taskChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int taskIndex;
        try {
            taskIndex = Integer.parseInt(taskChoice) - 1;
            if (taskIndex < 0 || taskIndex >= pendingTasks.size()) {
                System.out.println("Invalid task selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        TransportTask selectedTask = pendingTasks.get(taskIndex);
        
        try {
            selectedTask.startTransport();
            transportTaskRepository.save(selectedTask);
            
            // Update parcel statuses
            for (Parcel parcel : selectedTask.getParcels()) {
                parcelRepository.save(parcel);
            }
            
            System.out.println("\n=== Transport Started Successfully ===");
            System.out.println("Task ID: " + selectedTask.getTaskId());
            System.out.println("Route: " + selectedTask.getOriginStation().getBranchName() + 
                             " -> " + selectedTask.getDestinationStation().getBranchName());
            System.out.println("Parcels: " + selectedTask.getParcels().size() + " items");
            System.out.println("\nStatus updated and synchronized to system administrator and customers.");
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void completeTransport(Driver driver) {
        // Get all tasks for this driver
        List<TransportTask> tasks = transportTaskRepository.findByDriverId(driver.getDriverId());
        
        // Filter only tasks that are IN_PROGRESS (started)
        List<TransportTask> inProgressTasks = tasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS)
            .collect(Collectors.toList());
        
        if (inProgressTasks.isEmpty()) {
            System.out.println("\nNo transport tasks in progress. Please start a transport task first.");
            return;
        }
        
        // Display in-progress tasks for selection
        System.out.println("\n=== Select Task to Complete Transport ===");
        for (int i = 0; i < inProgressTasks.size(); i++) {
            TransportTask task = inProgressTasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            
            // Format route like "Shanghai -> Beijing"
            String originCity = task.getOriginStation().getBranchName();
            String destCity = task.getDestinationStation().getBranchName();
            String routeDisplay = originCity + " -> " + destCity;
            
            System.out.println("   Route: " + routeDisplay);
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getVehicle() != null) {
                System.out.println("   Vehicle: " + task.getVehicle().getVehicleId());
            }
            System.out.println();
        }
        
        System.out.print("Please select task (1-" + inProgressTasks.size() + "): ");
        String taskChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int taskIndex;
        try {
            taskIndex = Integer.parseInt(taskChoice) - 1;
            if (taskIndex < 0 || taskIndex >= inProgressTasks.size()) {
                System.out.println("Invalid task selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        TransportTask selectedTask = inProgressTasks.get(taskIndex);
        
        try {
            selectedTask.completeTransport();
            transportTaskRepository.save(selectedTask);
            
            // Update parcel statuses
            for (Parcel parcel : selectedTask.getParcels()) {
                parcelRepository.save(parcel);
            }
            
            System.out.println("\n=== Transport Completed Successfully ===");
            System.out.println("Task ID: " + selectedTask.getTaskId());
            System.out.println("Arrived at: " + selectedTask.getDestinationStation().getBranchName());
            System.out.println("Parcels: " + selectedTask.getParcels().size() + " items");
            System.out.println("\nStatus updated and synchronized to system administrator and customers.");
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    // ========== Delivery Person Menu ==========
    private static void deliveryPersonMenu() {
        // Display registered delivery person IDs with formatting
        List<String> deliveryPersonIds = userRepository.getAllDeliveryPersonIds();
        System.out.println("\n=== Delivery Person Login ===");
        System.out.println("Registered Delivery Person IDs: " + formatIdList(deliveryPersonIds, defaultDeliveryPersonIdStart, defaultDeliveryPersonIdEnd));
        System.out.print("Please enter your Delivery Person ID (or 'register' to create new account): ");
        String deliveryPersonId = scanner.nextLine().trim();
        System.out.println("========================================");
        
        // Check if user wants to register
        if (deliveryPersonId.equalsIgnoreCase("register")) {
            DeliveryPerson newDeliveryPerson = registerDeliveryPerson();
            if (newDeliveryPerson == null) {
                return; // Registration cancelled or failed
            }
            deliveryPersonId = newDeliveryPerson.getDeliveryPersonId();
        }
        
        // Validate delivery person ID
        Optional<DeliveryPerson> deliveryPersonOpt = userRepository.findDeliveryPersonById(deliveryPersonId);
        if (!deliveryPersonOpt.isPresent()) {
            System.out.println("\n!!! ERROR: Delivery Person ID '" + deliveryPersonId + "' not found.");
            System.out.print("Would you like to register? (yes/no): ");
            String registerChoice = scanner.nextLine().trim();
            if (registerChoice.equalsIgnoreCase("yes") || registerChoice.equalsIgnoreCase("y")) {
                DeliveryPerson newDeliveryPerson = registerDeliveryPerson();
                if (newDeliveryPerson == null) {
                    return; // Registration cancelled or failed
                }
                deliveryPersonId = newDeliveryPerson.getDeliveryPersonId();
                deliveryPersonOpt = userRepository.findDeliveryPersonById(deliveryPersonId);
            } else {
                System.out.println("Please enter a valid Delivery Person ID or register a new account.");
                return;
            }
        }
        
        DeliveryPerson deliveryPerson = deliveryPersonOpt.get();
        System.out.println("\nWelcome, " + deliveryPerson.getName() + " (ID: " + deliveryPerson.getDeliveryPersonId() + ")");
        
        while (true) {
            System.out.println("\n" + formatMenuTitle("Delivery Person Menu"));
            System.out.println("1. View My Delivery Tasks");
            System.out.println("2. View Task Details");
            System.out.println("3. Start Delivery");
            System.out.println("4. Complete Delivery");
            System.out.println("5. Record Delivery Exception");
            System.out.println("0. Back to Main Menu");
            System.out.print("Please select (0-5): ");
            
            String choice = scanner.nextLine().trim();
            System.out.println("========================================");
            
            switch (choice) {
                case "1":
                    viewDeliveryPersonTasks(deliveryPerson);
                    break;
                case "2":
                    viewDeliveryTaskDetails(deliveryPerson);
                    break;
                case "3":
                    startDelivery(deliveryPerson);
                    break;
                case "4":
                    completeDelivery(deliveryPerson);
                    break;
                case "5":
                    recordDeliveryException(deliveryPerson);
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    
    private static void viewDeliveryPersonTasks(DeliveryPerson deliveryPerson) {
        System.out.println("\n=== My Delivery Tasks ===");
        List<DeliveryTask> tasks = deliveryTaskRepository.findByDeliveryPersonId(deliveryPerson.getDeliveryPersonId());
        
        // Filter non-completed tasks
        List<DeliveryTask> activeTasks = tasks.stream()
            .filter(t -> t.getStatus() != TaskStatus.COMPLETED)
            .collect(Collectors.toList());
        
        if (activeTasks.isEmpty()) {
            System.out.println("No delivery tasks found.");
            return;
        }
        
        System.out.println("Total Tasks: " + activeTasks.size() + "\n");
        
        for (int i = 0; i < activeTasks.size(); i++) {
            DeliveryTask task = activeTasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            System.out.println("   Delivery Area: " + task.getDeliveryArea());
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getDeliveryRoute() != null) {
                System.out.println("   Route: " + task.getDeliveryRoute());
            }
            System.out.println();
        }
    }
    
    private static void viewDeliveryTaskDetails(DeliveryPerson deliveryPerson) {
        // Get all tasks for this delivery person
        List<DeliveryTask> tasks = deliveryTaskRepository.findByDeliveryPersonId(deliveryPerson.getDeliveryPersonId());
        
        if (tasks.isEmpty()) {
            System.out.println("\nNo delivery tasks found for you.");
            return;
        }
        
        // Display tasks for selection
        System.out.println("\n=== Select Task to View Details ===");
        for (int i = 0; i < tasks.size(); i++) {
            DeliveryTask task = tasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            System.out.println("   Delivery Area: " + task.getDeliveryArea());
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getDeliveryRoute() != null) {
                System.out.println("   Route: " + task.getDeliveryRoute());
            }
            System.out.println();
        }
        
        System.out.print("Please select task (1-" + tasks.size() + "): ");
        String taskChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int taskIndex;
        try {
            taskIndex = Integer.parseInt(taskChoice) - 1;
            if (taskIndex < 0 || taskIndex >= tasks.size()) {
                System.out.println("Invalid task selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        DeliveryTask selectedTask = tasks.get(taskIndex);
        
        // Display detailed information
        System.out.println("\n=== Delivery Task Details ===");
        System.out.println("Task ID: " + selectedTask.getTaskId());
        System.out.println("Delivery Area: " + selectedTask.getDeliveryArea());
        System.out.println("Status: " + selectedTask.getStatus().getDescription());
        if (selectedTask.getDeliveryRoute() != null) {
            System.out.println("Delivery Route: " + selectedTask.getDeliveryRoute());
        }
        
        System.out.println("\nParcels List (" + selectedTask.getParcels().size() + " items):");
        for (int i = 0; i < selectedTask.getParcels().size(); i++) {
            Parcel parcel = selectedTask.getParcels().get(i);
            System.out.println("\n  " + (i + 1) + ". Parcel ID: " + parcel.getParcelId());
            System.out.println("     Waybill Number: " + parcel.getWaybill().getWaybillNumber());
            System.out.println("     Status: " + parcel.getCurrentStatus().getDescription());
            System.out.println("     Receiver Name: " + parcel.getWaybill().getReceiver().getName());
            System.out.println("     Receiver Phone: " + parcel.getWaybill().getReceiver().getPhone());
            System.out.println("     Receiver Address: " + parcel.getWaybill().getReceiver().getAddress().getFullAddress());
        }
    }
    
    private static void startDelivery(DeliveryPerson deliveryPerson) {
        // Get all tasks for this delivery person
        List<DeliveryTask> tasks = deliveryTaskRepository.findByDeliveryPersonId(deliveryPerson.getDeliveryPersonId());
        
        // Filter tasks that are PENDING (not started yet)
        List<DeliveryTask> pendingTasks = tasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.PENDING)
            .collect(Collectors.toList());
        
        if (pendingTasks.isEmpty()) {
            System.out.println("\nNo pending delivery tasks found. All tasks are either in progress or completed.");
            return;
        }
        
        // Display pending tasks for selection
        System.out.println("\n=== Select Task to Start Delivery ===");
        for (int i = 0; i < pendingTasks.size(); i++) {
            DeliveryTask task = pendingTasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            System.out.println("   Delivery Area: " + task.getDeliveryArea());
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getDeliveryRoute() != null) {
                System.out.println("   Route: " + task.getDeliveryRoute());
            }
            System.out.println();
        }
        
        System.out.print("Please select task (1-" + pendingTasks.size() + "): ");
        String taskChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int taskIndex;
        try {
            taskIndex = Integer.parseInt(taskChoice) - 1;
            if (taskIndex < 0 || taskIndex >= pendingTasks.size()) {
                System.out.println("Invalid task selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        DeliveryTask selectedTask = pendingTasks.get(taskIndex);
        
        try {
            selectedTask.startDelivery();
            deliveryTaskRepository.save(selectedTask);
            
            // Update parcel statuses
            for (Parcel parcel : selectedTask.getParcels()) {
                parcelRepository.save(parcel);
            }
            
            System.out.println("\n=== Delivery Started Successfully ===");
            System.out.println("Task ID: " + selectedTask.getTaskId());
            System.out.println("Delivery Area: " + selectedTask.getDeliveryArea());
            System.out.println("Parcels: " + selectedTask.getParcels().size() + " items");
            System.out.println("\nStatus updated and synchronized to system administrator and customers.");
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void completeDelivery(DeliveryPerson deliveryPerson) {
        // Get all tasks for this delivery person
        List<DeliveryTask> tasks = deliveryTaskRepository.findByDeliveryPersonId(deliveryPerson.getDeliveryPersonId());
        
        // Filter only tasks that are IN_PROGRESS (started)
        List<DeliveryTask> inProgressTasks = tasks.stream()
            .filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS)
            .collect(Collectors.toList());
        
        if (inProgressTasks.isEmpty()) {
            System.out.println("\nNo delivery tasks in progress. Please start a delivery task first.");
            return;
        }
        
        // Display in-progress tasks for selection
        System.out.println("\n=== Select Task to Complete Delivery ===");
        for (int i = 0; i < inProgressTasks.size(); i++) {
            DeliveryTask task = inProgressTasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            System.out.println("   Delivery Area: " + task.getDeliveryArea());
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            if (task.getDeliveryRoute() != null) {
                System.out.println("   Route: " + task.getDeliveryRoute());
            }
            System.out.println();
        }
        
        System.out.print("Please select task (1-" + inProgressTasks.size() + "): ");
        String taskChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int taskIndex;
        try {
            taskIndex = Integer.parseInt(taskChoice) - 1;
            if (taskIndex < 0 || taskIndex >= inProgressTasks.size()) {
                System.out.println("Invalid task selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        DeliveryTask selectedTask = inProgressTasks.get(taskIndex);
        
        // Complete delivery for all parcels in the task
        try {
            // Complete all parcels in the task
            List<Parcel> parcels = selectedTask.getParcels();
            for (Parcel parcel : parcels) {
                // Use a default signature or generate one
                String signature = "Delivered by " + deliveryPerson.getName();
                selectedTask.completeDelivery(parcel, signature);
                parcelRepository.save(parcel);
            }
            
            deliveryTaskRepository.save(selectedTask);
            
            System.out.println("\n=== Delivery Completed Successfully ===");
            System.out.println("Task ID: " + selectedTask.getTaskId());
            System.out.println("Delivery Area: " + selectedTask.getDeliveryArea());
            System.out.println("Parcels Delivered: " + parcels.size() + " items");
            
            if (selectedTask.getStatus() == TaskStatus.COMPLETED) {
                System.out.println("\nAll parcels in this task have been delivered.");
            }
            
            System.out.println("\nStatus updated and synchronized to system administrator and customers.");
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static void recordDeliveryException(DeliveryPerson deliveryPerson) {
        // Get all active tasks for this delivery person
        List<DeliveryTask> tasks = deliveryTaskRepository.findByDeliveryPersonId(deliveryPerson.getDeliveryPersonId());
        
        // Filter non-completed tasks
        List<DeliveryTask> activeTasks = tasks.stream()
            .filter(t -> t.getStatus() != TaskStatus.COMPLETED)
            .collect(Collectors.toList());
        
        if (activeTasks.isEmpty()) {
            System.out.println("\nNo active delivery tasks found. Cannot record exception.");
            return;
        }
        
        // Display tasks for selection
        System.out.println("\n=== Select Task to Record Exception ===");
        for (int i = 0; i < activeTasks.size(); i++) {
            DeliveryTask task = activeTasks.get(i);
            System.out.println((i + 1) + ". Task ID: " + task.getTaskId());
            System.out.println("   Delivery Area: " + task.getDeliveryArea());
            System.out.println("   Parcels: " + task.getParcels().size() + " items");
            System.out.println("   Status: " + task.getStatus().getDescription());
            System.out.println();
        }
        
        System.out.print("Please select task (1-" + activeTasks.size() + "): ");
        String taskChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int taskIndex;
        try {
            taskIndex = Integer.parseInt(taskChoice) - 1;
            if (taskIndex < 0 || taskIndex >= activeTasks.size()) {
                System.out.println("Invalid task selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        DeliveryTask selectedTask = activeTasks.get(taskIndex);
        
        // Display parcels in the selected task
        List<Parcel> parcels = selectedTask.getParcels();
        if (parcels.isEmpty()) {
            System.out.println("No parcels in this task.");
            return;
        }
        
        System.out.println("\n=== Select Parcel to Record Exception ===");
        System.out.println("Task: " + selectedTask.getTaskId() + " (" + selectedTask.getDeliveryArea() + ")");
        System.out.println();
        
        for (int i = 0; i < parcels.size(); i++) {
            Parcel parcel = parcels.get(i);
            System.out.println((i + 1) + ". Parcel ID: " + parcel.getParcelId());
            System.out.println("   Waybill Number: " + parcel.getWaybill().getWaybillNumber());
            System.out.println("   Status: " + parcel.getCurrentStatus().getDescription());
            System.out.println("   Receiver: " + parcel.getWaybill().getReceiver().getName() + 
                             " (" + parcel.getWaybill().getReceiver().getPhone() + ")");
            System.out.println("   Address: " + parcel.getWaybill().getReceiver().getAddress().getFullAddress());
            System.out.println();
        }
        
        System.out.print("Please select parcel (1-" + parcels.size() + "): ");
        String parcelChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        int parcelIndex;
        try {
            parcelIndex = Integer.parseInt(parcelChoice) - 1;
            if (parcelIndex < 0 || parcelIndex >= parcels.size()) {
                System.out.println("Invalid parcel selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
            return;
        }
        
        Parcel selectedParcel = parcels.get(parcelIndex);
        
        // Select exception type
        System.out.println("\n=== Select Exception Type ===");
        System.out.println("1. Recipient Not Home");
        System.out.println("2. Address Error");
        System.out.println("3. Package Damaged");
        System.out.print("Please select (1-3): ");
        String exceptionChoice = scanner.nextLine().trim();
        System.out.println("========================================");
        
        ExceptionHandlingService.DeliveryExceptionType exceptionType;
        switch (exceptionChoice) {
            case "1":
                exceptionType = ExceptionHandlingService.DeliveryExceptionType.RECIPIENT_NOT_HOME;
                break;
            case "2":
                exceptionType = ExceptionHandlingService.DeliveryExceptionType.ADDRESS_ERROR;
                break;
            case "3":
                exceptionType = ExceptionHandlingService.DeliveryExceptionType.PACKAGE_DAMAGED;
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }
        
        System.out.print("\nEnter Exception Reason: ");
        String reason = scanner.nextLine().trim();
        
        // Record the exception
        try {
            selectedTask.recordException(selectedParcel, ExceptionType.DELIVERY_EXCEPTION, reason);
            exceptionHandlingService.handleDeliveryException(selectedParcel, exceptionType, reason);
            deliveryTaskRepository.save(selectedTask);
            parcelRepository.save(selectedParcel);
            
            System.out.println("\n=== Exception Recorded Successfully ===");
            System.out.println("Task ID: " + selectedTask.getTaskId());
            System.out.println("Parcel ID: " + selectedParcel.getParcelId());
            System.out.println("Waybill Number: " + selectedParcel.getWaybill().getWaybillNumber());
            System.out.println("Exception Type: " + exceptionType.getDescription());
            System.out.println("Reason: " + reason);
            
            // Get suggested solution
            String solution = getDeliveryExceptionSolution(exceptionType);
            System.out.println("\nSuggested Solution: " + solution);
            System.out.println("\nStatus updated and synchronized to system administrator and customers.");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private static String getDeliveryExceptionSolution(ExceptionHandlingService.DeliveryExceptionType exceptionType) {
        switch (exceptionType) {
            case RECIPIENT_NOT_HOME:
                return "Schedule second delivery";
            case ADDRESS_ERROR:
                return "Contact customer to confirm address";
            case PACKAGE_DAMAGED:
                return "Contact customer, may need to return package";
            default:
                return "Review and handle according to specific situation";
        }
    }
    
    // ========== Registration Methods ==========
    
    private static Customer registerCustomer() {
        System.out.println("\n=== Customer Registration ===");
        System.out.print("Enter Customer ID: ");
        String customerId = scanner.nextLine().trim();
        
        // Check if ID already exists
        if (userRepository.findCustomerById(customerId).isPresent()) {
            System.out.println("!!! ERROR: Customer ID '" + customerId + "' already exists.");
            System.out.print("Would you like to login instead? (yes/no): ");
            String loginChoice = scanner.nextLine().trim();
            if (loginChoice.equalsIgnoreCase("yes") || loginChoice.equalsIgnoreCase("y")) {
                return userRepository.findCustomerById(customerId).orElse(null);
            }
            return null;
        }
        
        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine().trim();
        
        Customer customer = new Customer(customerId, name, phone, "");
        userRepository.saveCustomer(customer);
        
        System.out.println("\n=== Registration Successful ===");
        System.out.println("Customer ID: " + customerId);
        System.out.println("Name: " + name);
        System.out.println("You can now login with your Customer ID.");
        
        return customer;
    }
    
    private static Driver registerDriver() {
        System.out.println("\n=== Driver Registration ===");
        System.out.print("Enter Driver ID: ");
        String driverId = scanner.nextLine().trim();
        
        // Check if ID already exists
        if (userRepository.findDriverById(driverId).isPresent()) {
            System.out.println("!!! ERROR: Driver ID '" + driverId + "' already exists.");
            System.out.print("Would you like to login instead? (yes/no): ");
            String loginChoice = scanner.nextLine().trim();
            if (loginChoice.equalsIgnoreCase("yes") || loginChoice.equalsIgnoreCase("y")) {
                return userRepository.findDriverById(driverId).orElse(null);
            }
            return null;
        }
        
        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Enter License Number: ");
        String licenseNumber = scanner.nextLine().trim();
        
        Driver driver = new Driver(driverId, name, phone, licenseNumber);
        userRepository.saveDriver(driver);
        
        System.out.println("\n=== Registration Successful ===");
        System.out.println("Driver ID: " + driverId);
        System.out.println("Name: " + name);
        System.out.println("License Number: " + licenseNumber);
        System.out.println("You can now login with your Driver ID.");
        
        return driver;
    }
    
    private static DeliveryPerson registerDeliveryPerson() {
        System.out.println("\n=== Delivery Person Registration ===");
        System.out.print("Enter Delivery Person ID: ");
        String deliveryPersonId = scanner.nextLine().trim();
        
        // Check if ID already exists
        if (userRepository.findDeliveryPersonById(deliveryPersonId).isPresent()) {
            System.out.println("!!! ERROR: Delivery Person ID '" + deliveryPersonId + "' already exists.");
            System.out.print("Would you like to login instead? (yes/no): ");
            String loginChoice = scanner.nextLine().trim();
            if (loginChoice.equalsIgnoreCase("yes") || loginChoice.equalsIgnoreCase("y")) {
                return userRepository.findDeliveryPersonById(deliveryPersonId).orElse(null);
            }
            return null;
        }
        
        System.out.print("Enter Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Phone: ");
        String phone = scanner.nextLine().trim();
        
        // Select assigned branch
        List<Branch> branches = branchRepository.findAll();
        if (branches.isEmpty()) {
            System.out.println("!!! ERROR: No branches available. Cannot register delivery person.");
            return null;
        }
        
        System.out.println("\nAvailable Branches:");
        for (int i = 0; i < branches.size(); i++) {
            System.out.println((i + 1) + ". " + branches.get(i).getBranchName());
        }
        System.out.print("Select assigned branch (1-" + branches.size() + "): ");
        int branchIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        if (branchIndex < 0 || branchIndex >= branches.size()) {
            System.out.println("Invalid branch selection.");
            return null;
        }
        Branch assignedBranch = branches.get(branchIndex);
        
        DeliveryPerson deliveryPerson = new DeliveryPerson(deliveryPersonId, name, phone, assignedBranch);
        userRepository.saveDeliveryPerson(deliveryPerson);
        
        System.out.println("\n=== Registration Successful ===");
        System.out.println("Delivery Person ID: " + deliveryPersonId);
        System.out.println("Name: " + name);
        System.out.println("Assigned Branch: " + assignedBranch.getBranchName());
        System.out.println("You can now login with your Delivery Person ID.");
        
        return deliveryPerson;
    }
    
    /**
     * Format ID list for display: show default IDs as range (start-end), 
     * and show all custom registered IDs individually
     */
    private static String formatIdList(List<String> allIds, String defaultStart, String defaultEnd) {
        if (allIds.isEmpty()) {
            return "None";
        }
        
        // Sort IDs for consistent display
        List<String> sortedIds = new ArrayList<>(allIds);
        sortedIds.sort(String::compareTo);
        
        List<String> defaultIds = new ArrayList<>();
        List<String> customIds = new ArrayList<>();
        
        // Separate default IDs and custom IDs
        // Only include IDs that are within the default range AND match the default ID pattern
        for (String id : sortedIds) {
            boolean isInDefaultRange = false;
            if (defaultStart != null && defaultEnd != null) {
                // Check if ID matches the pattern of default IDs (same prefix and length)
                if (defaultStart.length() == id.length() && defaultStart.length() > 0) {
                    char defaultPrefix = defaultStart.charAt(0);
                    if (id.charAt(0) == defaultPrefix) {
                        // For IDs with same prefix and length, use numeric comparison
                        try {
                            // Extract numeric part (everything after the first character)
                            int idNum = Integer.parseInt(id.substring(1));
                            int startNum = Integer.parseInt(defaultStart.substring(1));
                            int endNum = Integer.parseInt(defaultEnd.substring(1));
                            
                            if (idNum >= startNum && idNum <= endNum) {
                                isInDefaultRange = true;
                            }
                        } catch (NumberFormatException e) {
                            // If numeric parsing fails, fall back to string comparison
                            int compareToStart = id.compareTo(defaultStart);
                            int compareToEnd = id.compareTo(defaultEnd);
                            if (compareToStart >= 0 && compareToEnd <= 0) {
                                isInDefaultRange = true;
                            }
                        }
                    }
                } else {
                    // For different formats, use string comparison
                    int compareToStart = id.compareTo(defaultStart);
                    int compareToEnd = id.compareTo(defaultEnd);
                    if (compareToStart >= 0 && compareToEnd <= 0) {
                        isInDefaultRange = true;
                    }
                }
            }
            
            if (isInDefaultRange) {
                defaultIds.add(id);
            } else {
                customIds.add(id);
            }
        }
        
        List<String> displayParts = new ArrayList<>();
        
        // Format default IDs as range
        if (!defaultIds.isEmpty()) {
            if (defaultIds.size() == 1) {
                displayParts.add(defaultIds.get(0));
            } else {
                // Show as range: first ID to last ID
                displayParts.add(defaultIds.get(0) + "-" + defaultIds.get(defaultIds.size() - 1));
            }
        }
        
        // Add all custom IDs individually
        if (!customIds.isEmpty()) {
            displayParts.addAll(customIds);
        }
        
        return String.join(", ", displayParts);
    }
}

