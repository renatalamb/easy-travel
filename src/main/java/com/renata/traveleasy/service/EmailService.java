package com.renata.traveleasy.service;

import com.renata.traveleasy.entity.Booking;
import com.renata.traveleasy.entity.CarBooking;
import com.renata.traveleasy.entity.FlightBooking;
import com.renata.traveleasy.entity.HotelBooking;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private final JavaMailSender emailSender;

    public EmailService(JavaMailSender emailSender) {
        this.emailSender = emailSender;
    }

    public void sendRegistrationSuccessEmail(String userEmail, String userName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Bem-vindo à TravelEasy!");
        message.setText("Olá " + userName + ",\n\nO seu registo na plataforma TravelEasy foi concluído com sucesso. Já pode começar a planear as suas próximas viagens!\n\nCom os melhores cumprimentos,\nA Equipa TravelEasy");
        emailSender.send(message);
    }

    public void sendBookingConfirmationEmail(String userEmail, Booking booking) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Pagamento Confirmado: A sua reserva TravelEasy #" + booking.getBookingReferenceApi());

        // Build the email body
        StringBuilder textBuilder = new StringBuilder();
        textBuilder.append("Olá,\n\nO seu pagamento foi processado com sucesso! A sua reserva está confirmada.\n\n");
        textBuilder.append("--- RESUMO DA TRANSAÇÃO ---\n");
        textBuilder.append("Referência da Reserva: ").append(booking.getBookingReferenceApi()).append("\n");
        textBuilder.append("Valor Total Pago: ").append(booking.getTotalPrice()).append(" ").append(booking.getCurrency()).append("\n");
        textBuilder.append("Data da Transação: ").append(booking.getBookingDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");

        // Add specific details for each reservation type
        if (booking instanceof FlightBooking flight) { // Usar o pattern matching do Java
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

            textBuilder.append("--- VOO DE IDA ---\n");
            textBuilder.append("Origem: ").append(flight.getOrigin()).append("\n");
            textBuilder.append("Destino: ").append(flight.getDestination()).append("\n");
            textBuilder.append("Companhia Aérea: ").append(flight.getAirline()).append(" (Voo ").append(flight.getFlightNumber()).append(")\n");
            if (flight.getDepartureTime() != null) {
                textBuilder.append("Partida: ").append(flight.getDepartureTime().format(formatter)).append("\n");
            }
            if (flight.getArrivalTime() != null) {
                textBuilder.append("Chegada: ").append(flight.getArrivalTime().format(formatter)).append("\n");
            }

            if (flight.getReturnDepartureTime() != null) {
                textBuilder.append("\n--- VOO DE VOLTA ---\n");
                textBuilder.append("Origem: ").append(flight.getReturnOrigin()).append("\n");
                textBuilder.append("Destino: ").append(flight.getReturnDestination()).append("\n");
                textBuilder.append("Companhia Aérea: ").append(flight.getReturnAirline()).append(" (Voo ").append(flight.getReturnFlightNumber()).append(")\n");
                textBuilder.append("Partida: ").append(flight.getReturnDepartureTime().format(formatter)).append("\n");
                textBuilder.append("Chegada: ").append(flight.getReturnArrivalTime().format(formatter)).append("\n");
            }
        } else if (booking instanceof HotelBooking) {
            HotelBooking hotel = (HotelBooking) booking;
            textBuilder.append("Hotel: ").append(hotel.getHotelName()).append("\n");
            textBuilder.append("Localização: ").append(hotel.getCityCode()).append("\n");
            textBuilder.append("Check-in: ").append(hotel.getCheckInDate()).append("\n");
            textBuilder.append("Check-out: ").append(hotel.getCheckOutDate()).append("\n");
        } else if (booking instanceof CarBooking) {
            CarBooking car = (CarBooking) booking;
            textBuilder.append("Tipo de Carro: ").append(car.getCarType()).append("\n");
            textBuilder.append("Local de Recolha: ").append(car.getPickUpLocation()).append("\n");
            textBuilder.append("Local de Devolução: ").append(car.getDropOffLocation()).append("\n");
            textBuilder.append("Data de Recolha: ").append(car.getPickUpDate()).append("\n");
            textBuilder.append("Data de Devolução: ").append(car.getDropOffDate()).append("\n");
        }

        textBuilder.append("\nObrigado por escolher a TravelEasy!");
        message.setText(textBuilder.toString());

        emailSender.send(message);
    }

    public void sendCancellationEmail(String userEmail, Booking booking) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(userEmail);
        message.setSubject("Cancelamento da sua Reserva TravelEasy #" + booking.getBookingReferenceApi());

        // Build the email body
        StringBuilder textBuilder = new StringBuilder();
        textBuilder.append("Olá,\n\nConfirmamos o cancelamento da sua reserva. Abaixo estão os detalhes da reserva cancelada:\n\n");
        textBuilder.append("--- DETALHES DA RESERVA CANCELADA ---\n");
        textBuilder.append("Referência: ").append(booking.getBookingReferenceApi()).append("\n");

        if (booking instanceof FlightBooking flight) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");
            textBuilder.append("Origem: ").append(flight.getOrigin()).append("\n");
            textBuilder.append("Destino: ").append(flight.getDestination()).append("\n");
            textBuilder.append("Companhia Aérea: ").append(flight.getAirline()).append(" (Voo ").append(flight.getFlightNumber()).append(")\n");
        } else if (booking instanceof HotelBooking hotel) {
            textBuilder.append("Hotel: ").append(hotel.getHotelName()).append("\n");
            textBuilder.append("Localização: ").append(hotel.getCityCode()).append("\n");
        } else if (booking instanceof CarBooking car) {
            textBuilder.append("Tipo de Carro: ").append(car.getCarType()).append("\n");
            textBuilder.append("Local de Recolha: ").append(car.getPickUpLocation()).append("\n");
        }

        textBuilder.append("\nEsperamos vê-lo em breve,\nA Equipa TravelEasy");
        message.setText(textBuilder.toString());

        emailSender.send(message);
    }
}