package com.barbershop.jdbc;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AppointmentService extends Remote {

    String bookAppointment(
            String customerName,
            String serviceName
    ) throws RemoteException;

    String getAppointmentStatus(
            String customerName
    ) throws RemoteException;
}