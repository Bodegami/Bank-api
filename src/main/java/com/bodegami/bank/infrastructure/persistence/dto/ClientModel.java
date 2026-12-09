package com.bodegami.bank.infrastructure.persistence.dto;

import jakarta.persistence.*;

@Entity
@Table(name = "client", uniqueConstraints={@UniqueConstraint(name = "uk_client_email", columnNames={"email"})})
public class ClientModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 30)
    private String name;

    @Column(length = 50)
    private String lastName;

    private String email;
    private String password;

    // Hibernate Only!
    @Deprecated
    public ClientModel() {}

    public ClientModel(String name, String lastName, String email, String password) {
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
