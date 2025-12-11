package com.logistics.domain.repository;

import com.logistics.domain.model.Customer;
import com.logistics.domain.model.Driver;
import com.logistics.domain.model.DeliveryPerson;
import com.logistics.domain.model.SystemAdministrator;

import java.util.List;
import java.util.Optional;

/**
 * 用户仓库接口
 */
public interface UserRepository {
    // Customer operations
    void saveCustomer(Customer customer);
    Optional<Customer> findCustomerById(String customerId);
    List<Customer> findAllCustomers();
    List<String> getAllCustomerIds();
    
    // Driver operations
    void saveDriver(Driver driver);
    Optional<Driver> findDriverById(String driverId);
    List<Driver> findAllDrivers();
    List<String> getAllDriverIds();
    
    // DeliveryPerson operations
    void saveDeliveryPerson(DeliveryPerson deliveryPerson);
    Optional<DeliveryPerson> findDeliveryPersonById(String deliveryPersonId);
    List<DeliveryPerson> findAllDeliveryPersons();
    List<String> getAllDeliveryPersonIds();
    
    // SystemAdministrator operations
    void saveSystemAdministrator(SystemAdministrator administrator);
    Optional<SystemAdministrator> findSystemAdministratorById(String administratorId);
    List<SystemAdministrator> findAllSystemAdministrators();
    List<String> getAllSystemAdministratorIds();
}

