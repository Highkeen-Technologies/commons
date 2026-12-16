//package com.highkeen.fettle.commons.util;
//
//import java.io.IOException;
//import java.util.Map;
//import java.util.concurrent.ConcurrentHashMap;
//import java.util.concurrent.TimeUnit;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import com.github.drapostolos.rdp4j.DirectoryPoller;
//import com.github.drapostolos.rdp4j.DirectoryPollerBuilder;
//import com.github.drapostolos.rdp4j.DirectoryPollerFuture;
//import com.github.drapostolos.rdp4j.Rdp4jListener;
//import com.github.drapostolos.rdp4j.spi.PolledDirectory;
//import com.highkeen.fettle.commons.util.ftp.FtpDirectory;
//import com.highkeen.fettle.commons.util.ftp.SFtpDirectory;
//
//@Component
//public class FtpWatcher {
//
//	public static enum ConnectionType{
//		FTP,SFTP;
//	} 
//	
//	@Autowired
//	private FtpWatcherEventPublisher ftpWatcherEventPublisher;
//	
//	private Map<String, DirectoryPollerFuture> store=new ConcurrentHashMap<>();
//	
//	public void watchAndCopy(RdfWatchCopyParameters rdfWatchCopyParameters) throws IOException {
//		PolledDirectory polledDirectory = rdfWatchCopyParameters.getConnectionType() == ConnectionType.FTP?
//				new FtpDirectory(rdfWatchCopyParameters.getFtpConnectionParamerts(),rdfWatchCopyParameters.getDesination())
//				:new SFtpDirectory(rdfWatchCopyParameters.getFtpConnectionParamerts(),rdfWatchCopyParameters.getDesination(),ftpWatcherEventPublisher);
//				
//				DirectoryPollerBuilder builder=DirectoryPoller.newBuilder()
//						.addPolledDirectory(polledDirectory)
//			            .addListener((Rdp4jListener) polledDirectory); 
//				
//				if(rdfWatchCopyParameters.getFtpConnectionParamerts().isPullOnStartup()) {
//					builder.enableFileAddedEventsForInitialContent();
//				}
//				
//				 DirectoryPollerFuture dp = 
//				            builder
//				            .setPollingInterval(10, TimeUnit.MINUTES)
//				            .startAsync();
//				 
//				 store.put(rdfWatchCopyParameters.getId(), dp);
//
//	}
//	
//	
//	 public synchronized void stopPolling(String id) {
//		if(store.containsKey(id)) {
//			store.remove(id).get().stop();
//		}
//	}
//	
//	public synchronized void stopAll() {
//		store.forEach((key,value)->{
//			value.get().stopAsync();
//		});
//		store.clear();
//	}
//	
//}
//package com;


