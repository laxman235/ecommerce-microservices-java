package com.ecommerce.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * WHAT: Unit tests for the {@link OrderStatus} state machine.
 *
 * <p>WHY: order status drives refunds, shipping and customer notifications.
 * If an illegal transition (cancel after delivery, deliver before shipping)
 * ever slipped through, money and parcels would go wrong. These tests lock
 * the lifecycle down. Plain JUnit, no Spring context, so they run fast.
 *
 * <p>HOW: happy-path transitions are checked step by step, then the illegal
 * jumps and terminal states are checked to throw / report correctly.
 */
class OrderStatusTest {

    @Test
    void happyPathCreatedToDelivered() {
        OrderStatus status = OrderStatus.CREATED
                .transitionTo(OrderStatus.CONFIRMED)
                .transitionTo(OrderStatus.SHIPPED)
                .transitionTo(OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, status);
        assertTrue(status.isTerminal());
    }

    @Test
    void canCancelBeforeShipping() {
        assertTrue(OrderStatus.CREATED.canTransitionTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.CONFIRMED.canTransitionTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.CANCELLED.isTerminal());
    }

    @Test
    void cannotSkipSteps() {
        // CREATED -> DELIVERED would skip payment confirmation and shipping.
        assertFalse(OrderStatus.CREATED.canTransitionTo(OrderStatus.DELIVERED));
        assertThrows(IllegalStateException.class,
                () -> OrderStatus.CREATED.transitionTo(OrderStatus.SHIPPED));
    }

    @Test
    void cannotCancelAfterShippingOrDelivery() {
        assertFalse(OrderStatus.SHIPPED.canTransitionTo(OrderStatus.CANCELLED));
        assertThrows(IllegalStateException.class,
                () -> OrderStatus.DELIVERED.transitionTo(OrderStatus.CANCELLED));
    }

    @Test
    void terminalStatesAllowNoFurtherMoves() {
        for (OrderStatus next : OrderStatus.values()) {
            assertFalse(OrderStatus.DELIVERED.canTransitionTo(next));
            assertFalse(OrderStatus.CANCELLED.canTransitionTo(next));
        }
    }
}
