# Changelog

* The following workspace dependencies were updated
    * org.sequeless:automation-contract bumped to 0.2.0,
    * org.sequeless:behaviour-contract bumped to 0.2.0,
    * org.sequeless:ontology-testfixtures bumped to 0.2.0

* The following workspace dependencies were updated
    * org.sequeless:automation-contract bumped to 0.4.0,
    * org.sequeless:ontology-testfixtures bumped to 0.4.1

* The following workspace dependencies were updated
    * org.sequeless:automation-contract bumped to 0.5.0,
    * org.sequeless:behaviour-contract bumped to 0.5.0,
    * org.sequeless:ontology-core bumped to 0.5.0,
    * org.sequeless:ontology-testfixtures bumped to 0.5.2

## [0.8.0](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.7.2...ontology-jena-adapter-v0.8.0) (2026-12-13)


### Features

* **ontology:** add issue positions, transition label and validate-only import ([615fb07](https://github.com/sequeless/sequeless-ontology/commit/615fb07fc78aa6efd9069ab62178fb7ce71165af))
* **ontology:** implement the S2b validation api in ontology-jena-adapter ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([f4d70b1](https://github.com/sequeless/sequeless-ontology/commit/f4d70b1ffb3547dc5e97a20f5ac40dd766bd89ac))
* **ontology:** import the ontology from sequeless-prototype@8ee2360 ([b2ff8a6](https://github.com/sequeless/sequeless-ontology/commit/b2ff8a689f288c9ac810c3482e84029a4eecd759))
* **schema:** add sq:filterable and sq:sortable hints (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([8e89720](https://github.com/sequeless/sequeless-ontology/commit/8e897207f00136b87a857f40e93e9096cfbedfff))
* **schema:** NoConsistentOntologyException is the typed port failure (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([0ba11cf](https://github.com/sequeless/sequeless-ontology/commit/0ba11cf901fa3cecc1d9a8185ded39745cb1bd0a))


### Bug Fixes

* **ontology:** address the S2b review findings ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([8b11d68](https://github.com/sequeless/sequeless-ontology/commit/8b11d68f4308f41ccf05b7136775bedb46d31558))
* **ontology:** coerce sq:value with the most specific range, as the snapshot does ([10f5a57](https://github.com/sequeless/sequeless-ontology/commit/10f5a576329b2db951aa845ef68ac20794c57368))
* **ontology:** correct the imported docs, the ArchUnit allow-list, and the release config (S2 review) ([76f5d43](https://github.com/sequeless/sequeless-ontology/commit/76f5d4306b2bc541c1b8c9093298e4722ceeea91))
* **ontology:** match the prototype's supertype walk and document the unknown-type throw ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([891ba3e](https://github.com/sequeless/sequeless-ontology/commit/891ba3e3a8827e14527b4f23e63fa57d7c6f78a2))
* use the sequeless.org namespace IRIs ([b72d63d](https://github.com/sequeless/sequeless-ontology/commit/b72d63dc0373bac926fb4ec4ac90dc5be741dcf1))


### Documentation

* **ontology:** correct the XSD range javadoc about its only caller ([41a1253](https://github.com/sequeless/sequeless-ontology/commit/41a1253212bfb63d995c6961f771dba940b796c7))
* **ontology:** drop the drift claim from the ImportResolver javadoc ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([bb211cc](https://github.com/sequeless/sequeless-ontology/commit/bb211ccdf7fd982d3694a8490f56467b5e6ea8e4))
* **ontology:** state the integral preference and the reasoner axiom ([28e0a2e](https://github.com/sequeless/sequeless-ontology/commit/28e0a2edb7bfe2a9146e7353bf195134bf231353))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:ontology-testfixtures bumped to 0.6.0

## [0.7.1](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.7.0...ontology-jena-adapter-v0.7.1) (2026-12-12)


### Bug Fixes

* use the sequeless.org namespace IRIs ([b72d63d](https://github.com/sequeless/sequeless-ontology/commit/b72d63dc0373bac926fb4ec4ac90dc5be741dcf1))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:ontology-testfixtures bumped to 0.5.1,
    * org.sequeless:schema-contract bumped to 0.3.1,
    * org.sequeless:automation-contract bumped to 0.4.1,
    * org.sequeless:behaviour-contract bumped to 0.4.1,
    * org.sequeless:ontology-core bumped to 0.4.1

## [0.7.0](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.6.1...ontology-jena-adapter-v0.7.0) (2026-12-07)


### Features

* **ontology:** add issue positions, transition label and validate-only import ([615fb07](https://github.com/sequeless/sequeless-ontology/commit/615fb07fc78aa6efd9069ab62178fb7ce71165af))
* **ontology:** implement the S2b validation api in ontology-jena-adapter ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([f4d70b1](https://github.com/sequeless/sequeless-ontology/commit/f4d70b1ffb3547dc5e97a20f5ac40dd766bd89ac))
* **ontology:** import the ontology from sequeless-prototype@8ee2360 ([b2ff8a6](https://github.com/sequeless/sequeless-ontology/commit/b2ff8a689f288c9ac810c3482e84029a4eecd759))
* **schema:** add sq:filterable and sq:sortable hints (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([8e89720](https://github.com/sequeless/sequeless-ontology/commit/8e897207f00136b87a857f40e93e9096cfbedfff))
* **schema:** NoConsistentOntologyException is the typed port failure (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([0ba11cf](https://github.com/sequeless/sequeless-ontology/commit/0ba11cf901fa3cecc1d9a8185ded39745cb1bd0a))


### Bug Fixes

* **ontology:** address the S2b review findings ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([8b11d68](https://github.com/sequeless/sequeless-ontology/commit/8b11d68f4308f41ccf05b7136775bedb46d31558))
* **ontology:** coerce sq:value with the most specific range, as the snapshot does ([10f5a57](https://github.com/sequeless/sequeless-ontology/commit/10f5a576329b2db951aa845ef68ac20794c57368))
* **ontology:** correct the imported docs, the ArchUnit allow-list, and the release config (S2 review) ([76f5d43](https://github.com/sequeless/sequeless-ontology/commit/76f5d4306b2bc541c1b8c9093298e4722ceeea91))
* **ontology:** match the prototype's supertype walk and document the unknown-type throw ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([891ba3e](https://github.com/sequeless/sequeless-ontology/commit/891ba3e3a8827e14527b4f23e63fa57d7c6f78a2))


### Documentation

* **ontology:** correct the XSD range javadoc about its only caller ([41a1253](https://github.com/sequeless/sequeless-ontology/commit/41a1253212bfb63d995c6961f771dba940b796c7))
* **ontology:** drop the drift claim from the ImportResolver javadoc ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([bb211cc](https://github.com/sequeless/sequeless-ontology/commit/bb211ccdf7fd982d3694a8490f56467b5e6ea8e4))
* **ontology:** state the integral preference and the reasoner axiom ([28e0a2e](https://github.com/sequeless/sequeless-ontology/commit/28e0a2edb7bfe2a9146e7353bf195134bf231353))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:ontology-testfixtures bumped to 0.5.0

## [0.6.0](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.5.0...ontology-jena-adapter-v0.6.0) (2026-12-07)


### Features

* **ontology:** add issue positions, transition label and validate-only import ([615fb07](https://github.com/sequeless/sequeless-ontology/commit/615fb07fc78aa6efd9069ab62178fb7ce71165af))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:behaviour-contract bumped to 0.4.0,
    * org.sequeless:ontology-core bumped to 0.4.0,
    * org.sequeless:ontology-testfixtures bumped to 0.4.0,
    * org.sequeless:automation-contract bumped to 0.3.1

## [0.5.0](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.4.1...ontology-jena-adapter-v0.5.0) (2026-11-29)


### Features

* **ontology:** implement the S2b validation api in ontology-jena-adapter ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([f4d70b1](https://github.com/sequeless/sequeless-ontology/commit/f4d70b1ffb3547dc5e97a20f5ac40dd766bd89ac))
* **ontology:** import the ontology from sequeless-prototype@8ee2360 ([b2ff8a6](https://github.com/sequeless/sequeless-ontology/commit/b2ff8a689f288c9ac810c3482e84029a4eecd759))
* **schema:** add sq:filterable and sq:sortable hints (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([8e89720](https://github.com/sequeless/sequeless-ontology/commit/8e897207f00136b87a857f40e93e9096cfbedfff))
* **schema:** NoConsistentOntologyException is the typed port failure (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([0ba11cf](https://github.com/sequeless/sequeless-ontology/commit/0ba11cf901fa3cecc1d9a8185ded39745cb1bd0a))


### Bug Fixes

* **ontology:** address the S2b review findings ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([8b11d68](https://github.com/sequeless/sequeless-ontology/commit/8b11d68f4308f41ccf05b7136775bedb46d31558))
* **ontology:** coerce sq:value with the most specific range, as the snapshot does ([10f5a57](https://github.com/sequeless/sequeless-ontology/commit/10f5a576329b2db951aa845ef68ac20794c57368))
* **ontology:** correct the imported docs, the ArchUnit allow-list, and the release config (S2 review) ([76f5d43](https://github.com/sequeless/sequeless-ontology/commit/76f5d4306b2bc541c1b8c9093298e4722ceeea91))
* **ontology:** match the prototype's supertype walk and document the unknown-type throw ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([891ba3e](https://github.com/sequeless/sequeless-ontology/commit/891ba3e3a8827e14527b4f23e63fa57d7c6f78a2))


### Documentation

* **ontology:** correct the XSD range javadoc about its only caller ([41a1253](https://github.com/sequeless/sequeless-ontology/commit/41a1253212bfb63d995c6961f771dba940b796c7))
* **ontology:** drop the drift claim from the ImportResolver javadoc ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([bb211cc](https://github.com/sequeless/sequeless-ontology/commit/bb211ccdf7fd982d3694a8490f56467b5e6ea8e4))
* **ontology:** state the integral preference and the reasoner axiom ([28e0a2e](https://github.com/sequeless/sequeless-ontology/commit/28e0a2edb7bfe2a9146e7353bf195134bf231353))

## [0.4.1](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.4.0...ontology-jena-adapter-v0.4.1) (2026-11-28)

### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:automation-contract bumped to 0.3.0,
    * org.sequeless:behaviour-contract bumped to 0.3.0,
    * org.sequeless:ontology-core bumped to 0.3.0,
    * org.sequeless:ontology-testfixtures bumped to 0.3.0

## [0.4.0](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.3.0...ontology-jena-adapter-v0.4.0) (2026-11-28)


### Features

* **schema:** add sq:filterable and sq:sortable hints (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([8e89720](https://github.com/sequeless/sequeless-ontology/commit/8e897207f00136b87a857f40e93e9096cfbedfff))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:schema-contract bumped to 0.3.0,
    * org.sequeless:automation-contract bumped to 0.2.1,
    * org.sequeless:behaviour-contract bumped to 0.2.1,
    * org.sequeless:ontology-core bumped to 0.2.1,
    * org.sequeless:ontology-testfixtures bumped to 0.2.1

## [0.3.0](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.2.1...ontology-jena-adapter-v0.3.0) (2026-11-26)


### Features

* **ontology:** implement the S2b validation api in ontology-jena-adapter ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([f4d70b1](https://github.com/sequeless/sequeless-ontology/commit/f4d70b1ffb3547dc5e97a20f5ac40dd766bd89ac))
* **ontology:** import the ontology from sequeless-prototype@8ee2360 ([b2ff8a6](https://github.com/sequeless/sequeless-ontology/commit/b2ff8a689f288c9ac810c3482e84029a4eecd759))
* **schema:** NoConsistentOntologyException is the typed port failure (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([0ba11cf](https://github.com/sequeless/sequeless-ontology/commit/0ba11cf901fa3cecc1d9a8185ded39745cb1bd0a))


### Bug Fixes

* **ontology:** address the S2b review findings ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([8b11d68](https://github.com/sequeless/sequeless-ontology/commit/8b11d68f4308f41ccf05b7136775bedb46d31558))
* **ontology:** coerce sq:value with the most specific range, as the snapshot does ([10f5a57](https://github.com/sequeless/sequeless-ontology/commit/10f5a576329b2db951aa845ef68ac20794c57368))
* **ontology:** correct the imported docs, the ArchUnit allow-list, and the release config (S2 review) ([76f5d43](https://github.com/sequeless/sequeless-ontology/commit/76f5d4306b2bc541c1b8c9093298e4722ceeea91))
* **ontology:** match the prototype's supertype walk and document the unknown-type throw ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([891ba3e](https://github.com/sequeless/sequeless-ontology/commit/891ba3e3a8827e14527b4f23e63fa57d7c6f78a2))


### Documentation

* **ontology:** correct the XSD range javadoc about its only caller ([41a1253](https://github.com/sequeless/sequeless-ontology/commit/41a1253212bfb63d995c6961f771dba940b796c7))
* **ontology:** drop the drift claim from the ImportResolver javadoc ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([bb211cc](https://github.com/sequeless/sequeless-ontology/commit/bb211ccdf7fd982d3694a8490f56467b5e6ea8e4))
* **ontology:** state the integral preference and the reasoner axiom ([28e0a2e](https://github.com/sequeless/sequeless-ontology/commit/28e0a2edb7bfe2a9146e7353bf195134bf231353))

## [0.2.0](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.1.2...ontology-jena-adapter-v0.2.0) (2026-11-26)


### Features

* **schema:** NoConsistentOntologyException is the typed port failure (Refs [#21](https://github.com/sequeless/sequeless-ontology/issues/21)) ([0ba11cf](https://github.com/sequeless/sequeless-ontology/commit/0ba11cf901fa3cecc1d9a8185ded39745cb1bd0a))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:ontology-core bumped to 0.2.0,
    * org.sequeless:schema-contract bumped to 0.2.0,
    * org.sequeless:automation-contract bumped to 0.1.1,
    * org.sequeless:behaviour-contract bumped to 0.1.1,
    * org.sequeless:ontology-testfixtures bumped to 0.1.1

## [0.1.2](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.1.1...ontology-jena-adapter-v0.1.2) (2026-11-13)


### Documentation

* **ontology:** correct the XSD range javadoc about its only caller ([41a1253](https://github.com/sequeless/sequeless-ontology/commit/41a1253212bfb63d995c6961f771dba940b796c7))
* **ontology:** state the integral preference and the reasoner axiom ([28e0a2e](https://github.com/sequeless/sequeless-ontology/commit/28e0a2edb7bfe2a9146e7353bf195134bf231353))

## [0.1.1](https://github.com/sequeless/sequeless-ontology/compare/ontology-jena-adapter-v0.1.0...ontology-jena-adapter-v0.1.1) (2026-11-13)


### Bug Fixes

* **ontology:** coerce sq:value with the most specific range, as the snapshot does ([10f5a57](https://github.com/sequeless/sequeless-ontology/commit/10f5a576329b2db951aa845ef68ac20794c57368))

## 0.1.0 (2026-11-11)


### Features

* **ontology:** implement the S2b validation api in ontology-jena-adapter ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([f4d70b1](https://github.com/sequeless/sequeless-ontology/commit/f4d70b1ffb3547dc5e97a20f5ac40dd766bd89ac))
* **ontology:** import the ontology from sequeless-prototype@8ee2360 ([b2ff8a6](https://github.com/sequeless/sequeless-ontology/commit/b2ff8a689f288c9ac810c3482e84029a4eecd759))


### Bug Fixes

* **ontology:** address the S2b review findings ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([8b11d68](https://github.com/sequeless/sequeless-ontology/commit/8b11d68f4308f41ccf05b7136775bedb46d31558))
* **ontology:** correct the imported docs, the ArchUnit allow-list, and the release config (S2 review) ([76f5d43](https://github.com/sequeless/sequeless-ontology/commit/76f5d4306b2bc541c1b8c9093298e4722ceeea91))
* **ontology:** match the prototype's supertype walk and document the unknown-type throw ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([891ba3e](https://github.com/sequeless/sequeless-ontology/commit/891ba3e3a8827e14527b4f23e63fa57d7c6f78a2))


### Documentation

* **ontology:** drop the drift claim from the ImportResolver javadoc ([#39](https://github.com/sequeless/sequeless-ontology/issues/39)) ([bb211cc](https://github.com/sequeless/sequeless-ontology/commit/bb211ccdf7fd982d3694a8490f56467b5e6ea8e4))
