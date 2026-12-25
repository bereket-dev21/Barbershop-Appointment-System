```java
package com.barbershop;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

// Marks this class as a database entity.
@Entity
// Specifies the database table name.
@Table(name = "appointments")
public class Appointment {

    // Primary key of the appointment table.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many appointments can belong to one customer.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    // Many appointments can be assigned to one barber.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "barber_id", nullable = false)
    private Barber barber;

    // Specifies the service selected for the appointment.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    // Date when the appointment will take place.
    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    // Starting time of the appointment.
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    // Ending time of the appointment.
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    // Optional notes provided by the customer.
    @Column(length = 1000)
    private String customerNotes;

    // Stores the appointment status as a string in the database.
    // Default status is PENDING.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.PENDING;

    // Stores the date and time when the appointment was created.
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Tracks whether the appointment reminder was sent.
    @Column(
        name = "reminder_sent",
        nullable = false,
        columnDefinition = "boolean default false"
    )
    private boolean reminderSent = false;

    // Default constructor required by JPA.
    public Appointment() {
    }

    // Automatically sets the creation date and time before saving.
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Returns the appointment ID.
    public Long getId() {
        return id;
    }

    // Returns the customer associated with this appointment.
    public User getCustomer() {
        return customer;
    }

    // Sets the customer for this appointment.
    public void setCustomer(User customer) {
        this.customer = customer;
    }

    // Returns the assigned barber.
    public Barber getBarber() {
        return barber;
    }

    // Assigns a barber to this appointment.
    public void setBarber(Barber barber) {
        this.barber = barber;
    }

    // Returns the selected service.
    public Service getService() {
        return service;
    }

    // Sets the selected service.
    public void setService(Service service) {
        this.service = service;
    }

    // Returns the appointment date.
    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    // Sets the appointment date.
    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    // Returns the appointment starting time.
    public LocalTime getStartTime() {
        return startTime;
    }

    // Sets the appointment starting time.
    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    // Returns the appointment ending time.
    public LocalTime getEndTime() {
        return endTime;
    }

    // Sets the appointment ending time.
    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    // Returns the customer's notes.
    public String getCustomerNotes() {
        return customerNotes;
    }

    // Updates the customer's notes.
    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    // Returns the current appointment status.
    public AppointmentStatus getStatus() {
        return status;
    }

    // Updates the appointment status.
    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    // Returns when the appointment was created.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Checks whether the reminder has been sent.
    public boolean isReminderSent() {
        return reminderSent;
    }

    // Updates the reminder status.
    public void setReminderSent(boolean reminderSent) {
        this.reminderSent = reminderSent;
    }
}
```