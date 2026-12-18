# Reactive rule engine

**Module:** `commons-rule-engine-reactive` (MVEL expressions, Project Reactor)

```xml
<dependency>
    <groupId>com.highkeen.commons</groupId>
    <artifactId>commons-rule-engine-reactive</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Package root: `com.highkeen.commons.rule.engine`. The engine's parsers, the keyword resolver and `ReactiveRuleEngine` are auto-configured. Your engines (`ReactiveInferenceEngine` subclasses) and `ReactiveDSLResolver`s are your own beans, as in the examples below.

---

## How it works

```
ReactiveRuleEngine.run(engine, input, context)
   └─ engine.getRuleConditions()                         Flux<RuleCondition>   (you implement)
        └─ for each condition (in parallel):
             1. replace DSL keywords  $(namespace.keyword) → value      (your ReactiveDSLResolver beans)
             2. evaluate the MVEL expression with `input` bound          → true / false
             3. ruleCondition.setStatus(result)
   └─ engine.populateOutput(evaluatedConditions, input)  Mono<O>               (you implement)
```

---

## API

### `RuleCondition`

Package `com.highkeen.commons.rule.engine.vo`. Builder, getters, setters.

| Field | Type | Description |
|---|---|---|
| `condition` | `String` | MVEL boolean expression, e.g. `input.amount > 5000` |
| `status` | `boolean` | `true` if the expression evaluated to true. The engine sets it on a **copy** of each condition, so your instances are never modified. |
| `errorCode` | `Optional<String>` | Default `Optional.empty()` |
| `errorMessage` | `Optional<String>` | Default `Optional.empty()` |

### `ReactiveInferenceEngine<T, O>` (abstract)

Extend it once per rule set. `T` = input type, `O` = output type. The subclass **must be a Spring bean** (it field-injects `ReactiveRuleParser`).

| Method | |
|---|---|
| `protected abstract Flux<RuleCondition> getRuleConditions()` | Supply the rules (from code, DB, config...). The engine never modifies them, so they can be cached and shared between concurrent runs. |
| `protected abstract Mono<O> populateOutput(Flux<RuleCondition> conditions, T input)` | Turn evaluated conditions into your result. |
| `public final Mono<O> run(T input, Map<String,Object> context)` | Entry point (usually called through `ReactiveRuleEngine`). |
| `protected Flux<RuleCondition> match(T input, Map<String,Object> context)` | Overridable evaluation step. |

### `ReactiveRuleEngine`

Auto-configured façade.

| Method | |
|---|---|
| `<T,R> Mono<R> run(ReactiveInferenceEngine<T,R> engine, T input)` | Empty context |
| `<T,R> Mono<R> run(ReactiveInferenceEngine<T,R> engine, T input, Map<String,Object> context)` | Context is passed to DSL resolvers |

### Expression variables

| Input type | What the expression can reference |
|---|---|
| `Map<String,Object>` | `input.key` / `input['key']`, and also the keys directly (`key`) |
| POJO | `input.property` (getter) |

Expressions use [MVEL 2 syntax](http://mvel.documentnode.com/): `&&`, `||`, `==`, `!=`, `contains`, `in`, `is empty`, `?.` (null-safe), method calls, etc. An expression that fails to parse, throws, or does not produce a boolean fails the run with `RuleEvaluationException` (code `ERR-RULE-01`, HTTP 500), so a typo is never mistaken for "rule not matched". Expressions are logged at DEBUG; input and context data are never logged.

---

## Example 1 — validate a claim

```java
@Component
public class ClaimValidationEngine
        extends ReactiveInferenceEngine<Map<String, Object>, List<ValidationErrorMessage>> {

    @Override
    protected Flux<RuleCondition> getRuleConditions() {
        return Flux.just(
            RuleCondition.builder()
                .condition("input.claimAmount <= input.sumInsured")
                .errorCode(Optional.of("CLM-01"))
                .errorMessage(Optional.of("Claim exceeds sum insured")).build(),
            RuleCondition.builder()
                .condition("input.admissionDate != null && input.dischargeDate >= input.admissionDate")
                .errorCode(Optional.of("CLM-02"))
                .errorMessage(Optional.of("Discharge date before admission")).build());
    }

    @Override
    protected Mono<List<ValidationErrorMessage>> populateOutput(Flux<RuleCondition> conditions,
                                                                Map<String, Object> input) {
        return conditions
            .filter(rc -> !rc.isStatus())                         // keep failures
            .map(rc -> ValidationErrorMessage.builder()
                    .code(rc.getErrorCode().orElse("RULE"))
                    .desc(rc.getErrorMessage().orElse(rc.getCondition()))
                    .build())
            .collectList();
    }
}
```

```java
@Service
@RequiredArgsConstructor
class ClaimService {
    private final ReactiveRuleEngine ruleEngine;
    private final ClaimValidationEngine claimValidationEngine;

    Mono<Claim> submit(Map<String, Object> claim) {
        return ruleEngine.run(claimValidationEngine, claim)
            .flatMap(errors -> errors.isEmpty()
                ? save(claim)
                : Mono.error(new HighkeenException(ExceptionMessage.VALIDATION_FAILED.getErrorCd(),
                        errors.stream().map(ValidationErrorMessage::getDesc).collect(Collectors.joining("; ")))));
    }
}
```

```java
ruleEngine.run(claimValidationEngine, Map.of(
        "claimAmount", 120000, "sumInsured", 100000,
        "admissionDate", 1765843200000L, "dischargeDate", 1766016000000L))
