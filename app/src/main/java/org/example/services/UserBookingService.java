package org.example.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entities.Ticket;
import org.example.entities.Train;
import org.example.entities.User;
import org.example.util.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date; // Import Date
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.UUID; // Import UUID

public class UserBookingService{

    private final ObjectMapper objectMapper = new ObjectMapper();

    private List<User> userList;

    private User user;

    private final String USER_FILE_PATH = "app/src/main/java/org/example/localDb/users.json";

    public UserBookingService(User user) throws IOException {
        this.user = user;
        loadUserListFromFile();
    }

    public UserBookingService() throws IOException {
        loadUserListFromFile();
    }

    private void loadUserListFromFile() throws IOException {
        userList = objectMapper.readValue(new File(USER_FILE_PATH), new TypeReference<List<User>>() {});
    }

    public Boolean loginUser(){
        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();

        // FIX: If found, update 'this.user' to the one from the DB so we have their ID and tickets
        if (foundUser.isPresent()) {
            this.user = foundUser.get();
            return true;
        }
        return false;
    }

    public Boolean signUp(User user1){
        try{
            userList.add(user1);
            saveUserListToFile();
            return Boolean.TRUE;
        }catch (IOException ex){
            return Boolean.FALSE;
        }
    }

    private void saveUserListToFile() throws IOException {
        File usersFile = new File(USER_FILE_PATH);
        objectMapper.writeValue(usersFile, userList);
    }

    public void fetchBooking(){
        // Since we fixed loginUser, 'this.user' is now the correct object with tickets
        if (user.getTicketsBooked() != null) {
            user.printTickets();
        }
    }

    public Boolean cancelBooking(String ticketId){
        // ... (Keep your existing cancellation logic here if needed)
        // For brevity, ensuring the main fix is highlighted
        if (ticketId == null || ticketId.isEmpty()) return Boolean.FALSE;
        boolean removed = user.getTicketsBooked().removeIf(ticket -> ticket.getTicketId().equals(ticketId));
        if (removed) {
            try {
                saveUserListToFile(); // FIX: Save changes to file
                return Boolean.TRUE;
            } catch (IOException e) {
                return Boolean.FALSE;
            }
        }
        return Boolean.FALSE;
    }

    public List<Train> getTrains(String source, String destination){
        try{
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        }catch(IOException ex){
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train train){
        return train.getSeats();
    }

    // FIX: Updated to accept source and destination so we can create a valid Ticket
    public Boolean bookTrainSeat(Train train, int row, int seat, String source, String destination) {
        try{
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    // 1. Mark seat as taken
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);

                    // 2. Create the Ticket (The missing part!)
                    Ticket ticket = new Ticket();
                    ticket.setTicketId(UUID.randomUUID().toString());
                    ticket.setUserId(user.getUserId());
                    ticket.setTrain(train);
                    ticket.setSource(source);
                    ticket.setDestination(destination);
                    ticket.setDateOfTravel(new Date()); // Assuming travel is today for simplicity

                    // 3. Add Ticket to User and Save
                    if (user.getTicketsBooked() == null) {
                        user.setTicketsBooked(new ArrayList<>());
                    }
                    user.getTicketsBooked().add(ticket);
                    saveUserListToFile(); // Critical: Write update to JSON

                    return true;
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }catch (IOException ex){
            return Boolean.FALSE;
        }
    }
}