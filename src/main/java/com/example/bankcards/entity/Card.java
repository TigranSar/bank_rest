package com.example.bankcards.entity;


import com.example.bankcards.entity.status.CardStatus;
import com.example.bankcards.util.CardNumberEncryptor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cards")
@SQLDelete(sql = "UPDATE cards SET status = 'DELETED' WHERE id = ?")
@SQLRestriction("status <> 'DELETED'")
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Convert(converter = CardNumberEncryptor.class)
    @Column(name = "card_number", nullable = false)
    private String cardNumber;
    @Enumerated(EnumType.STRING)
    private CardStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime expirationDate;
    private BigDecimal balance;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User owner;
    @OneToMany(mappedBy = "fromCard")
    private List<Transaction> outGoingTransaction = new ArrayList<>();
    @OneToMany(mappedBy = "toCard")
    private List<Transaction> inComingTransaction = new ArrayList<>();

    public String getMaskedNumber() {
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }
}