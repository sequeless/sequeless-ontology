package org.sequeless.ontology.jena.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.apache.jena.ontapi.OntModelFactory;
import org.apache.jena.ontapi.model.OntModel;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.Resource;
import org.apache.jena.riot.Lang;
import org.apache.jena.riot.RDFDataMgr;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;
import org.junit.jupiter.api.Test;
import org.sequeless.ontology.jena.ReasonerSetting;
import org.sequeless.ontology.schema.api.PropertyDefinition;
import org.sequeless.ontology.schema.api.TypeDefinition;
import org.sequeless.ontology.testfixtures.Fixtures;

/**
 * Pins the {@code sq:filterable} and {@code sq:sortable} hints: that the bundled vocabulary declares
 * them, that the snapshot carries them onto each property, and that the defaults hold when a hint
 * is absent. The sort default is the spec 17 rule: a property is sortable exactly when its
 * cardinality maximum is 1, unless {@code sq:sortable} says otherwise.
 */
class FilterSortHintsTest {

    private static final String NS = "https://sequeless.dev/ns/meta#";
    private static final String OWL_NS = "http://www.w3.org/2002/07/owl#";
    private static final String XSD_NS = "http://www.w3.org/2001/XMLSchema#";
    private static final String EX = "https://sequeless.dev/ns/ref#";

    @Test
    void bundledVocabularyDeclaresBothHintsAsBooleanAnnotationProperties() {
        Model vocabulary = ModelFactory.createDefaultModel();
        RDFDataMgr.read(
                vocabulary,
                FilterSortHintsTest.class.getResourceAsStream("/ontology/sq-schema.ttl"),
                Fixtures.REFERENCE_ONTOLOGY_IRI,
                Lang.TURTLE);

        for (String term : new String[] {"filterable", "sortable"}) {
            Resource hint = vocabulary.createResource(NS + term);
            assertThat(vocabulary.contains(hint, RDF.type, vocabulary.createResource(OWL_NS + "AnnotationProperty")))
                    .as("sq:%s is an owl:AnnotationProperty", term)
                    .isTrue();
            assertThat(vocabulary.contains(hint, RDFS.range, vocabulary.createResource(XSD_NS + "boolean")))
                    .as("sq:%s has range xsd:boolean", term)
                    .isTrue();
        }
    }

    @Test
    void absentHintsDefaultToFilterableAndSortableOnlyWhenMaxIsOne() {
        TypeDefinition project = project("""
                ex:title a owl:DatatypeProperty ; rdfs:domain ex:Project ; rdfs:range xsd:string .
                ex:code a owl:DatatypeProperty , owl:FunctionalProperty ; rdfs:domain ex:Project ; rdfs:range xsd:string .
                ex:owner a owl:ObjectProperty , owl:FunctionalProperty ; rdfs:domain ex:Project ; rdfs:range ex:Person .
                ex:members a owl:ObjectProperty ; rdfs:domain ex:Project ; rdfs:range ex:Person .
                """);

        // No maximum: not sortable by default, filterable by default.
        assertHints(project, EX + "title", true, false);
        // Maximum exactly 1 (owl:FunctionalProperty): sortable by the spec 17 rule.
        assertHints(project, EX + "code", true, true);
        assertHints(project, EX + "owner", true, true);
        // Unbounded relationship: not sortable.
        assertHints(project, EX + "members", true, false);
    }

    @Test
    void assertedHintsOverrideTheDefaults() {
        TypeDefinition project = project("""
                ex:tags a owl:DatatypeProperty ; rdfs:domain ex:Project ; rdfs:range xsd:string ;
                    sq:sortable true .
                ex:code a owl:DatatypeProperty , owl:FunctionalProperty ; rdfs:domain ex:Project ; rdfs:range xsd:string ;
                    sq:sortable false .
                ex:secret a owl:DatatypeProperty ; rdfs:domain ex:Project ; rdfs:range xsd:string ;
                    sq:filterable false .
                ex:members a owl:ObjectProperty ; rdfs:domain ex:Project ; rdfs:range ex:Person ;
                    sq:filterable false ; sq:sortable true .
                """);

        assertHints(project, EX + "tags", true, true);
        assertHints(project, EX + "code", true, false);
        assertHints(project, EX + "secret", false, false);
        assertHints(project, EX + "members", false, true);
    }

    private static void assertHints(TypeDefinition type, String propertyIri, boolean filterable, boolean sortable) {
        PropertyDefinition property = type.properties().stream()
                .filter(p -> p.iri().equals(propertyIri))
                .findFirst()
                .orElseThrow(() -> new AssertionError("no property " + propertyIri));
        assertThat(property.filterable()).as("filterable of %s", propertyIri).isEqualTo(filterable);
        assertThat(property.sortable()).as("sortable of %s", propertyIri).isEqualTo(sortable);
    }

    /** Maps a one-type ontology (ex:Project, ex:Person) with the given property declarations. */
    private static TypeDefinition project(String properties) {
        String turtle = """
            @prefix sq:   <https://sequeless.dev/ns/meta#> .
            @prefix owl:  <http://www.w3.org/2002/07/owl#> .
            @prefix rdfs: <http://www.w3.org/2000/01/rdf-schema#> .
            @prefix xsd:  <http://www.w3.org/2001/XMLSchema#> .
            @prefix ex:   <https://sequeless.dev/ns/ref#> .

            <https://sequeless.dev/ns/ref> a owl:Ontology ; owl:imports <https://sequeless.dev/ns/meta> .

            ex:Project a owl:Class .
            ex:Person  a owl:Class .
            """ + properties;
        MappingResult result = SnapshotMapper.map(buildModel(turtle));
        assertThat(result.issues()).isEmpty();
        return result.types().stream()
                .filter(type -> type.iri().equals(EX + "Project"))
                .findFirst()
                .orElseThrow();
    }

    private static OntModel buildModel(String turtle) {
        Model rdfModel = ModelFactory.createDefaultModel();
        RDFDataMgr.read(
                rdfModel,
                new ByteArrayInputStream(turtle.getBytes(StandardCharsets.UTF_8)),
                Fixtures.REFERENCE_ONTOLOGY_IRI,
                Lang.TURTLE);
        return OntModelFactory.createModel(
                rdfModel.getGraph(), ReasonerSetting.NONE.specification(), ImportResolver.withBundledMeta());
    }
}
