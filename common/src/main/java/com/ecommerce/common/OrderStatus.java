package com.ecommerce.common;

import java.util.EnumSet;
import java.util.Set;

/**
 * WHAT: The lifecycle of an order, and which status changes are legal.
 *
 * <pre>
 * CREATED -&gt; CONFIRMED -&gt; SHIPPED -&gt; DELIVERED
 *    |            |
 *    +------------+--&gt; CANCELLED
 * </pre>
 *
 * <p>WHY model this as an enum with transition rules instead of a free-text
 * status column: a String column happily accepts "DELIVERED" -&gt; "CREATED"
 * or a typo like "SHIPED", and every service then has to guess what it
 * means. Encoding the rules here means the order service, payment service
 * and notification service all enforce exactly the same lifecycle, and an
 * illegal jump (e.g. cancelling a delivered order) is rejected in one place.
 * Interview point: this is a small state machine, and {@link EnumSet} is
 * the fast, type-safe set implementation designed for enum keys.
 *
 * <p>HOW it works: each constant declares the set of statuses it may move
 * to next. {@link #canTransitionTo(OrderStatus)} checks membership, and
 * {@link #transitionTo(OrderStatus)} returns the next status or throws if
 * the move is illegal, so callers cannot silently skip a step.
 * DELIVERED and CANCELLED are terminal: no outgoing transitions.
 */
public enum OrderStatus {

    /** Order placed, payment / confirmation still pending. */
    CREATED,
    /** Payment confirmed, order is being prepared. */
    CONFIRMED,
    /** Handed to the delivery partner, on its way to the customer. */
    SHIPPED,
    /** Delivered to the customer. Terminal state. */
    DELIVERED,
    /** Cancelled before shipping. Terminal state. */
    CANCELLED;

    /**
     * Allowed next statuses for this status.
     *
     * <p>Implemented as a switch instead of constructor arguments because
     * enum constants cannot reference each other in their own constructor
     * arguments (they do not exist yet while the enum is initialising).
     * A switch expression over an enum is also exhaustive: adding a new
     * status without updating this method is a compile error, which is
     * exactly the reminder we want.
     */
    private Set<OrderStatus> allowedNext() {
        return switch (this) {
            case CREATED -> EnumSet.of(CONFIRMED, CANCELLED);
            case CONFIRMED -> EnumSet.of(SHIPPED, CANCELLED);
            case SHIPPED -> EnumSet.of(DELIVERED);
            case DELIVERED, CANCELLED -> EnumSet.noneOf(OrderStatus.class);
        };
    }

    /** True if moving from this status to {@code next} is a legal step. */
    public boolean canTransitionTo(OrderStatus next) {
        return next != null && allowedNext().contains(next);
    }

    /** True for DELIVERED / CANCELLED: the order can change no further. */
    public boolean isTerminal() {
        return allowedNext().isEmpty();
    }

    /**
     * Moves to {@code next} if legal, otherwise throws.
     *
     * @return {@code next}, so callers can write
     *         {@code order.setStatus(order.getStatus().transitionTo(SHIPPED))}
     * @throws IllegalStateException if the transition is not allowed,
     *         e.g. CREATED -&gt; DELIVERED (skipping confirmation/shipping)
     */
    public OrderStatus transitionTo(OrderStatus next) {
        if (!canTransitionTo(next)) {
            throw new IllegalStateException(
                    "Order cannot move from " + this + " to " + next);
        }
        return next;
    }
}