// → [ValidationErrorMessage{code=CLM-01, desc=Claim exceeds sum insured}]
```

---

## DSL keywords — values from outside the input

Write `$(namespace.keyword)` inside a condition. Before MVEL runs, the engine finds the `ReactiveDSLResolver` bean whose `resolverKeyword` equals `namespace`, calls `resolveValue("keyword", input, context)`, and substitutes the result's `toString()` into the expression text.

### `ReactiveDSLResolver`

```java
public interface ReactiveDSLResolver {
    Mono<Object> resolveValue(String keyword, Object inputData, Map<String, Object> contextData);
    ReactiveDSLResolverMetaData getMetaData();
}
```

### `ReactiveDSLResolverMetaData` (builder)

| Field | Description |
|---|---|
| `resolverKeyword` | The `namespace` in `$(namespace.keyword)`. Must be unique. |
| `groupName` | Groups resolvers for UIs (`ReactiveDSLKeywordResolver.getReactiveResolverMetaDataMap()`). |
| `source`, `dataType`, `pattern`, `dispName` | Descriptive metadata for rule-builder UIs. |

### Example 2 — policy limits from another service

```java
@Component
@RequiredArgsConstructor
public class PolicyLimitResolver implements ReactiveDSLResolver {

    private final PolicyGateway policyGateway;

    @Override
    public Mono<Object> resolveValue(String keyword, Object input, Map<String, Object> context) {
        String policyId = (String) context.get("policyId");
        return policyGateway.limits(policyId)                       // Mono<Map<String, Object>>
                .map(limits -> limits.getOrDefault(keyword, 0));     // keyword = "roomRentPerDay"
    }

    @Override
    public ReactiveDSLResolverMetaData getMetaData() {
        return ReactiveDSLResolverMetaData.builder()
                .resolverKeyword("policy")
                .groupName("Policy")
                .dispName("Policy limits")
                .dataType("DOUBLE")
                .build();
    }
}
```

Rule:

```java
RuleCondition.builder()
    .condition("input.roomRent <= $(policy.roomRentPerDay)")
    .errorCode(Optional.of("CLM-03"))
    .errorMessage(Optional.of("Room rent above policy limit"))
    .build();
```

Run with context:

```java
ruleEngine.run(claimValidationEngine, claim, Map.of("policyId", "PN10000002"));
// "input.roomRent <= $(policy.roomRentPerDay)"  →  "input.roomRent <= 5000"  → MVEL
```

Rules for DSL keywords:

- Pattern is exactly `$(word.word)` — letters, digits and `_` only.
- Substitution is textual. For string values, quote in the expression: `input.city == '$(member.city)'`.
- An unknown namespace fails the `Mono` with `RuleEvaluationException: No DSL resolver registered for namespace 'x'`.
- Each keyword occurrence calls the resolver; cache in the resolver if it is expensive.

### `ReactiveDSLKeywordResolver`

Auto-configured bean that collects all `ReactiveDSLResolver` beans (none is fine).

| Method | |
|---|---|
| `Optional<ReactiveDSLResolver> getResolver(String namespace)` | |
| `Map<String, ReactiveDSLResolver> getDslKeywordResolverList()` | |
| `Map<String, List<ReactiveDSLResolverMetaData>> getReactiveResolverMetaDataMap()` | Grouped by `groupName` — expose this to a rule-builder UI |

```java
@GetMapping("/rules/keywords")
Map<String, List<ReactiveDSLResolverMetaData>> keywords() {
    return dslKeywordResolver.getReactiveResolverMetaDataMap();
}
```

---

## Lower-level helpers

| Class | Method | Description |
|---|---|---|
| `ReactiveRuleParser<T,O>` | `Mono<Boolean> parseCondition(String expr, T input, Map ctx)` | DSL + MVEL evaluation of one expression. |
| | `Mono<O> parseAction(String expr, T input, O output, Map ctx)` | Executes an MVEL statement with `input` and `output` bound; `output` can be a `Map` or any mutable object. Returns `output`. |
| `MVELParser` | `boolean parseMvelExpression(String expr, Object vars)` | Plain MVEL boolean evaluation; throws `RuleEvaluationException` on error. |
| | `void execute(String expr, Map<String,Object> vars)` | Runs an MVEL statement for its side effects. |
| `ReactiveDSLParser` | `Mono<String> resolveDomainSpecificKeywords(String expr, Object input, Map ctx)` | Returns the expression with DSL keywords substituted. |
| `DSLPatternUtil` | `getListOfDslKeywords`, `extractKeyword`, `getKeywordResolver`, `getKeywordValue` | Parsing of `$(ns.key)` tokens. |

```java
Mono<Map<String, Object>> out = ruleParser.parseAction(
        "output.put('loading', input.smoker ? 25 : 0)",
        Map.of("smoker", true),
        new HashMap<>(),
        Map.of());
// → {loading=25}
```

On a `Map` output, set values with `put(...)`; `output.loading = ...` is for properties of a POJO output.

> `ReactiveRuleParser` is declared with generics but registered as a single bean; inject it as `ReactiveRuleParser<Map<String,Object>, Map<String,Object>>` (or raw).
