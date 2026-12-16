//package com.highkeen.fettle.commons.util.ftp;
//
//import java.io.IOException;
//import java.util.LinkedHashSet;
//import java.util.Set;
//
//import org.apache.commons.net.ftp.FTPClient;
//import org.apache.commons.net.ftp.FTPFile;
//import org.apache.commons.net.ftp.FTPReply;
//
//import com.github.drapostolos.rdp4j.DirectoryListener;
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
//
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//public class FtpDirectory implements PolledDirectory, DirectoryListener, IoErrorListener, InitialContentListener {
//
//	private FtpConnectionParameters ftpConnectionParamerts;
//	private String rootDestination;
//
//	public FtpDirectory(FtpConnectionParameters ftpConnectionParamerts, String rootDestination) {
//		this.ftpConnectionParamerts = ftpConnectionParamerts;
//		this.rootDestination = rootDestination;
//	}
//
//	public Set<FileElement> listFiles() throws IOException {
//		FTPClient ftp = createConnection();
//
//		Set<FileElement> result = new LinkedHashSet<FileElement>();
//		for (FTPFile file : ftp.listFiles(ftpConnectionParamerts.getWorkingDirectory())) {
//			// ftp.retrieveFile(remote, local)
//			result.add(new FtpFile(file));
//		}
//
//		try {
//			if (ftp.isConnected()) {
//				ftp.disconnect();
//			}
//		} catch (Throwable ioe) {
//			// do nothing
//		}
//		return result;
//	}
//
//	private FTPClient createConnection() throws IOException {
//		FTPClient ftpClient = new FTPClient();
//		ftpClient.connect(ftpConnectionParamerts.getHost());
//		if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
//			ftpClient.disconnect();
//			throw new IOException("Exception when connecting to FTP Server: " + ftpClient);
//		}
//		ftpClient.login(ftpConnectionParamerts.getUsername(), ftpConnectionParamerts.getPassword());
//
//		return ftpClient;
//	}
//
//	@Override
//	public void fileAdded(FileAddedEvent event) {
//		log.debug("Added: " + event.getFileElement());
//	}
//
//	@Override
//	public void fileRemoved(FileRemovedEvent event) {
//		log.debug("Removed: " + event.getFileElement());
//	}
//
//	@Override
//	public void fileModified(FileModifiedEvent event) {
//		log.debug("Modified: " + event.getFileElement());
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
//}
//package com;


