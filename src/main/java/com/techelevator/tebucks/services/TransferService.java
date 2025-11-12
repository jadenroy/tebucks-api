package com.techelevator.tebucks.services;

import com.techelevator.tebucks.model.NewTransferDto;
import com.techelevator.tebucks.model.Transfer;
import com.techelevator.tebucks.model.TransferStatusUpdateDto;
import com.techelevator.tebucks.security.UserModelDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import static org.springframework.http.MediaType.APPLICATION_JSON;

public class TransferService {
    public static String API_BASE_URL = "https://tebucks.netlify.app/api/transfers";
    private RestClient restClient = RestClient.create(API_BASE_URL);
//    private final Logger log = LoggerFactory.getLogger(TransferService.class);

    public Transfer getTransferById(int id) {
        return restClient.get().uri("/{id}", id).retrieve().body(Transfer.class);
    }

    public Transfer add(NewTransferDto newTransferDto) {
        Transfer returnedTransfer = null;
        try {
            returnedTransfer = restClient.post()
                    .contentType(APPLICATION_JSON)
                    .body(newTransferDto)
                    .retrieve()
                    .body(Transfer.class);
        }
        catch (RestClientResponseException e) {
//            BasicLogger.log(e.getStatusCode().value() + " : " + e.getStatusText());
        }
        catch (ResourceAccessException e) {
//            BasicLogger.log(e.getMessage());
        }
        return returnedTransfer;
    }

    public Transfer updateStatus(int transferId, TransferStatusUpdateDto transferStatusUpdateDto) {
        Transfer returnedTransfer = null;
        try {
            returnedTransfer = restClient.put()
                    .uri("/" + transferId + "/status")
                    .contentType(APPLICATION_JSON)
                    .body(transferStatusUpdateDto)
                    .retrieve()
                    .body(Transfer.class);
        }
        catch (RestClientResponseException e) {
            //
        }
        catch (ResourceAccessException e) {
            //
        }

        return returnedTransfer;
    }
}
