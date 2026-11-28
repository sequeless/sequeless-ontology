package org.sequeless.ontology.schema.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class PropertyCapabilitiesTest {

    private static final DisplayHints HINTS = new DisplayHints(0, Optional.empty(), false);

    @Test
    void cardinalityMaxIsExactlyOneOnlyForAMaximumOfOne() {
        assertThat(Cardinality.exactly(1).maxIsExactlyOne()).isTrue();
        assertThat(Cardinality.atMost(1).maxIsExactlyOne()).isTrue();
        assertThat(Cardinality.optional().maxIsExactlyOne()).isFalse();
        assertThat(Cardinality.required().maxIsExactlyOne()).isFalse();
        assertThat(Cardinality.atMost(2).maxIsExactlyOne()).isFalse();
    }

    @Test
    void legacyAttributeConstructorDefaultsFilterableAndSortsByMaxOne() {
        AttributeDefinition single = new AttributeDefinition(
                "https://example.org#a",
                "A",
                Cardinality.atMost(1),
                false,
                false,
                false,
                false,
                false,
                HINTS,
                Datatype.STRING);
        AttributeDefinition many = new AttributeDefinition(
                "https://example.org#b",
                "B",
                Cardinality.optional(),
                false,
                false,
                false,
                false,
                false,
                HINTS,
                Datatype.STRING);

        assertThat(single.filterable()).isTrue();
        assertThat(single.sortable()).isTrue();
        assertThat(many.filterable()).isTrue();
        assertThat(many.sortable()).isFalse();
    }

    @Test
    void legacyRelationshipConstructorDefaultsFilterableAndSortsByMaxOne() {
        RelationshipDefinition owner = new RelationshipDefinition(
                "https://example.org#owner",
                "Owner",
                Cardinality.atMost(1),
                false,
                false,
                false,
                false,
                false,
                HINTS,
                "https://example.org#Person",
                Optional.empty(),
                false);

        assertThat(owner.filterable()).isTrue();
        assertThat(owner.sortable()).isTrue();
    }

    @Test
    void explicitCapabilitiesAreCarried() {
        AttributeDefinition hidden = new AttributeDefinition(
                "https://example.org#a",
                "A",
                Cardinality.optional(),
                false,
                false,
                false,
                false,
                false,
                HINTS,
                Datatype.STRING,
                false,
                true);

        assertThat(hidden.filterable()).isFalse();
        assertThat(hidden.sortable()).isTrue();
    }
}
