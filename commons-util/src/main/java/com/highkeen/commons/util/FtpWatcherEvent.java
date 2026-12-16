package com.highkeen.commons.util;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

@Getter
public class FtpWatcherEvent extends ApplicationEvent{

	public static enum Event{
		ADDED,EDITED,REMOVED;
	}
	private Event event;
	private String path;
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public FtpWatcherEvent(Object source,Event event,String path) {
		super(source);
		this.event=event;
		this.path=path;
	}

}
