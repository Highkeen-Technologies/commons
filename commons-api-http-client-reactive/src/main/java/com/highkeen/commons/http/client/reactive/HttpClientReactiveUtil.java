package com.highkeen.commons.http.client.reactive;

import java.net.URI;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.reactivestreams.Publisher;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.RequestHeadersSpec;
import org.springframework.web.reactive.function.client.WebClient.RequestHeadersUriSpec;
import org.springframework.web.util.UriBuilder;
import org.springframework.web.util.UriTemplate;

import com.highkeen.commons.api.exception.handler.reactive.ReactiveAPiExceptionHelper;
import com.highkeen.commons.http.client.reactive.constant.ResponseType;
import com.highkeen.commons.http.client.reactive.vo.ApiConfigurationVO;
import com.highkeen.commons.http.client.reactive.vo.PathVariableVO;
import com.highkeen.commons.util.validator.DataType;
import io.restassured.path.json.JsonPath;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class HttpClientReactiveUtil {


	private WebClient webClient;


	public Publisher<?> execute(ApiConfigurationVO apiConfigurationVO) {
		RequestHeadersUriSpec<?> requestHeadersUriSpec = null;

		var httpMethod=HttpMethod.valueOf(apiConfigurationVO.getHttpMethod());
		switch (httpMethod.name()) {
		case "GET":
			requestHeadersUriSpec = webClient.get();
			break;
		case "POST":
			requestHeadersUriSpec = webClient.post();
			break;
		case "PUT":
			requestHeadersUriSpec = webClient.put();
			break;
		case "PATCH":
			requestHeadersUriSpec = webClient.patch();
			break;
		default:
			break;
		}

		var pathParamMaps=Optional.ofNullable(apiConfigurationVO.getPathVaraibles())
		.orElse(Collections.emptyList())
		.stream()
		.collect(Collectors.toMap(PathVariableVO::getUrlPlaceholder, PathVariableVO::getValue))
		.entrySet();
		
		var fianlUrl=apiConfigurationVO.getUrl();
		
		for(Entry<String, Object> entry:pathParamMaps) {
			fianlUrl=fianlUrl.replace("{"+entry.getKey()+"}",entry.getValue().toString());
		}
		
		
		
		
		var uriClient=requestHeadersUriSpec.uri(fianlUrl,urlBuilder->{
			Optional.ofNullable(apiConfigurationVO.getQueryParameters()).filter(Predicate.not(CollectionUtils::isEmpty))
			.orElse(Collections.emptyList()).forEach(queryParamterVO -> {
				
				if(queryParamterVO.getValue() instanceof Collection<?>) {
					urlBuilder.queryParam(queryParamterVO.getUrlPlaceholder(), (Collection<?>)queryParamterVO.getValue());
				}
				else {
					urlBuilder.queryParam(queryParamterVO.getUrlPlaceholder(), queryParamterVO.getValue());
				}
				
				
			});

			return urlBuilder.build();
		});

		//TODO if http method post , put ,patch check body value 
		if((httpMethod == HttpMethod.POST || httpMethod == HttpMethod.PUT || httpMethod == HttpMethod.PATCH) && apiConfigurationVO.getPayload() != null) {

		}
		return extractData(apiConfigurationVO, uriClient);


	}


	private  Publisher<?> extractData(ApiConfigurationVO apiConfigurationVO,RequestHeadersSpec<?> uriClient) {


		DataType dataType=DataType.valueOf(apiConfigurationVO.getResponse().getResponseType());
		switch(ResponseType.valueOf(apiConfigurationVO.getResponse().getType())) {
		case SIMPLE_COLLECTION:
			return uriClient.retrieve().bodyToFlux(getReponseTypeMany(dataType));
		case COMPLEX_COLLECTION:
		case OBJECT:{

			if(apiConfigurationVO.getResponse().getPath().isPresent()) {
				var r=uriClient.retrieve()
						.onStatus(HttpStatusCode::isError, ReactiveAPiExceptionHelper::errorDeligator).bodyToMono(new ParameterizedTypeReference<String>() {});
				return r.map(data-> extractValue(apiConfigurationVO.getResponse().getPath().get(), data));
			}else {
				var r=uriClient.retrieve().onStatus(HttpStatusCode::isError, ReactiveAPiExceptionHelper::errorDeligator).bodyToMono(getReponseTypeComplex());
				return r;
			}
		}
		default:
			throw new RuntimeException();
		}
	}



	private Object extractValue(String path, String root) {
		return JsonPath.from(root).get(path);
	}



	private ParameterizedTypeReference<?> getReponseTypeMany(DataType dataType){
		switch(dataType){
		case BOOLEAN:
			return new ParameterizedTypeReference<List<Boolean>>() {};
		case STRING:
			return new ParameterizedTypeReference<List<String>>() {};
		case DOUBLE:
			return new ParameterizedTypeReference<List<Double>>() {};
		case LONG:
			return new ParameterizedTypeReference<List<Long>>() {};
		default:
			return new ParameterizedTypeReference<List<Object>>() {};
		}
	}


	private ParameterizedTypeReference<List<Map<String,Object>>> getReponseTypeComplexMany(){
		return new ParameterizedTypeReference<List<Map<String,Object>>>() {};
	}

	private ParameterizedTypeReference<Map<String,Object>> getReponseTypeComplex(){
		return new ParameterizedTypeReference<Map<String,Object>>() {};
	}

	private Function<UriBuilder, URI> builder(ApiConfigurationVO apiConfigurationVO) {
		var pathVariableValueMap = Optional.ofNullable(apiConfigurationVO.getPathVaraibles()).filter(Predicate.not(CollectionUtils::isEmpty))
				.orElse(Collections.emptyList()).stream()
				.collect(Collectors.toMap(PathVariableVO::getUrlPlaceholder, PathVariableVO::getValue));


		UriTemplate template = new UriTemplate(apiConfigurationVO.getUrl());
		template.expand(pathVariableValueMap);

		return (uriBuider)->{
			var builder=uriBuider.path(template.expand(pathVariableValueMap).toString());
			Optional.ofNullable(apiConfigurationVO.getQueryParameters()).filter(Predicate.not(CollectionUtils::isEmpty))
			.orElse(Collections.emptyList()).forEach(queryParamterVO -> {
				builder.queryParam(queryParamterVO.getUrlPlaceholder(), queryParamterVO.getValue());
			});

			return builder.build();
		};
	}

//		public static void main(String[] args) {
//			
//				
//				String json = "[{\"userId\":1,\"id\":1,\"title\":\"sunt aut facere repellat provident occaecati excepturi optio reprehenderit\",\"body\":\"quia et suscipit\\nsuscipit recusandae consequuntur expedita et cum\\nreprehenderit molestiae ut ut quas totam\\nnostrum rerum est autem sunt rem eveniet architecto\"},{\"userId\":1,\"id\":2,\"title\":\"qui est esse\",\"body\":\"est rerum tempore vitae\\nsequi sint nihil reprehenderit dolor beatae ea dolores neque\\nfugiat blanditiis voluptate porro vel nihil molestiae ut reiciendis\\nqui aperiam non debitis possimus qui neque nisi nulla\"}]";
//				List<String> categories = JsonPath.from(json).get("title");
//				System.out.println(categories);
//				
//				String json1 = "{\"content\":[{\"x\":\"\",\"planCategorys\":[\"samik\",\"roy\"]}]}";
//				categories = JsonPath.from(json1).get("content[0].planCategorys");
//				System.out.println(categories);
//				
//		}
}
