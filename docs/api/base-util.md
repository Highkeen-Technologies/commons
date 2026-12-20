# Base utilities & validators

**Module:** `commons-base-util` (depends on `commons-exception`; Jackson 3 through `spring-boot-jackson`)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-base-util</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Package root: `com.highkeen.commons.util`

---

## Data-type validation

Package `com.highkeen.commons.util.validator`. Used to validate and convert raw values (for example cells from an uploaded CSV/Excel row) against a field definition.

### `DataType`

Enum of supported types. Each constant carries a validator and a default error code/message.

| Constant | Validator | `validationErrorCode` | Converts to |
|---|---|---|---|
| `STRING` | `StringValidator` | `ERR-VALIDATION-FAILED-01` | `String` |
| `BOOLEAN` | `BooleanDataTypeValidator` | `ERR-VALIDATION-02` | `Boolean` |
| `DATE` | `DateDataTypeValidator` | `ERR-VALIDATION-DATE-03` | `java.util.Date` |
| `LONG` | `LongDataTypeValidator` | `ERR-VALIDATION-LONG-04` | `Long` |
| `DOUBLE` | `DoubleDataTypeValidator` | `ERR-VALIDATION-DOUBLE-05` | `Double` |
| `PAN` | `PanValidator` | `ERR-VALIDATION-PAN-06` | `String` |
| `JSON` | `JsonValidator` | `ERR-VALIDATION-JSON-08` | `Map` / `List` / scalar |
| `CURRENCY` | `CurrencyValidator` | `ERR-VALIDATION-CURRENCY-10` | `BigDecimal` |
| `EMAIL` | `EmailValidator` | `ERR-VALIDATION-EMAIL-10` | `String` |

Accessors: `getDataTypeValidator()`, `getValidationErrorCode()`, `getValidationErrorMessage()`.

### `DataTypeValidator`

```java
public interface DataTypeValidator {
    Object validateAndConvert(Object data, String pattern);
}
```

`pattern` meaning depends on the validator:

| Validator | `pattern` argument | Accepts |
|---|---|---|
| `StringValidator` | Regex the whole value must match; `null` = any string | any value, as `toString()` |
| `PanValidator` | ignored | Indian PAN, e.g. `ABCDE1234F` |
| `EmailValidator` | ignored | `name@domain.tld` |
| `LongDataTypeValidator` | ignored | `Integer`/`Long`/`Short`/`Byte`, a whole `BigDecimal`/`BigInteger` in `long` range, or a string such as `"42"` |
| `DoubleDataTypeValidator` | ignored | any `Number`, or a string such as `"12.5"`; `NaN` and infinity are rejected |
| `BooleanDataTypeValidator` | ignored | `Boolean`, or the strings `true` / `false` (any case) |
| `DateDataTypeValidator` | `SimpleDateFormat` pattern, default `dd-MM-yyyy` | `Date`, or a string matching the pattern exactly (no lenient roll-over such as 31-02) |
| `CurrencyValidator` | Locale as `en_US` or `en-US`, default `en_IN` | `Number`, or a string with or without the currency symbol (`"₹1,250.50"`, `"1,250.50"`) |
| `JsonValidator` | ignored | a JSON string |

Contract: a validator returns the converted value, or throws `HighkeenException` with code `ERR-10` and a message saying what was wrong. It never returns `false` or the unconverted input. `null` is always invalid. `BasicFieldValidator` handles optional fields.

```java
Date dob = (Date) DataType.DATE.getDataTypeValidator()
        .validateAndConvert("1990-04-21", "yyyy-MM-dd");

BigDecimal premium = (BigDecimal) DataType.CURRENCY.getDataTypeValidator()
        .validateAndConvert("$1,250.50", "en_US");          // → 1250.50 ("1,250.50" works too)

Object json = DataType.JSON.getDataTypeValidator()
        .validateAndConvert("{\"plan\":\"GOLD\"}", null);   // → Map {plan=GOLD}

DataType.EMAIL.getDataTypeValidator().validateAndConvert("not-an-email", null);
// → HighkeenException ERR-10 "Value does not match the expected format"
```

### `BasicFieldValidator`

```java
static Object valid(Field field, Object value)
```

Validates `value` against a `Field`. A `null` or blank value counts as missing: for a required field it throws `HighkeenException` (`ERR-10`, "`NAME` is required"); for an optional field it returns `null` without validating.

```java
import com.highkeen.commons.util.validator.BasicFieldValidator;
import com.highkeen.commons.util.validator.DataType;
import com.highkeen.commons.util.vo.Field;

Field dobField = Field.builder()
        .name("DATE_OF_BIRTH")
        .required(true)
        .dataType(DataType.DATE)
        .format("dd/MM/yyyy")
        .sourceApiId(Optional.empty())
        .build();

Date dob = (Date) BasicFieldValidator.valid(dobField, "21/04/1990");
```

