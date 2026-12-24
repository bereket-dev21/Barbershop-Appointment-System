package com.barbershop.jdbc;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AppointmentServiceImpl
        extends UnicastRemoteObject
        implements AppointmentService {

    private String lastCustomerName;
    private String lastServiceName;
    private String appointmentStatus;

    public AppointmentServiceImpl() throws RemoteException {
        super();
        this.appointmentStatus = "NO APPOINTMENT";
    }

    @Override
    public synchronized String bookAppointment(
            String customerName,
            String serviceName
    ) throws RemoteException {

        if (customerName == null || customerName.isBlank()
                || serviceName == null || serviceName.isBlank()) {
            return "Customer name and service name are required.";
        }

        lastCustomerName = customerName;
        lastServiceName = serviceName;
        appointmentStatus = "PENDING";

        return "Appointment request received successfully for "
                + customerName + ". Service: " + serviceName
                + ". Status: " + appointmentStatus;
    }

    @Override
    public synchronized String getAppointmentStatus(
            String customerName
    ) throws RemoteException {

        if (lastCustomerName == null
                || !lastCustomerName.equalsIgnoreCase(customerName)) {
            return "No appointment found for " + customerName;
        }

        return "Customer: " + lastCustomerName
                + ", Service: " + lastServiceName
                + ", Status: " + appointmentStatus;
    }
}