# Generators

**Module:** `commons-generator` (depends on `commons-base-util`)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-generator</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

Package root: `com.highkeen.commons.generator`

For database-backed sequences (guaranteed unique across instances) see [`MongoCounterUtil`](core-api.md#mongocounterutil).

---

## `SequenceGenerator`

Snowflake-style 64-bit ID generator, returned as a decimal string. Layout: 41 bits time since 2015-01-01 UTC · 10 bits node ID · 12 bits sequence (up to 4096 IDs per ms per node). The node ID is derived from the host MAC addresses, so different hosts produce different IDs without coordination.

| Method | Description |
|---|---|
| `static SequenceGenerator getInstance()` | JVM-wide singleton. |
| `synchronized String nextId()` | Next ID, e.g. `"1938475620193847296"`. Monotonically increasing per JVM. Throws `IllegalStateException` if the system clock moves backwards. |

```java
String memberId = SequenceGenerator.getInstance().nextId();
```

> Two containers on the same host (sharing a MAC) or with identical virtual MACs can get the same node ID. Use a DB sequence when strict global uniqueness is required.

---

## `CodeGenerationUtil`

Spring `@Component`.

| Method | Description |
|---|---|
| `String getCode(String prefix)` | `prefix` + 6 random digits, e.g. `PL482913`. **Not** guaranteed unique — check for collisions or use a sequence. |

```java
@Autowired CodeGenerationUtil codeGenerationUtil;

String planCode = codeGenerationUtil.getCode(CodePrefix.PLAN);       // "PL036172"
String agentCode = codeGenerationUtil.getCode(CodePrefix.AGENT);     // "AG771205"
```

---

## `BillNumberGeneration`

| Method | Result |
|---|---|
| `static String getBillNumberGeneration(String delimiter, String orgCode, String type, String sequenceNumber)` | `orgCode<d>YYYY<d>MM<d>type-sequence` (current date, JVM zone) |

```java
String invoiceNo = BillNumberGeneration.getBillNumberGeneration(
        CommonConstant.FRONT_SLASH, "HK01", CommonConstant.INV, "000123");
// "HK01/2026/12/INV-000123"
```

---

## Constants

### `CodePrefix`

Two-letter prefixes for entity codes (`com.highkeen.commons.generator.constant.CodePrefix`). Selected values:

| Constant | Value | | Constant | Value |
|---|---|---|---|---|
| `CLIENT` | `CL` | | `PLAN` | `PL` |
| `PROSPECT` | `PR` | | `PRODUCT` | `PD` |
| `AGENT` | `AG` | | `BENEFIT` | `BE` |
| `PROVIDER` | `PO` | | `BENEFIT_HIERARCHY` | `BH` |
| `POLICY_NUMBER` | `PN` | | `GROUP_CLIENT` | `GC` |
| `SERVICE` | `SR` | | `TPA` | `TP` |

See the source for the full list (≈50 constants).

> Several prefixes are shared: `PR` (`PROSPECT`, `PARAMETER`), `CT` (`CLIENT_TYPE`, `CARD_TYPE`), `ST` (`STATE`, `SERVICE_TYPE`), `PD` (`PRODUCT`, `PARAMETER_DATA_TYPE`), `MC` (`MODE_OF_COMUNICATION`, `MEMBER_CONFIG_CONFIGURATION`). Don't rely on the prefix alone to identify the entity type.

### `CommonConstant`

String constants: `INV`, `RCV`, `QTN`, `RCR`, `INR`, `INVOICE`, `RECEIPT`, `QUOTATION`, `ENDORSEMENT`, `COMMA_DELIMITER` (`,`), `FRONT_SLASH` (`/`), `BACK_SLASH` (`\`), `TRUE`, `FALSE`, `CUSTOM`, `DYNAMIC`, `CODE` (`{code}`).
