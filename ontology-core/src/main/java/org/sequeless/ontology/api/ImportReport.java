package org.sequeless.ontology.api;

import java.util.Objects;

/**
 * The outcome of an {@link OntologyAdministration#importDocument} or {@link
 * OntologyAdministration#validate} call: whether the imported document was accepted, the {@link
 * OntologyReport} produced while validating it, and how many types the resulting schema contains. {@code accepted} is {@code false} only for {@link
 * OntologyAdministration#validate}, which reports an inconsistent document instead of throwing. A
 * conforming {@code importDocument} either returns an accepted report or throws {@link
 * OntologyException}; it never returns a rejected one.
 *
 * @param accepted whether the imported document was applied
 * @param report the outcome of validating the imported document; must not be {@code null}
 * @param typeCount the number of types in the resulting schema; must not be negative
 */
public record ImportReport(boolean accepted, OntologyReport report, int typeCount) {

    public ImportReport {
        Objects.requireNonNull(report, "report must not be null");
        if (typeCount < 0) {
            throw new IllegalArgumentException("ImportReport typeCount must not be negative");
        }
    }
}
