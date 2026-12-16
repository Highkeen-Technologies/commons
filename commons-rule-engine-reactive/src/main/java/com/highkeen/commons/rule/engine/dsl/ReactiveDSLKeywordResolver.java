package com.highkeen.commons.rule.engine.dsl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReactiveDSLKeywordResolver {
	private final Map<String, ReactiveDSLResolver> DSLKEYWORDRESOLVERMAP;
	private final Map<String, List<ReactiveDSLResolverMetaData>> REACTIVERESOLVERMETADATAGROUP;

	@Autowired
	public ReactiveDSLKeywordResolver(List<ReactiveDSLResolver> resolverList) {
		DSLKEYWORDRESOLVERMAP = resolverList.stream()
				.collect(Collectors.toMap(t -> t.getMetaData().getResolverKeyword(), Function.identity()));

		REACTIVERESOLVERMETADATAGROUP = resolverList.stream().collect(Collectors.groupingBy(
				t -> t.getMetaData().getGroupName(), Collectors.mapping(t -> t.getMetaData(), Collectors.toList())));

	}

	public Map<String, ReactiveDSLResolver> getDslKeywordResolverList() {
		return DSLKEYWORDRESOLVERMAP;
	}

	public Optional<ReactiveDSLResolver> getResolver(String keyword) {
		return Optional.ofNullable(DSLKEYWORDRESOLVERMAP.get(keyword));
	}

	public Map<String, List<ReactiveDSLResolverMetaData>> getReactiveResolverMetaDataMap() {
		return REACTIVERESOLVERMETADATAGROUP;
	}
}
