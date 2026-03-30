package com.dms.backend.service;

import com.dms.backend.dto.ChangeDealerStatusRequest;
import com.dms.backend.dto.CreateDealerRequest;
import com.dms.backend.dto.DealerFilterRequest;
import com.dms.backend.dto.DealerResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateDealerRequest;

/**
 * Contract for dealer-domain operations.
 */
public interface DealerService {

    DealerResponse createDealer(CreateDealerRequest request);

    DealerResponse updateDealer(Long dealerId, UpdateDealerRequest request);

    DealerResponse changeDealerStatus(Long dealerId, ChangeDealerStatusRequest request);

    void softDeleteDealer(Long dealerId);

    DealerResponse findById(Long dealerId);

    PagedResponse<DealerResponse> listDealers(DealerFilterRequest request);
}
