# sequeless-ontology

sequeless-ontology is a Java library that holds the domain ontology model for Sequeless. Authors write OWL and SHACL documents that define the Schema, Behaviour and Automation contracts. The library provides these contracts, a Jena adapter and a PostgreSQL document store, and it has no Spring dependency.

## Use it

This library requires JDK 25.

Add `ontology-core` to your POM. Set `<version>` to a version from [Status](#status).

```xml
<dependency>
  <groupId>org.sequeless</groupId>
  <artifactId>ontology-core</artifactId>
  <version>VERSION</version>
</dependency>
```

If your code only reads the Schema, add `schema-contract` instead, with the version from [Status](#status).

Deployable applications do the wiring.

## Modules

| Module | Purpose |
| --- | --- |
| [`ontology-core`](ontology-core/) | Administration and validation ports, and the document store port. Compile dependencies: `schema-contract`, `kernel-identity`, `kernel-values`. |
| [`schema-contract`](schema-contract/) | Schema value types and the `SchemaSource` port. Compile dependencies: `kernel-identity`, `kernel-values`. |
| [`behaviour-contract`](behaviour-contract/) | Behaviour value types and the `BehaviourSource` port. Compile dependencies: `schema-contract`, `kernel-identity`, `kernel-values`, `filter-core`. |
| [`automation-contract`](automation-contract/) | Automation action types and the `AutomationSource` port. Compile dependencies: `behaviour-contract`, `schema-contract`, `kernel-identity`, `kernel-values`. |
| [`ontology-jena-adapter`](ontology-jena-adapter/) | Jena adapter that reads OWL and SHACL and implements the ports. Compile dependencies: `ontology-core`, `schema-contract`, `behaviour-contract`, `automation-contract`, `kernel-identity`, `kernel-values`, `filter-core`, `jackson-databind`, `jena-ontapi`, `jena-core`, `jena-arq`, `jena-shacl`. |
| [`ontology-postgres-adapter`](ontology-postgres-adapter/) | PostgreSQL `OntologyDocumentStore` on plain JDBC. Compile dependencies: `ontology-core`, `kernel-identity`. |
| [`ontology-testfixtures`](ontology-testfixtures/) | Reusable contract runners, and an in-memory store and port for tests. Compile dependencies: `ontology-core`, `schema-contract`, `behaviour-contract`, `automation-contract`, `kernel-identity`, `junit-jupiter`, `junit-jupiter-api`, `assertj-core`. |

Solid arrows show compile dependencies, and dotted arrows show test dependencies.

```mermaid
flowchart LR
  core["ontology-core"]
  schema["schema-contract"]
  behaviour["behaviour-contract"]
  automation["automation-contract"]
  jena["ontology-jena-adapter"]
  postgres["ontology-postgres-adapter"]
  testfixtures["ontology-testfixtures"]

  core --> schema
  behaviour --> schema
  automation --> behaviour
  automation --> schema
  testfixtures --> core
  testfixtures --> schema
  testfixtures --> behaviour
  testfixtures --> automation
  postgres --> core
  jena --> core
  jena --> schema
  jena --> behaviour
  jena --> automation
  postgres -. test .-> testfixtures
  jena -. test .-> testfixtures
```

## Public contracts

Adapters implement these ports.

### Ports

| Port | Declared at | Implemented by |
| --- | --- | --- |
| `OntologyAdministration` | `ontology-core/src/main/java/org/sequeless/ontology/api/OntologyAdministration.java:56` | `JenaOntologyPort`, `InMemoryOntologyPort` |
| `ShapeValidationPort` | `ontology-core/src/main/java/org/sequeless/ontology/api/ShapeValidationPort.java:24` | `ShaclValidationPort` |
| `ValidationSchema` | `ontology-core/src/main/java/org/sequeless/ontology/api/ValidationSchema.java:13` | `SchemaValidationSchema` |
| `OntologyDocumentStore` | `ontology-core/src/main/java/org/sequeless/ontology/spi/OntologyDocumentStore.java:35` | `PostgresOntologyDocumentStore`, `InMemoryOntologyDocumentStore` |
| `SchemaSource` | `schema-contract/src/main/java/org/sequeless/ontology/schema/spi/SchemaSource.java:18` | `JenaOntologyPort`, `InMemoryOntologyPort` |
| `BehaviourSource` | `behaviour-contract/src/main/java/org/sequeless/ontology/behaviour/spi/BehaviourSource.java:18` | `JenaOntologyPort`, `InMemoryOntologyPort` |
| `AutomationSource` | `automation-contract/src/main/java/org/sequeless/ontology/automation/spi/AutomationSource.java:18` | `JenaOntologyPort`, `InMemoryOntologyPort` |

### Sealed types

Each sealed type permits only the subtypes below.

| Sealed type | Declared at | Permits |
| --- | --- | --- |
| `PropertyDefinition` | `schema-contract/src/main/java/org/sequeless/ontology/schema/api/PropertyDefinition.java:16` | `AttributeDefinition`, `RelationshipDefinition` |
| `TriggerSpec` | `behaviour-contract/src/main/java/org/sequeless/ontology/behaviour/api/TriggerSpec.java:20` | `UserActionTrigger`, `OnChangeTrigger`, `TimerTrigger`, `ExternalSignalTrigger` |
| `DerivationRule` | `behaviour-contract/src/main/java/org/sequeless/ontology/behaviour/api/DerivationRule.java:27` | `RollupRule`, `PluginRule` |
| `Action` | `automation-contract/src/main/java/org/sequeless/ontology/automation/api/Action.java:14` | `SetPropertyAction`, `CreateObjectAction`, `WebhookAction`, `LogAction` |

### Exceptions

These types report a missing or inconsistent Ontology.

| Exception | Declared at | Role |
| --- | --- | --- |
| `NoConsistentOntologyException` | `schema-contract/src/main/java/org/sequeless/ontology/schema/spi/NoConsistentOntologyException.java:10` | Unchecked failure of a read port when no consistent Ontology is active. |
| `OntologyException` | `ontology-core/src/main/java/org/sequeless/ontology/api/OntologyException.java:28` | Carries an `OntologyReport` when an Ontology is inconsistent. Extends `NoConsistentOntologyException`. |

Each contract module has its public types in `api` and its extension points in `spi`.

Wiring happens in the deployable application. `JenaOntologyPort` has a private constructor (`JenaOntologyPort.java:183`). Use one of its public factories: `fromDocument` (line 207), `fromSource` (line 230), or `fromStore` (line 267). `PostgresOntologyDocumentStore` takes a `DataSource` in its constructor (`PostgresOntologyDocumentStore.java:37`). No module registers its classes with `ServiceLoader`.

### Importing a document

`JenaOntologyPort.importDocument` builds and checks the Ontology. It activates the document only after the check passes (`JenaOntologyPort.java:371-416`, `:443-521`).

```mermaid
sequenceDiagram
  participant Caller
  participant Port as JenaOntologyPort
  participant Builder as OntModelBuilder
  participant Checker as ConsistencyChecker
  participant Mapper as SnapshotMapper
  participant Store as OntologyDocumentStore (Postgres or InMemory)
  Caller->>Port: importDocument(scope, document, mode)
  Port->>Builder: build(stream, reasoner)
  Builder-->>Port: OntModel
  Port->>Checker: check(model)
  Checker-->>Port: OntologyReport
  Port->>Mapper: map(model)
  Mapper-->>Port: MappingResult
  alt document is inconsistent
    Port-->>Caller: OntologyException
  else document is consistent
    Port->>Store: activate(scope, document)
    Store-->>Port: stored version
    Port-->>Caller: ImportReport
  end
```

For an inconsistent document, the port throws `OntologyException` and does not activate the document in the store. Without a store, the port assigns the version itself (`JenaOntologyPort.java:393`).

### Validating an object

`ShaclValidationPort` reads the shapes from the active Ontology (`ShaclValidationPort.java:59-75`).

```mermaid
sequenceDiagram
  participant Caller
  participant Shacl as ShaclValidationPort
  participant Port as JenaOntologyPort
  participant Builder as ShaclDataGraphBuilder
  participant Validator as ShaclValidator
  Caller->>Shacl: validate(scope, schema, object)
  Shacl->>Port: currentModel(scope)
  Port-->>Shacl: OntModel (shapes graph)
  Shacl->>Builder: build(schema, object)
  Builder-->>Shacl: data graph
  Shacl->>Validator: validate(shapes, data graph)
  Validator-->>Shacl: ValidationReport
  Shacl-->>Caller: List of ShapeViolation
```

## Status

All modules are pre-1.0. Releases deploy to GitHub Packages, at the repository named in the `distributionManagement` section of the root [`pom.xml`](pom.xml).

The versions below come from [`.release-please-manifest.json`](.release-please-manifest.json). release-please releases each module on its own, as [`release-please-config.json`](release-please-config.json) sets.

| Module | Version |
| --- | --- |
| `ontology-core` | 0.3.0 |
| `schema-contract` | 0.3.0 |
| `behaviour-contract` | 0.3.0 |
| `automation-contract` | 0.3.0 |
| `ontology-jena-adapter` | 0.5.0 |
| `ontology-postgres-adapter` | 0.2.0 |
| `ontology-testfixtures` | 0.3.0 |

### Recent and open work

Recent merged work:

- PR #29 adds the `sq:filterable` and `sq:sortable` schema hints. It closes issue #21.
- PR #27 adds the PostgreSQL ontology document store.
- PR #22 makes `NoConsistentOntologyException` the typed port failure.
- PR #14 adds the validation API and its Jena implementation.
- PR #26 completes this repository's part of the facet contract change to sequeless-query. [ADR 0005](docs/adr/0005-facet-core-moves-to-sequeless-query.md) records the decision.

Open now:

- PR #35 updates Maven dependencies, including Spotless from 2.46.1 to 3.12.0.
- Issue #1 is the Renovate dependency dashboard.

### Deferred in code

- The state-machine interpreter is a later phase (`behaviour-contract/src/main/java/org/sequeless/ontology/behaviour/api/StateMachineDefinition.java:9-10`).
- `ImportMode` declares only `REPLACE`. `JenaOntologyPort` rejects every other mode (`JenaOntologyPort.java:375-377`).

## Build and test

Requires JDK 25. The repository commits the Maven wrapper (`./mvnw`), so you need no local Maven install.

```bash
make verify    # full build, tests, and quality gates
make test      # fast unit tests only
make fmt       # apply formatting
make new-adr title="Some decision"   # make a new ADR
```

`make verify` runs `./mvnw -B verify`. Each module takes its Java and POM formatting from sequeless-build-parent. The root POM sorts only itself.

## Documentation

- [`docs/adr/`](docs/adr/): architecture decision records.
  - [ADR 0004](docs/adr/0004-thin-core-jena-adapter-independent-versions.md): a thin `ontology-core`, the Jena adapter, and one version per module. Deployable applications do the wiring. Status: proposed.
  - [ADR 0006](docs/adr/0006-supersede-0001-in-part.md): supersedes two clauses of ADR 0001. Status: proposed.
- [`CONTRIBUTING.md`](CONTRIBUTING.md): the workflow, commit rules and quality gates.
- [`CHANGELOG.md`](CHANGELOG.md): the legacy semantic-release history. No tool updates it.
- Module changelogs, which release-please writes: [`ontology-core`](ontology-core/CHANGELOG.md), [`schema-contract`](schema-contract/CHANGELOG.md), [`behaviour-contract`](behaviour-contract/CHANGELOG.md), [`automation-contract`](automation-contract/CHANGELOG.md), [`ontology-jena-adapter`](ontology-jena-adapter/CHANGELOG.md), [`ontology-postgres-adapter`](ontology-postgres-adapter/CHANGELOG.md), and [`ontology-testfixtures`](ontology-testfixtures/CHANGELOG.md).

## Related repositories

- `sequeless-query`: uses `schema-contract`.
- `sequeless-automation`: uses the ontology contracts, `schema-contract`, `behaviour-contract` and `automation-contract`.
- `sequeless-prototype`: the host application, whose `sequeless-app` module uses `ontology-core`, `schema-contract`, `behaviour-contract`, `automation-contract` and `ontology-jena-adapter`.
- `sequeless-build`: publishes `sequeless-bom`, which pins the ontology modules, including `ontology-jena-adapter`.

## License

This project uses the [Apache License, Version 2.0](LICENSE).
