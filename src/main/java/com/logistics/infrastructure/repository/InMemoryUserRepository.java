package com.logistics.infrastructure.repository;

import com.logistics.domain.model.Customer;
import com.logistics.domain.model.Driver;
import com.logistics.domain.model.DeliveryPerson;
import com.logistics.domain.model.SystemAdministrator;
import com.logistics.domain.repository.UserRepository;

import java.util.*;

/**
 * 内存实现的用户仓库
 */
public class InMemoryUserRepository implements UserRepository {
    // Customer storage
    private final Map<String, Customer> customers = new HashMap<>();
    
    // Driver storage
    private final Map<String, Driver> drivers = new HashMap<>();
    
    // DeliveryPerson storage
    private final Map<String, DeliveryPerson> deliveryPersons = new HashMap<>();
    
    // SystemAdministrator storage
    private final Map<String, SystemAdministrator> systemAdministrators = new HashMap<>();
    
    // ========== Customer Operations ==========
    @Override
    public void saveCustomer(Customer customer) {
        customers.put(customer.getCustomerId(), customer);
    }
    
    @Override
    public Optional<Customer> findCustomerById(String customerId) {
        return Optional.ofNullable(customers.get(customerId));
    }
    
    @Override
    public List<Customer> findAllCustomers() {
        return new ArrayList<>(customers.values());
    }
    
    @Override
    public List<String> getAllCustomerIds() {
        return new ArrayList<>(customers.keySet());
    }
    
    // ========== Driver Operations ==========
    @Override
    public void saveDriver(Driver driver) {
        drivers.put(driver.getDriverId(), driver);
    }
    
    @Override
    public Optional<Driver> findDriverById(String driverId) {
        return Optional.ofNullable(drivers.get(driverId));
    }
    
    @Override
    public List<Driver> findAllDrivers() {
        return new ArrayList<>(drivers.values());
    }
    
    @Override
    public List<String> getAllDriverIds() {
        return new ArrayList<>(drivers.keySet());
    }
    
    // ========== DeliveryPerson Operations ==========
    @Override
    public void saveDeliveryPerson(DeliveryPerson deliveryPerson) {
        deliveryPersons.put(deliveryPerson.getDeliveryPersonId(), deliveryPerson);
    }
    
    @Override
    public Optional<DeliveryPerson> findDeliveryPersonById(String deliveryPersonId) {
        return Optional.ofNullable(deliveryPersons.get(deliveryPersonId));
    }
    
    @Override
    public List<DeliveryPerson> findAllDeliveryPersons() {
        return new ArrayList<>(deliveryPersons.values());
    }
    
    @Override
    public List<String> getAllDeliveryPersonIds() {
        return new ArrayList<>(deliveryPersons.keySet());
    }
    
    // ========== SystemAdministrator Operations ==========
    @Override
    public void saveSystemAdministrator(SystemAdministrator administrator) {
        systemAdministrators.put(administrator.getAdministratorId(), administrator);
    }
    
    @Override
    public Optional<SystemAdministrator> findSystemAdministratorById(String administratorId) {
        return Optional.ofNullable(systemAdministrators.get(administratorId));
    }
    
    @Override
    public List<SystemAdministrator> findAllSystemAdministrators() {
        return new ArrayList<>(systemAdministrators.values());
    }
    
    @Override
    public List<String> getAllSystemAdministratorIds() {
        return new ArrayList<>(systemAdministrators.keySet());
    }
}

