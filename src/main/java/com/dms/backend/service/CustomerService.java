package com.dms.backend.service;

import com.dms.backend.dto.AssignCustomerRequest;
import com.dms.backend.dto.CreateCustomerRequest;
import com.dms.backend.dto.CustomerFilterRequest;
import com.dms.backend.dto.CustomerResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateCustomerRequest;

/**
 * Contract for customer-domain operations.
 */
public interface CustomerService {

    CustomerResponse createCustomer(CreateCustomerRequest request);

    CustomerResponse updateCustomer(Long customerId, UpdateCustomerRequest request);

    CustomerResponse assignCustomer(Long customerId, AssignCustomerRequest request);

    CustomerResponse findCustomerById(Long customerId);

    PagedResponse<CustomerResponse> searchCustomers(CustomerFilterRequest request);

    void softDeleteCustomer(Long customerId);
}
