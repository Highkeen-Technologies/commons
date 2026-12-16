package com.highkeen.commons.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.highkeen.commons.util.FtpWatcherEvent.Event;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class FtpWatcherEventPublisher {
    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;
 
    public void publishFtpWatcherEvent(final Event event,final String path) {
       log.info("Publishing ftp watcher event. ");
        FtpWatcherEvent ftpWatcherEvent = new FtpWatcherEvent(this, event,path);
        applicationEventPublisher.publishEvent(ftpWatcherEvent);
    }
}