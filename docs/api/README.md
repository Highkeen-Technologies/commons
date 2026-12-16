# Highkeen Commons — API reference

Per-module reference with usage examples. Start with the [project README](../../README.md) for installation and configuration.

| # | Document | Modules | Read this when you need to... |
|---|---|---|---|
| 1 | [Exceptions & error handling](exception.md) | `commons-exception`, `commons-api-client-exception-handler-reactive` | Throw business errors with the right HTTP status; map errors from other services |
| 2 | [Base utilities & validators](base-util.md) | `commons-base-util` | Validate/convert field values, date maths, JSON helpers, `Page` deserialization |
| 3 | [Servlet & reactive utilities](util.md) | `commons-util`, `commons-util-reactive` | Global JSON error responses, misc helpers, JDBC setters |
| 4 | [DTOs](dto.md) | `commons-dto` | Paging requests, addresses, email, bulk-upload process DTOs, shared enums |
| 5 | [Generators](generator.md) | `commons-generator` | Unique IDs, entity codes, bill numbers |
| 6 | [Axon 5 integration](axon.md) | `commons-security-util`, `commons-security-util-reactive` | Record who sent each command/event; validate commands |
| 7 | [Data access](dao.md) | `commons-dao-*` | Base entities with audit columns, paginated/criteria repositories |
| 8 | [Security](security.md) | `commons-security-*`, `commons-reactive-security`, `commons-security-util*` | Keycloak JWT protection, current user, service-to-service tokens |
| 9 | [Reactive HTTP client](http-client-reactive.md) | `commons-api-http-client-reactive*` | Call APIs defined as configuration; fetch several look-ups at once |
| 10 | [Rule engine](rule-engine.md) | `commons-rule-engine-reactive` | Evaluate MVEL business rules, with values from other services |
| 11 | [File storage & processing](file-storage.md) | `commons-file-storage-processor` | Store uploads; stream CSV/Excel in and out |

Also see [KNOWN-ISSUES](../KNOWN-ISSUES.md).

## End-to-end example: member bulk upload

How the modules fit together in a typical reactive service:

1. **Upload** — controller saves the file with `FileStorage` ([file-storage](file-storage.md#example--save-an-uploaded-file-webflux)); user identity from `UserMetaDataContextHolderReactive` ([security](security.md#usermetadatacontextholderreactive)).
2. **Track** — create a `ProcessRequest` with `DefaultProcessStepProvider.get()` ([dto](dto.md#processstep-and-defaultprocessstepprovider)); ID from `SequenceGenerator` ([generator](generator.md#sequencegenerator)); persist via an R2DBC repository ([dao](dao.md#commons-dao-rdbms-reactive)).
3. **Parse** — `ExcelParserImpl` streams rows ([file-storage](file-storage.md#excelparserimpl)).
4. **Validate fields** — `BasicFieldValidator` against the upload's `Field` list ([base-util](base-util.md#basicfieldvalidator)); allowed values fetched with `APIResponseAggregator` ([http-client](http-client-reactive.md#apiresponseaggregator)).
5. **Validate rules** — row-level business rules through `ReactiveRuleEngine` ([rule-engine](rule-engine.md)).
6. **Report** — write failures with `ExcelFileWriterImpl` ([file-storage](file-storage.md#excelfilewriterimpl)); mark the `REPORT` step `COMPLETED`.
7. **Errors** — anything thrown as `HighkeenException` is rendered as JSON by `HighkeenReactiveExceptionHandler` ([util](util.md#highkeenreactiveexceptionhandler)).
