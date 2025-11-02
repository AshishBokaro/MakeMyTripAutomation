package com.flight.steps_definitions;

import com.flight.model.Booking;
import com.flight.model.Flight;
import com.flight.service.BookingService;
import com.flight.service.FlightService;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;

public class flight_bookingSteps {

        private FlightService flightService;
        private BookingService bookingService;
        private Flight flight;
        private List<Booking> bookings = new ArrayList<>();
        private int originalSeats;

        @Given("there is a flight from {string} to {string}")
        public void there_is_a_flight_from_to(String from, String to) {
            flightService = new FlightService();
            bookingService = new BookingService(flightService);
            String flightId = "FL" + (System.currentTimeMillis() % 10000);
            LocalDateTime dep = LocalDateTime.now().plusDays(1);
            LocalDateTime arr = dep.plusHours(5);
            int seats = 100;
            double price = 200.0;
            flight = new Flight(flightId, from, to, dep, arr, seats, price);
            flightService.addFlight(flight);
            originalSeats = flight.getAvailableSeats();
            assertNotNull(flight);
        }

        @When("I search flights from {string} to {string}")
        public void i_search_flights_from_to(String from, String to) {
            // simple sanity check - flight created in Given should match
            assertEquals(flight.getOrigin(), from);
            assertEquals(flight.getDestination(), to);
        }

        @When("I book a flight with {string} passengers")
        public void i_book_a_flight_with_passengers(String with) {
            int passengers = Integer.parseInt(with);
            bookings.clear();
            for (int i = 1; i <= passengers; i++) {
                Booking b = bookingService.createBooking(flight.getFlightNumber(), "Passenger" + i, "P00" + i);
                bookings.add(b);
            }
        }

        @Then("I should have {string} bookings and the flight seats should be reduced by {string}")
        public void i_should_have_bookings_and_seats_reduced(String with, String reduced) {
            int expected = Integer.parseInt(with);
            assertEquals(bookings.size(), expected);
            int expectedSeats = originalSeats - Integer.parseInt(reduced);
            assertEquals(flight.getAvailableSeats(), expectedSeats);
        }
    }