### Validating a whole row

```java
Map<String, Object> row = Map.of("NAME", "Asha", "DATE_OF_BIRTH", "21/04/1990", "SUM_INSURED", "500000");

List<Field> fields = List.of(
    Field.builder().name("NAME").required(true).dataType(DataType.STRING).build(),
    Field.builder().name("DATE_OF_BIRTH").required(true).dataType(DataType.DATE).format("dd/MM/yyyy").build(),
    Field.builder().name("SUM_INSURED").required(false).dataType(DataType.DOUBLE).build());

Map<String, Object> converted = new LinkedHashMap<>();
List<String> errors = new ArrayList<>();
for (Field f : fields) {
    try {
        converted.put(f.getName(), BasicFieldValidator.valid(f, row.get(f.getName())));
    } catch (HighkeenException e) {
        errors.add(f.getName() + ": " + f.getDataType().getValidationErrorMessage());
    }
}
```

---

## Field / rule definitions

Package `com.highkeen.commons.util.vo`.

### `Field`

Builder + getters/setters. Bean-validation annotations included.

| Property | Type | Notes |
|---|---|---|
| `name` | `String` | Column / attribute name. Required. |
| `required` | `boolean` | |
| `dataType` | `DataType` | Required. |
| `format` | `String` | Passed as `pattern` to the validator. |
| `sourceApiId` | `Optional<String>` | ID of an API (see [HTTP client](http-client-reactive.md)) that supplies allowed values. |
| `customValues` | `List<String>` | Fixed allowed values (e.g. for drop-downs). |
| `systemGenerated` | `boolean` | Value is filled by the system, not the uploader. |

### `Rule`

| Property | Type | Notes |
|---|---|---|
| `rule` | `String` | Expression (MVEL — see [rule engine](rule-engine.md)). Required. |
| `name` | `String` | |
| `order` | `int` | Execution order. |
| `errorCode`, `errorMessage` | `String` | Reported when the rule fails. |

### `FieldAndRule` (abstract)

Base class for upload/process configurations. `@SuperBuilder`.

| Property | Default | Validation |
|---|---|---|
| `List<Field> fields` | empty | `@NotEmpty` |
| `List<Rule> rules` | empty | |
| `boolean stopIfFirstRuleFail` | `false` | |
| `int headerRowNum` | `0` | `@Min(0)` |
| `int startDataRowNum` | `1` | `@Min(1)` |

```java
@SuperBuilder
@NoArgsConstructor
public class MemberUploadConfig extends FieldAndRule {
    private String planCode;
}

MemberUploadConfig cfg = MemberUploadConfig.builder()
        .planCode("PL123456")
        .fields(fields)
        .rules(List.of(Rule.builder().name("adult").order(1)
                .rule("input.AGE >= 18").errorCode("R-01").errorMessage("Member must be an adult").build()))
        .headerRowNum(0)
        .startDataRowNum(1)
        .build();
```

---

## `DateUtil`

All methods static. Millisecond timestamps are epoch-millis, computed in **UTC** unless stated.

