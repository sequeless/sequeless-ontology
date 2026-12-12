package org.sequeless.ontology.jena;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.sequeless.kernel.identity.Scope;
import org.sequeless.kernel.identity.TenantId;
import org.sequeless.ontology.api.ImportMode;
import org.sequeless.ontology.api.ImportReport;
import org.sequeless.ontology.api.OntologyDocument;
import org.sequeless.ontology.api.OntologyException;
import org.sequeless.ontology.api.OntologyFormat;
import org.sequeless.ontology.api.OntologyIssue;
import org.sequeless.ontology.api.OntologyReport;
import org.sequeless.ontology.api.Severity;
import org.sequeless.ontology.jena.internal.ImportResolver;
import org.sequeless.ontology.schema.api.OntologyVersion;
import org.sequeless.ontology.schema.api.Schema;
import org.sequeless.ontology.schema.spi.NoConsistentOntologyException;
import org.sequeless.ontology.spi.OntologyDocumentStore;
import org.sequeless.ontology.spi.StoredOntologyDocument;
import org.sequeless.ontology.testfixtures.Fixtures;

/**
 * Exercises {@link JenaOntologyPort}'s own construction API and its "build fresh, validate, swap
 * only on success" discipline — reads, {@code reload}, and {@code importDocument} semantics, and the
 * version each adopted activation takes when there is no document store — beyond what {@code
 * OntologyContract} covers generically (that contract is wired up via {@code
 * JenaOntologyPortContractTest}). Also the failed-reload clause, which the contract cannot test
 * because its interfaces cannot make a source inconsistent.
 */
class JenaOntologyPortTest {

    private static final Scope SCOPE = Fixtures.defaultScope();
    private static final String SOURCE_PROPERTY = "sequeless.ontology.source";

