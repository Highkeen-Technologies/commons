# DTOs

**Module:** `commons-dto` — no internal dependencies.

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-dto</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

Package root: `com.highkeen.commons.api.v1.dto`. All classes use Lombok getters/setters/builders unless stated.

---

## Request / response helpers

### `PageRequest`

Bind paging query parameters in controllers. Bean-validated.

| Field | Default | Constraint |
|---|---|---|
| `int page` | `0` | `@Min(0)` |
| `int size` | `10` | `@Min(1)` |
| `boolean summary` | `true` | Return summary projection |
| `Boolean active` | `null` | Filter by active flag |
| `List<String> sort` | `null` | Entries like `"name"` or `"createdDate dsc"` — see [`SortUtil`](dao.md#sortutil) |

```java
@GetMapping("/plans")
Mono<Page<PlanDto>> list(@Valid PageRequest req) {
    Pageable pageable = org.springframework.data.domain.PageRequest.of(
            req.getPage(), req.getSize(),
            req.getSort() == null ? Sort.unsorted() : SortUtil.buidSort(req.getSort()));
    return planService.list(pageable, req.getActive());
}
```

```http
GET /plans?page=0&size=20&sort=name&sort=rowCreatedDate%20dsc&active=true
```

### `DataWrapper<T>`

Wraps a payload as `{ "data": ... }`.

```java
return Mono.just(new DataWrapper<>(List.of("GOLD", "SILVER")));   // {"data":["GOLD","SILVER"]}
```

### `PairDto<K, V>`

Serializable key/value pair: `PairDto.of("IN", "India")`.

### `CommonDTO`

`{ id, name }` with `@NotBlank name` — use for simple lookup values.

### `TimeZone`

`{ id, displayName }` — produced by `CommonUtil.TIMEZONES`.

---

## Address

### `AddressDto`

| Field | Type |
|---|---|
| `id` | `String` |
| `addressDetails` | `Map<String, Object>` (free-form: line1, city, pin, ...) |
| `addressType` | `AddressType` (`PERMANENT_ADDRESS`, `CURRENT_ADDRESS`) |

```java
AddressDto address = AddressDto.builder()
        .addressType(AddressType.CURRENT_ADDRESS)
        .addressDetails(Map.of("line1", "12 MG Road", "city", "Bengaluru", "pin", "560001"))
        .build();
```

Convert to/from the domain `Address` with [`AddressUtil`](core-api.md#addressutil).

---

## Email

### `SendMailRequestDto`

| Field | Notes |
|---|---|
| `templeteId` | Template code |
| `language` | e.g. `en` |
| `recipientEmails` | `String[]` |
| `mailSubject`, `mailSubjectArgs` | Subject or subject-template arguments |
| `mailBodyArgMap` | Template variables |
| `attachments` | `List<EmailAttachment>` |
| `deleteAttachedFile` | Default `true` |
| `attachedLink` | Optional link |

### `EmailAttachment`

Created with `EmailAttachment.create(fileName, contentType, file)`.

```java
SendMailRequestDto mail = SendMailRequestDto.builder()
        .templeteId("POLICY_ISSUED")
        .language("en")
        .recipientEmails(new String[] { member.getEmail() })
        .mailBodyArgMap(Map.of("policyNo", policy.getNumber()))
        .attachments(List.of(EmailAttachment.create("policy.pdf", "application/pdf", pdfFile)))
        .deleteAttachedFile(true)
        .build();
```

---

## API configuration DTOs

REST-facing versions of the [HTTP client](http-client-reactive.md) value objects, used when API definitions are stored/edited through an API.

| DTO | Fields |
|---|---|
| `ApiConfigurationDto` | `url`, `alias`, `pathVaraibles`, `queryParameters`, `response` |
| `PathVariableDto` | `urlPlaceholder`, `alias`, `info` |
| `QueryParameterDto` | `urlPlaceholder`, `alias`, `info`, `required` |
| `ResponseDto` | `type`, `properties`, `path`, `responseType` |

---

## Process requests (bulk upload pipeline)

Package `com.highkeen.commons.api.v1.dto.vo`.

### `ProcessRequest`

| Field | Type |
|---|---|
| `fileName`, `uri`, `reportFileUri` | `String` |
| `status` | `Status` |
| `totalRecords`, `successfullyProcessedRecordCount`, `unsuccessProcessedRecordCount` | `Long` |
| `steps` | `List<ProcessStep>` |
| `processRequestDataSourceType` | `JSON` / `FILE` |
| `params` | `Map<String, Object>` |

### `ProcessStep` and `DefaultProcessStepProvider`

`ProcessStep{ ProcessRequestStep name, Status status }`. `DefaultProcessStepProvider.get()` returns a fresh list with every `ProcessRequestStep` (`LOAD`, `VALIDATION`, `REPORT`) set to `PENDING`.

```java
ProcessRequest request = ProcessRequest.builder()
        .fileName("members.xlsx")
        .uri("/uploads/2026/12/members.xlsx")
        .status(Status.PENDING)
        .processRequestDataSourceType(ProcessRequestDataSourceType.FILE)
        .steps(DefaultProcessStepProvider.get())
        .params(Map.of("planCode", "PL123456"))
        .build();

// later: mark validation done
request.getSteps().stream()
       .filter(s -> s.getName() == ProcessRequestStep.VALIDATION)
       .forEach(s -> s.setStatus(Status.COMPLETED));
```

### `ProcessStepResponse` (polymorphic)

Serialized with a `type` discriminator:

| `type` | Class | Extra fields |
|---|---|---|
| `DP` | `DumpProcessStepResponse` | `totalRecords` |
| `VP` | `ValidateProcessStepResponse` | `successRecords`, `failedRecords`, `processedIds` |
| `RP` | `ReportProcessStepResponse` | `generated`, `fileName` |

```json
{ "type": "VP", "successRecords": 98, "failedRecords": 2, "processedIds": ["M-1", "M-2"] }
```

### `ValidationErrorMessage`

`{ code, desc }` — one validation failure.

---

## Other DTOs

| Class | Fields |
|---|---|
| `FtpConnectionParameters` | `host`, `workingDirectory`, `username`, `password`, `hostKey`, `passPhrase`, `pullOnStartup` |
| `WorkflowJobStepStatus` | `status`, `errorLog` |

---

## Enums

| Enum | Package | Values |
|---|---|---|
| `Status` | `.constant` | `PENDING`, `INPROGRESS`, `COMPLETED`, `FAILED`, `ACCEPTED`, `REJECTED` |
| `ExecutionStatus` | root | `INITIALIZED`, `RUNNING`, `SCHEDULED`, `COMPLETED`, `FAILED`, `COMPLETE_WITH_ERROR`, `COMPLETE_WITH_SUCCESS`, `SKIPPED` |
| `ProcessRequestStep` | `.constant` | `LOAD(0)`, `VALIDATION(1)`, `REPORT(2)` |
| `ProcessRequestDataSourceType` | `.constant` | `JSON`, `FILE` |
| `AddressType` | `.constant` | `PERMANENT_ADDRESS`, `CURRENT_ADDRESS` |
| `ApprovalStatus` | `.constant` | `PENDING`, `REJECTED`, `ACCEPTED` |
| `FinalDecission` | `.constant` | `APPROVED`, `REJECTED` |
| `ClientType` | `.constant` | `RETAIL`, `GROUP` |
| `ContactType` | `.constant` | `PRIMARY`, `ALTERNATE` |
| `EndorsementAction` | `.constant` | `ADDITION`, `CATEGORY_CHANGE`, `UPDATE_BASIC_DETAILS`, `CHANGE_IN_DOB`, `CHANGE_IN_RELATIONSHIP`, `CHANGE_IN_GENDER`, `DELETION` |
| `FundManagedBy` | `.constant` | `INSURED`, `FUNDED` |
| `PaymentFrequency` | `.constant` | `PER_DAY`, `PER_MONTH`, `PER_QUARTER`, `HALF_YEARLY`, `PER_ANNUM` |
