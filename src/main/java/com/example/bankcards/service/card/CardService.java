package com.example.bankcards.service.card;

import com.example.bankcards.dto.card.CardCreateDto;
import com.example.bankcards.dto.card.CardResponseDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.status.CardStatus;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.user.UserService;
import com.example.bankcards.util.CardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserService userService;
    private final CardNumberGenerator cardNumberGenerator;
    private final CardMapper cardMapper;
    private final CheckCardEmptiness checkCardEmptiness;

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CardResponseDto createCard(CardCreateDto dto) {
        User user = userService.getActiveUser(dto.getUserId());

        Card card = Card.builder()
                .cardNumber(cardNumberGenerator.generate())
                .owner(user)
                .balance(BigDecimal.ZERO)
                .status(CardStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .expirationDate(LocalDateTime.now().plusYears(3))
                .build();

        Card savedCard = cardRepository.save(card);
        return cardMapper.toDto(savedCard);
    }

    @Transactional
    public CardResponseDto blockCard(Long id) {
        Card card = findById(id);
        checkAccess(card, "Вы не можете заблокировать чужую карту");

        card.setStatus(CardStatus.BLOCKED);
        return cardMapper.toDto(cardRepository.save(card));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCard(Long cardId) {
        Card card = findById(cardId);
        checkCardEmptiness.check(card);
        cardRepository.delete(card);
    }

    @Transactional
    public CardResponseDto activateCard(Long id) {
        Card card = findById(id);
        checkAccess(card, "Вы не можете активировать чужую карту");

        if (card.getStatus() == CardStatus.ACTIVE) {
            throw new IllegalStateException("Карта уже активна");
        }

        card.setStatus(CardStatus.ACTIVE);
        return cardMapper.toDto(cardRepository.save(card));
    }

    @Transactional(readOnly = true)
    public Page<CardResponseDto> getMyCards(CardStatus status, Pageable pageable) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        Page<Card> cards = (status != null)
                ? cardRepository.findAllByOwnerEmailAndStatus(email, status, pageable)
                : cardRepository.findAllByOwnerEmail(email, pageable);

        return cards.map(cardMapper::toDto);
    }

    private Card findById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Карта не найдена с id: " + id));
    }

    private void checkAccess(Card card, String errorMessage) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !auth.getName().equals(card.getOwner().getEmail())) {
            throw new AccessDeniedException(errorMessage);
        }
    }
}