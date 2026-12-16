package com.highkeen.commons.http.client.reactive;

import java.util.Arrays;
import java.util.Optional;

import javax.net.ssl.SSLException;

import org.junit.Test;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;

import com.highkeen.commons.http.client.reactive.vo.ApiConfigurationVO;
import com.highkeen.commons.http.client.reactive.vo.QueryParameterVO;
import com.highkeen.commons.http.client.reactive.vo.ResponseVO;

import io.netty.resolver.DefaultAddressResolverGroup;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;


public class HttpClientReactiveUtilTest {

	
	
	 HttpClientReactiveUtil httpClientReactiveUtil;
	 
	 
	 
	 
	 
	 public HttpClientReactiveUtilTest() throws SSLException {
		super();
		httpClientReactiveUtil=new HttpClientReactiveUtil(createWebClient());
	}

	@Test
	 public void sampletest() throws InterruptedException{
		 
		 var apiConfigurationVO  = ApiConfigurationVO.builder()
		 .url("jsonplaceholder.typicode.com/posts")
		 .response(ResponseVO.builder().path(Optional.ofNullable("title")).type("COMPLEX_COLLECTION").responseType("STRING").build()).build();
		 var publisher=httpClientReactiveUtil.execute(apiConfigurationVO);
		 
		 if(publisher instanceof Mono) {
			 Mono<?> m=(Mono<?>) publisher;
			 m.subscribe(p->
				    System.out.println("response:::: "+p)
			 );
		 }
		 
		 Thread.sleep(2000);
	 }
	
	@Test
	 public void sampletestProdCategory() throws InterruptedException{
		 
		
		 var apiConfigurationVO  = ApiConfigurationVO.builder()
		 .url("localhost:8091/v1/plans")
		 .queryParameters(Arrays.asList(QueryParameterVO.builder().urlPlaceholder("code").alias("Plan Code").required(true).value("PL789613").build()))
		 .response(ResponseVO.builder().path(Optional.ofNullable("content[0].planCategorys.name")).type("COMPLEX_COLLECTION").responseType("STRING").build()).build();
		 var publisher=httpClientReactiveUtil.execute(apiConfigurationVO);
		 
		 if(publisher instanceof Mono) {
			 Mono<?> m=(Mono<?>) publisher;
			 m.subscribe(p->
				    System.out.println("response:::: "+p)
			 );
		 }
		 
		 Thread.sleep(10000);
	 }
	 
	 public WebClient createWebClient() throws SSLException {
		    HttpClient httpClient = HttpClient.create().resolver(DefaultAddressResolverGroup.INSTANCE);
		    	    return WebClient.builder().clientConnector(new ReactorClientHttpConnector(httpClient)).build();
		}
}