| Method | Returns |
|---|---|
| `getUtcTime()` | Current UTC time in millis (second precision). |
| `getYear()` / `getMonth()` | Current year `"2026"` / month `"12"` as strings (JVM default zone). |
| `getMonth(long ts)` | 0-based month (`Calendar.MONTH`) of the timestamp. |
| `get100YearsFromCurrentTime()` | Now + 100 years, millis. |
| `fromString(String)` | Parses `yyyy-MM-dd`. |
| `fromStringFromExcel(String)` | Parses `yyyy/MM/dd`. |
| `numberOfYearsToCurrentDate(Date)` | Whole years between the date and today (age). |
| `durationInDays(long start, long end)` | Absolute difference in days. |
| `differenceInHours(long t1, long t2)` | `(t2 - t1)` in whole hours. |
| `millisOfStartOfTheDay(long)` / `millisOfEndOfTheDay(long)` | 00:00:00.000 / 23:59:59.999 of that UTC day. |
| `checkBothDateAreSame(long, long)` | Same UTC calendar date? |
| `compareDate(long, long)` | `LocalDate.compareTo` on the UTC dates. |
| `convertDateToMilliSec(Date)` | Epoch millis. |
| `getWeekFromDate(long)` | Millis at the start of that week (JVM locale's first day). |
| `getPastDateByDurationCount(int n, DurationUnit unit)` | Start of UTC day `n` weeks/months/years ago. |

```java
long now = DateUtil.getUtcTime();
long from = DateUtil.getPastDateByDurationCount(3, DurationUnit.month);
int age = DateUtil.numberOfYearsToCurrentDate(DateUtil.fromString("1990-04-21"));

// Query a whole day
long start = DateUtil.millisOfStartOfTheDay(now);
long end   = DateUtil.millisOfEndOfTheDay(now);
```

`DurationUnit` enum: `week`, `month`, `year`.

---

## `JsonUtil`

Auto-configured bean wrapping the application's Jackson 3 `JsonMapper`. Errors are logged and `null` is returned.

| Method | Description |
|---|---|
| `String convertHierarchyToJSON(Object o)` | Serialize to JSON. |
| `Object convertHierarchyToJSON(String json, Class<?> clazz)` | Deserialize. |

```java
@Autowired JsonUtil jsonUtil;

String json = jsonUtil.convertHierarchyToJSON(planDto);
PlanDto copy = (PlanDto) jsonUtil.convertHierarchyToJSON(json, PlanDto.class);
```

---

## `Pair<K, V>`

Immutable pair: `Pair.of(k, v)`, `getKey()`, `getValue()`.

---

## `FileUtil`

| Method | Description |
|---|---|
| `static List<Pair<String,String>> getFilesRecursively(String root, String... extensions)` | Walks `root`; returns `(absolutePath, fileName)` for each regular file, optionally filtered by suffix. |
| `static boolean hasExtensionAny(String fileName, String[] extensions)` | Suffix check. |

```java
List<Pair<String, String>> sheets = FileUtil.getFilesRecursively("/data/inbox", ".xlsx", ".xls");
sheets.forEach(p -> log.info("found {} at {}", p.getValue(), p.getKey()));
```

---

## `AuditUtil`

Per-thread holder for audit context in blocking code. You rarely set it: Axon event handlers get the command sender automatically, and in a servlet request the DAO modules read the logged-in user from Spring Security (see [`HighkeenAuditor`](dao.md#who-is-recorded--highkeenauditor)). Set it in jobs with no logged-in user, and call `clear()` in a `finally` block because pooled threads are reused.

| Method | |
|---|---|
| `setCurrentUserId(String)` / `getCurrentUserId()` | User written to `created_by` / `updated_by`. |
| `setProcName(String)` / `getProcName()` | Process name written to `row_last_mod_proc_name`. |
| `setCurrentLanguage(String)` / `getCurrentLanguage()` | |
| `setUserActivity(Object)` / `getUserActivity()` | Free-form activity object. |
| `clear()` | Removes every value from the current thread. |

```java
AuditUtil.setCurrentUserId("MEMBER_UPLOAD_JOB");
AuditUtil.setProcName("MEMBER_UPLOAD");
try {
    memberRepository.save(member);   // audit columns filled automatically
} finally {
    AuditUtil.clear();
}
```

> Thread-locals don't follow Reactor thread hops — don't rely on `AuditUtil` in WebFlux code.

---

## Jackson configuration

| Class | Description |
|---|---|
| `HighkeenJacksonAutoConfiguration` | Auto-configuration that declares `PageModule` as a bean; Spring Boot adds it to the application's Jackson 3 `JsonMapper`. Also provides `JsonUtil`. |
| `PageModule` / `PageDeserializer` | Lets Jackson deserialize Spring Data `Page<T>` JSON (`content`, `number`, `size`, `totalElements`) into `PageImpl<T>`. Other properties such as `sort` are ignored; a missing `size` becomes 1. |

Useful when one service returns a `Page` and another consumes it:

```java
Mono<Page<MemberDto>> page = webClient.get()
        .uri("http://member-service/api/v1/members?page=0&size=20")
        .retrieve()
        .bodyToMono(new ParameterizedTypeReference<Page<MemberDto>>() {});
```

For a mapper you build yourself: `JsonMapper.builder().addModule(new PageModule()).build()`. Classes use the Jackson 3 packages (`tools.jackson.*`); the annotations (`@JsonProperty`, `@JsonIgnore`, ...) keep their `com.fasterxml.jackson.annotation` package.

---

## `YamlPropertySourceFactory`

Allows `@PropertySource` to load YAML files.

```java
@Configuration
@PropertySource(value = "classpath:error-codes.yml", factory = YamlPropertySourceFactory.class)
public class ErrorCodeConfig { }
```

---

## `VerificationURLConfiguration`

Plain class (not a bean by default) that reads `${verificationUrl}` and `${forgotPasswordUrl}` via `@Value`. Declare it as a `@Bean` if you need it, and define both properties.
