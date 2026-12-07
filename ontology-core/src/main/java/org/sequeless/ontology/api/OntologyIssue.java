package org.sequeless.ontology.api;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A single finding produced while validating or mapping an ontology document: a severity, an
 * optional subject the finding is about, and a human-readable message. {@code subjectIri} is
 * {@link Optional#empty()} for findings that are not about one particular resource (a malformed
 * document as a whole, for instance) and present when the finding names a specific class, property,
 * or individual — for example the unrecognised-datatype {@link Severity#WARNING} the OWL → snapshot
 * mapping produces, which names the offending property.
 *
 * <p>{@code code}, {@code line} and {@code column} are empty unless the producer knows them. A
 * malformed Turtle document is reported with {@link #CODE_SYNTAX_ERROR} and the position of the
 * error. The three-argument constructor leaves all three empty.
 *
 * @param severity how serious the issue is; must not be {@code null}
 * @param subjectIri the IRI of the resource the issue concerns, if any; must not be {@code null}
 *     (the {@link Optional} wrapper itself, not just its contents)
 * @param message a human-readable description of the issue; must not be blank
 * @param code a stable machine-readable code for the issue, if the producer assigns one; must not be
 *     {@code null} (the {@link Optional} wrapper itself, not just its contents)
 * @param line the 1-based line of the problem in the source document, if known; must not be {@code
 *     null}, and must be at least 1 when present
 * @param column the 1-based column of the problem in the source document, if known; must not be
 *     {@code null}, and must be at least 1 when present
 */
public record OntologyIssue(
        Severity severity,
        Optional<String> subjectIri,
        String message,
        Optional<String> code,
        OptionalInt line,
        OptionalInt column) {

    /** The {@link #code()} of an issue raised because the source document is not valid syntax. */
    public static final String CODE_SYNTAX_ERROR = "SYNTAX_ERROR";

    public OntologyIssue {
        Objects.requireNonNull(severity, "severity must not be null");
        Objects.requireNonNull(subjectIri, "subjectIri must not be null");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("OntologyIssue message must not be blank");
        }
        Objects.requireNonNull(code, "code must not be null");
        Objects.requireNonNull(line, "line must not be null");
        Objects.requireNonNull(column, "column must not be null");
        if (line.isPresent() && line.getAsInt() < 1) {
            throw new IllegalArgumentException("OntologyIssue line must be at least 1 when present");
        }
        if (column.isPresent() && column.getAsInt() < 1) {
            throw new IllegalArgumentException("OntologyIssue column must be at least 1 when present");
        }
    }

    /**
     * An issue with no code and no position.
     *
     * @param severity how serious the issue is; must not be {@code null}
     * @param subjectIri the IRI of the resource the issue concerns, if any; must not be {@code null}
     * @param message a human-readable description of the issue; must not be blank
     */
    public OntologyIssue(Severity severity, Optional<String> subjectIri, String message) {
        this(severity, subjectIri, message, Optional.empty(), OptionalInt.empty(), OptionalInt.empty());
    }
}