    @Test
    void fromDocumentNeverThrowsEvenForAnInconsistentDocument() {
        // F20: building must succeed regardless of what the document contains; only the reads (and
        // friends) may throw.
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.inconsistentOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));

        assertThatThrownBy(() -> Halves.of(port)).isInstanceOf(OntologyException.class);
    }

    @Test
    void schemaOfAnInconsistentDocumentThrowsTheTypedPortFailure() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.inconsistentOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));

        assertThatThrownBy(() -> port.schema(TenantId.DEFAULT))
                .isInstanceOf(NoConsistentOntologyException.class)
                .isInstanceOf(OntologyException.class);
    }

    @Test
    void schemaOfACleanDocumentIsCachedAndStable() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));

        Schema first = port.schema(TenantId.DEFAULT);
        Schema second = port.schema(TenantId.DEFAULT);

        assertThat(first).isEqualTo(second);
        assertThat(first.names()).contains("Task", "Project", "Person", "WorkItem", "Deliverable");
    }

    @Test
    void reloadOnAnUnchangedDocumentKeepsTheContent() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));

        Halves before = Halves.of(port);
        OntologyReport reloaded = port.reload(SCOPE);

        assertThat(reloaded.consistent()).isTrue();
        assertThat(Halves.of(port).withoutVersion()).isEqualTo(before.withoutVersion());
    }

    @Test
    void fromSourceReloadsFromTheConfiguredClasspathLocation() {
        // fromSource(...) exercises the OntologySource-backed loader path, distinct from
        // fromDocument(...)'s in-memory bytes; the adapter's own bundled sq-schema.ttl (the schema
        // half of the sq: vocabulary, consistent on its own) is a small but genuinely valid,
        // consistent ontology, so it doubles as a convenient fixture here without needing a
        // dedicated test-only resource.
        JenaOntologyPort port = JenaOntologyPort.fromSource(
                "test.ontology.source",
                "classpath:ontology/sq-schema.ttl",
                ReasonerSetting.OWL,
                () -> Set.of("workload"));

        Halves before = Halves.of(port);
        assertThat(before.schema().ontologyIri()).isEqualTo(ImportResolver.SQ_META_IRI);

        assertThat(port.reload(SCOPE).consistent()).isTrue();
        assertThat(Halves.of(port).withoutVersion()).isEqualTo(before.withoutVersion());
    }

    @Test
    void fromSourceRejectsAnUnresolvableLocationAtConstructionRatherThanDeferringIt() {
        // A misconfigured sequeless.ontology.source is a startup-time configuration error, not an
        // "inconsistent ontology" -- it must fail fast, unlike F20's deferred-validation guarantee
        // for a document whose *content* is merely inconsistent.
        assertThatThrownBy(() -> JenaOntologyPort.fromSource(
                        "test.ontology.source",
                        "classpath:ontology/does-not-exist.ttl",
                        ReasonerSetting.OWL,
                        () -> Set.of("workload")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("test.ontology.source");
    }

    @Test
    void failedImportDocumentPreservesThePreviousGoodHalves() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));
        Halves before = Halves.of(port);

        assertThatThrownBy(() -> port.importDocument(SCOPE, Fixtures.inconsistentOntology(), ImportMode.REPLACE))
                .isInstanceOf(OntologyException.class);

        assertThat(Halves.of(port)).isEqualTo(before);
    }

    /**
     * Hand-off C. The contract's interfaces cannot make a source inconsistent, so this starts from
     * an inconsistent document, replaces it by a good import, and then reloads. Without a store,
     * {@code reload} re-reads the original source, which is still the inconsistent document, so it
     * throws. The three halves, with the version the import gave them, must stay as they were.
     */
    @Test
    void failedReloadLeavesTheThreeHalvesAndTheirVersionUnchanged() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.inconsistentOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));
        port.importDocument(SCOPE, Fixtures.referenceOntology(), ImportMode.REPLACE);
        Halves before = Halves.of(port);
        assertThat(before.version()).isEqualTo(new OntologyVersion(2));

        assertThatThrownBy(() -> port.reload(SCOPE)).isInstanceOf(OntologyException.class);

        assertThat(Halves.of(port)).isEqualTo(before);

        // The failed reload took no number, so the next accepted activation is 3, not 4.
        port.importDocument(SCOPE, Fixtures.inverseTransitiveOntology(), ImportMode.REPLACE);
        assertThat(Halves.of(port).version()).isEqualTo(new OntologyVersion(3));
    }

    @Test
    void successfulImportDocumentReplacesTheLiveState() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));
        Halves before = Halves.of(port);

        ImportReport report = port.importDocument(SCOPE, Fixtures.inverseTransitiveOntology(), ImportMode.REPLACE);

        assertThat(report.accepted()).isTrue();
        assertThat(report.report().consistent()).isTrue();
        assertThat(report.typeCount())
                .isEqualTo(port.schema(TenantId.DEFAULT).types().size());
        assertThat(Halves.of(port).withoutVersion()).isNotEqualTo(before.withoutVersion());
        assertThat(port.schema(TenantId.DEFAULT).ontologyIri()).isEqualTo(Fixtures.INVERSE_TRANSITIVE_ONTOLOGY_IRI);
    }

    @Test
    void exportThenImportRoundTripsToEqualHalvesWithAGreaterVersion() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));
        Halves before = Halves.of(port);

        OntologyDocument exported = port.export(SCOPE, OntologyFormat.TURTLE);
        port.importDocument(SCOPE, exported, ImportMode.REPLACE);

        Halves after = Halves.of(port);
        assertThat(after.withoutVersion()).isEqualTo(before.withoutVersion());
        assertThat(after.version().value()).isGreaterThan(before.version().value());
    }

    @Test
    void twoIndependentlyBuiltPortsFromTheSameDocumentAgreeOnTheHalves() {
        JenaOntologyPort first = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));
        JenaOntologyPort second = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));

        assertThat(Halves.of(first)).isEqualTo(Halves.of(second));
    }

    @Test
    void constructingWithNoneReasonerNeverDetectsTheInconsistentFixtureAsInvalid() {
        // Documents the reasoner=none / rdfs hazard: this is a property of the reasoner, not a
        // defect, and is exactly why the shipped default (JenaOntologyProperties, added in a later
        // task) is `owl`.
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.inconsistentOntology(), ReasonerSetting.NONE, () -> Set.of("workload"));

        assertThat(Halves.of(port)).isNotNull();
        assertThat(port.reload(SCOPE).consistent()).isTrue();
    }

    @Test
    void withoutAStoreTheVersionIsACounterThatOnlySuccessfulActivationsAdvance() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));
        assertThat(Halves.of(port).version()).isEqualTo(new OntologyVersion(1));

        port.importDocument(SCOPE, Fixtures.inverseTransitiveOntology(), ImportMode.REPLACE);
        assertThat(Halves.of(port).version()).isEqualTo(new OntologyVersion(2));

        port.reload(SCOPE);
        assertThat(Halves.of(port).version()).isEqualTo(new OntologyVersion(3));

        // A rejected import takes no number, so the next accepted one is 4, not 5.
        assertThatThrownBy(() -> port.importDocument(SCOPE, Fixtures.inconsistentOntology(), ImportMode.REPLACE))
                .isInstanceOf(OntologyException.class);
        assertThat(Halves.of(port).version()).isEqualTo(new OntologyVersion(3));

        port.importDocument(SCOPE, Fixtures.referenceOntology(), ImportMode.REPLACE);
        assertThat(Halves.of(port).version()).isEqualTo(new OntologyVersion(4));
    }

    @Test
    void malformedTurtleImportReportsSyntaxErrorWithLineAndColumn() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));

        assertThatThrownBy(() -> port.importDocument(SCOPE, malformedTurtle(), ImportMode.REPLACE))
                .isInstanceOf(OntologyException.class)
                .satisfies(thrown -> {
                    OntologyReport report = ((OntologyException) thrown).report();
                    assertThat(report.consistent()).isFalse();
                    assertThat(report.issues()).hasSize(1);
                    assertSyntaxError(report.issues().get(0));
                });
    }

    @Test
    void validateOfMalformedTurtleIsNotAcceptedAndKeepsPositions() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));

        ImportReport report = port.validate(SCOPE, malformedTurtle());

        assertThat(report.accepted()).isFalse();
        assertThat(report.typeCount()).isZero();
        assertThat(report.report().consistent()).isFalse();
        assertThat(report.report().issues()).hasSize(1);
        assertSyntaxError(report.report().issues().get(0));
    }

    @Test
    void validateOfAConsistentDocumentDoesNotChangeTheVersion() {
        JenaOntologyPort port = JenaOntologyPort.fromDocument(
                Fixtures.referenceOntology(), ReasonerSetting.OWL, () -> Set.of("workload"));
        Halves before = Halves.of(port);
        int expectedTypes = JenaOntologyPort.fromDocument(
                        Fixtures.inverseTransitiveOntology(), ReasonerSetting.OWL, () -> Set.of("workload"))
                .schema(TenantId.DEFAULT)
                .types()
                .size();

        ImportReport report = port.validate(SCOPE, Fixtures.inverseTransitiveOntology());

        assertThat(report.accepted()).isTrue();
        assertThat(report.report().consistent()).isTrue();
        assertThat(report.typeCount()).isEqualTo(expectedTypes);
        assertThat(Halves.of(port)).isEqualTo(before);
        assertThat(Halves.of(port).version()).isEqualTo(new OntologyVersion(1));
    }

    @Test
    void validateDoesNotWriteToTheDocumentStore() {
        InMemoryOntologyDocumentStore store = new InMemoryOntologyDocumentStore();
        store.activate(SCOPE, Fixtures.referenceOntology());
        JenaOntologyPort port = JenaOntologyPort.fromStore(
                store, SCOPE, SOURCE_PROPERTY, null, ReasonerSetting.OWL, () -> Set.of("workload"));
        StoredOntologyDocument active = store.active(SCOPE).orElseThrow();
        Halves before = Halves.of(port);

        assertThat(port.validate(SCOPE, Fixtures.inverseTransitiveOntology()).accepted())
                .isTrue();
        assertThat(port.validate(SCOPE, Fixtures.inconsistentOntology()).accepted())
                .isFalse();

        // An activation would replace the stored document with a new version; none may happen.
        assertThat(store.active(SCOPE)).contains(active);
        assertThat(Halves.of(port)).isEqualTo(before);
    }

    /**
     * Turtle with an unterminated string literal on line 3, which RIOT rejects with a position.
     */
    private static OntologyDocument malformedTurtle() {
        return new OntologyDocument("""
                @prefix ex: <https://sequeless.org/ns/ref#> .

                ex:Thing ex:label "unterminated .
                """, OntologyFormat.TURTLE);
    }

    private static void assertSyntaxError(OntologyIssue issue) {
        assertThat(issue.severity()).isEqualTo(Severity.ERROR);
        assertThat(issue.code()).contains(OntologyIssue.CODE_SYNTAX_ERROR);
        assertThat(issue.line().orElse(0)).isGreaterThanOrEqualTo(1);
        assertThat(issue.column().orElse(0)).isGreaterThanOrEqualTo(1);
        assertThat(issue.message()).startsWith("Failed to parse the ontology: ");
    }

    /**
     * A per-tenant version counter with no persistence at all, duplicated from {@link
     * JenaOntologyPortStorePersistenceTest} for the same reason that class gives: a local copy is
     * cheaper and clearer than coupling this test to a shared fake.
     */
    private static final class InMemoryOntologyDocumentStore implements OntologyDocumentStore {

        private final Map<TenantId, StoredOntologyDocument> active = new LinkedHashMap<>();
        private final Map<TenantId, Integer> nextVersion = new LinkedHashMap<>();

        @Override
        public Optional<StoredOntologyDocument> active(Scope scope) {
            Objects.requireNonNull(scope, "scope must not be null");
            return Optional.ofNullable(active.get(scope.tenantId()));
        }

        @Override
        public StoredOntologyDocument activate(Scope scope, OntologyDocument document) {
            Objects.requireNonNull(scope, "scope must not be null");
            Objects.requireNonNull(document, "document must not be null");
            int version = nextVersion.merge(scope.tenantId(), 1, Integer::sum);
            StoredOntologyDocument stored =
                    new StoredOntologyDocument(UUID.randomUUID(), version, document, Instant.now());
            active.put(scope.tenantId(), stored);
            return stored;
        }
    }
}
