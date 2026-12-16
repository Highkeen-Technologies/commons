//package com.highkeen.fettle.commons.util.ftp;
//
//import java.io.File;
//import java.io.IOException;
//import java.nio.file.Path;
//import java.util.Arrays;
//import java.util.LinkedHashSet;
//import java.util.List;
//import java.util.Properties;
//import java.util.Set;
//import java.util.Vector;
//
//import org.springframework.util.StringUtils;
//
//import com.github.drapostolos.rdp4j.AfterStopEvent;
//import com.github.drapostolos.rdp4j.BeforeStartEvent;
//import com.github.drapostolos.rdp4j.DirectoryListener;
//import com.github.drapostolos.rdp4j.DirectoryPollerListener;
//import com.github.drapostolos.rdp4j.FileAddedEvent;
//import com.github.drapostolos.rdp4j.FileModifiedEvent;
//import com.github.drapostolos.rdp4j.FileRemovedEvent;
//import com.github.drapostolos.rdp4j.InitialContentEvent;
//import com.github.drapostolos.rdp4j.InitialContentListener;
//import com.github.drapostolos.rdp4j.IoErrorCeasedEvent;
//import com.github.drapostolos.rdp4j.IoErrorListener;
//import com.github.drapostolos.rdp4j.IoErrorRaisedEvent;
//import com.github.drapostolos.rdp4j.spi.FileElement;
//import com.github.drapostolos.rdp4j.spi.PolledDirectory;
//import com.highkeen.fettle.commons.api.v1.dto.FtpConnectionParameters;
//import com.highkeen.fettle.commons.util.FtpWatcherEventPublisher;
//import com.highkeen.fettle.commons.util.FtpWatcherEvent.Event;
//import com.jcraft.jsch.ChannelSftp;
//import com.jcraft.jsch.ChannelSftp.LsEntry;
//import com.jcraft.jsch.JSch;
//import com.jcraft.jsch.JSchException;
//import com.jcraft.jsch.Session;
//import com.jcraft.jsch.SftpException;
//
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//public class SFtpDirectory implements PolledDirectory, DirectoryListener, IoErrorListener, InitialContentListener,
//		DirectoryPollerListener {
//
//	private FtpConnectionParameters ftpConnectionParamerts;
//	private String rootDestination;
//	private Session session;
//	private JSch jsch = new JSch();
//	private FtpWatcherEventPublisher ftpWatcherEventPublisher;
//	private static final List<String> IGNORE_FILRS = Arrays.asList(".", "..");
//
//	public SFtpDirectory(FtpConnectionParameters ftpConnectionParamerts, String rootDestination) throws IOException {
//		this.ftpConnectionParamerts = ftpConnectionParamerts;
//		this.rootDestination = rootDestination;
//
//		this.session = createSession();
//	}
//	
//	
//	public SFtpDirectory(FtpConnectionParameters ftpConnectionParamerts, String rootDestination,FtpWatcherEventPublisher ftpWatcherEventPublisher) throws IOException {
//		this(ftpConnectionParamerts, rootDestination);
//		this.ftpWatcherEventPublisher=ftpWatcherEventPublisher;
//	}
//	
//
//	public Set<FileElement> listFiles() throws IOException {
//		Set<FileElement> result = new LinkedHashSet<FileElement>();
//		ChannelSftp sftpChannel =null;
//		try {
//			sftpChannel=getChannel();
//			Vector<LsEntry> filesList = sftpChannel.ls(ftpConnectionParamerts.getWorkingDirectory());
//			for (LsEntry file : filesList) {
//				result.add(new SFtpFile(file));
//			}
//		} catch (SftpException e) {
//			throw new IOException(e);
//		}
//		finally {
//			closeChannel(sftpChannel);
//		}
//
//		return result;
//	}
//
//	synchronized Session createSession() throws IOException {
//
//		try {
//			Session session = jsch.getSession(ftpConnectionParamerts.getUsername(), ftpConnectionParamerts.getHost(),
//					22);
//			
//			
//			//session.setConfig("StrictHostKeyChecking", "no");
//			
//			Properties cfg = new Properties();
//            cfg.put("trust", "true");
//            cfg.put("StrictHostKeyChecking", "no");
//            cfg.put("HashKnownHosts", "yes");
//            session.setConfig(cfg);
//			
//			if(!StringUtils.isEmpty(ftpConnectionParamerts.getPassword())) {
//				
//				session.setPassword(ftpConnectionParamerts.getPassword());
//			}
//			else {
//				jsch.addIdentity(ftpConnectionParamerts.getHost(),
//						ftpConnectionParamerts.getHostKey().getBytes(),
//						null,
//						StringUtils.isEmpty(ftpConnectionParamerts.getPassPhrase())?null:ftpConnectionParamerts.getPassPhrase().getBytes());
//				
//			}
//			
//			session.connect();
//			return session;
//		} catch (JSchException e) {
//			throw new IOException(e);
//		}
//
//	}
//
//	 ChannelSftp getChannel() throws IOException {
//		try {
//			synchronized (this) {
//				if (session == null || !session.isConnected()) {
//					session = createSession();
//				}
//			}
//			
//			ChannelSftp sftpChannel = (ChannelSftp) session.openChannel("sftp");
//			sftpChannel.connect();
//			sftpChannel.cd(ftpConnectionParamerts.getWorkingDirectory());
//			return sftpChannel;
//
//		} catch (Exception e) {
//			throw new IOException(e);
//		}
//	}
//
//	@Override
//	public void fileAdded(FileAddedEvent event) {
//		if (!event.getFileElement().isDirectory() && !IGNORE_FILRS.contains(event.getFileElement().getName())) {
//			log.info("Added: " + event.getFileElement());
//			fileAddedOrModified(event.getFileElement(),Event.ADDED);
//		}
//	}
//
//	@Override
//	public void fileRemoved(FileRemovedEvent event) {
//		log.debug("Removed: " + event.getFileElement());
//		File file=new File(Path.of(rootDestination, event.getFileElement().getName()).toString());
//		if(file.exists()) {
//			file.delete();
//		}
//		
//	}
//
//	@Override
//	public void fileModified(FileModifiedEvent event) {
//		if (!event.getFileElement().isDirectory() && !IGNORE_FILRS.contains(event.getFileElement().getName())) {
//			log.info("modified: " + event.getFileElement());
//			fileAddedOrModified(event.getFileElement(),Event.EDITED);
//		}
//	}
//
//	@Override
//	public void ioErrorCeased(IoErrorCeasedEvent event) {
//		log.debug("I/O error ceased.");
//	}
//
//	@Override
//	public void ioErrorRaised(IoErrorRaisedEvent event) {
//		log.error("", event.getIoException());
//	}
//
//	@Override
//	public void initialContent(InitialContentEvent event) {
//		log.debug("initial Content: ^");
//	}
//
//	@Override
//	public void beforeStart(BeforeStartEvent event) {
//		// TODO Auto-generated method stub
//
//	}
//
//	@Override
//	public void afterStop(AfterStopEvent event) {
//		log.info("After stop");
//
//		if (session != null && session.isConnected()) {
//			session.disconnect();
//		}
//	}
//
//	private void closeChannel(ChannelSftp sftpChannel) {
//		if (sftpChannel != null && sftpChannel.isConnected()) {
//			sftpChannel.disconnect();
//		}
//	}
//	
//	private void fileAddedOrModified(FileElement fileElement,Event event) {
//		ChannelSftp sftpChannel=null;
//		try {
//			sftpChannel = getChannel();
//			String path=Path.of(rootDestination, fileElement.getName()).toString();
//			sftpChannel.get(fileElement.getName(),
//					path);
//			if(ftpWatcherEventPublisher !=null) {
//				ftpWatcherEventPublisher.publishFtpWatcherEvent(event, path);
//			}
//		} catch (IOException | SftpException e) {
//			log.error("", e);
//		}
//		finally {
//			closeChannel(sftpChannel);
//		}
//	}
//	
//}
//package com;


