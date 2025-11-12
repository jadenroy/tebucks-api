package com.techelevator.tebucks.services;

import com.techelevator.tebucks.model.Transfer;
import com.techelevator.tebucks.model.User;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UserService {
    public static String API_BASE_URL = "https://tebucks.netlify.app/api/users";
    private RestClient restClient = RestClient.create(API_BASE_URL);
//    private final Logger log = LoggerFactory.getLogger(TransferService.class);

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        try {
            User[] userArray = restClient.get().uri("").retrieve().body(User[].class);
            users = Arrays.asList(userArray);
        }
        catch (RestClientResponseException e) {
            //
        }
        return users;
    }
}
