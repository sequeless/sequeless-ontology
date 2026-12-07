package org.sequeless.ontology.behaviour.api;

import java.util.Objects;
import java.util.Optional;

/**
 * A single named transition within a {@link StateMachineDefinition} ({@code sq:Transition}),
 * exactly as {@code activate} moves an {@code ex:Project} from {@code ex:Draft} to {@code
 * ex:Active}. The core interpreter evaluates {@link #guard()} (when present) through the {@code
 * ExpressionPort} to decide whether this transition is available from an object's current state.
 * The actions dispatched when this transition fires are not part of this record: they are held by
 * the automation half, keyed by a {@code TransitionRef} built from this transition's machine, its
 * from-state and its name.
 *
 * <p>This record does not itself enforce that {@link #fromStateIri()}/{@link #toStateIri()}
 * reference states that actually exist in the owning {@link StateMachineDefinition#states()}; per
 * that record's own disclaimer, that coherence check belongs to the Jena mapper.
 *
 * @param name the transition's id, used as both the REST path segment and the trigger name ({@code
 *     sq:name}); must not be blank
 * @param fromStateIri the IRI of the state this transition departs from ({@code sq:from}); must not
 *     be blank
 * @param toStateIri the IRI of the state this transition arrives at ({@code sq:to}); must not be
 *     blank
 * @param trigger what makes this transition eligible to fire ({@code sq:trigger}): a user's own
 *     REST request, another object's change, an elapsed duration, or a named external signal — see
 *     {@link TriggerSpec}; must not be {@code null}
 * @param guard optional JEXL source evaluated against the {@code ExpressionContext} to decide
 *     whether this transition is currently available ({@code sq:guard}); absent means always
 *     available; must not be {@code null} (the {@link Optional} wrapper itself, not just its
 *     contents)
 * @param guardMessage optional reason text shown when {@link #guard()} evaluates false ({@code
 *     sq:guardMessage}); must not be {@code null} (the {@link Optional} wrapper itself, not just
 *     its contents)
 * @param label optional human-readable label of this transition ({@code sq:label}); when present it
 *     must not be blank; must not be {@code null} (the {@link Optional} wrapper itself, not just
 *     its contents)
 */
public record Transition(
        String name,
        String fromStateIri,
        String toStateIri,
        TriggerSpec trigger,
        Optional<String> guard,
        Optional<String> guardMessage,
        Optional<String> label) {

    /**
     * A transition with no label.
     *
     * @param name the transition's id; must not be blank
     * @param fromStateIri the IRI of the state this transition departs from; must not be blank
     * @param toStateIri the IRI of the state this transition arrives at; must not be blank
     * @param trigger what makes this transition eligible to fire; must not be {@code null}
     * @param guard optional JEXL source deciding availability; must not be {@code null}
     * @param guardMessage optional reason text shown when the guard is false; must not be {@code
     *     null}
     */
    public Transition(
            String name,
            String fromStateIri,
            String toStateIri,
            TriggerSpec trigger,
            Optional<String> guard,
            Optional<String> guardMessage) {
        this(name, fromStateIri, toStateIri, trigger, guard, guardMessage, Optional.empty());
    }

    public Transition {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Transition name must not be blank");
        }
        if (fromStateIri == null || fromStateIri.isBlank()) {
            throw new IllegalArgumentException("Transition fromStateIri must not be blank");
        }
        if (toStateIri == null || toStateIri.isBlank()) {
            throw new IllegalArgumentException("Transition toStateIri must not be blank");
        }
        Objects.requireNonNull(trigger, "trigger must not be null");
        Objects.requireNonNull(guard, "guard must not be null");
        Objects.requireNonNull(guardMessage, "guardMessage must not be null");
        Objects.requireNonNull(label, "label must not be null");
        if (label.isPresent() && label.get().isBlank()) {
            throw new IllegalArgumentException("Transition label must not be blank when present");
        }
    }
}
